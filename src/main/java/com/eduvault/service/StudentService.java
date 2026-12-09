package com.eduvault.service;

import com.eduvault.dao.CourseDao;
import com.eduvault.dao.MaterialDao;
import com.eduvault.dao.ProgramCourseDao;
import com.eduvault.util.Db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Read-only data and helpers for the student pages. */
public class StudentService {
    private final CourseDao courses = new CourseDao();
    private final ProgramCourseDao placements = new ProgramCourseDao();
    private final MaterialDao materials = new MaterialDao();

    /**
     * Dashboard payload: student academic summary, current term courses, newest
     * approved materials, and the student's 5 most recent submissions.
     */
    public Map<String, Object> dashboard(int userId) throws SQLException {
        try (Connection c = Db.getConnection()) {
            Map<String, Object> info = studentInfo(c, userId);
            Map<Integer, Map<Integer, List<Map<String, Object>>>> grouped = loadCurriculum(c, userId, info);

            TermSelection selected = selectCurrentTermCourses(c, info, grouped);

            Map<String, Object> model = new LinkedHashMap<>();
            model.put("studentInfo", info);
            model.put("termLabel", selected.label());
            model.put("termCourses", selected.courses());
            model.put("newestMaterials", materials.listNewestApproved(c, 5));
            model.put("recentSubmissions", materials.listBySubmitter(c, userId, 5));
            return model;
        }
    }

    /**
     * The student's curriculum as year -> semester -> courses, each with a
     * materialCount.
     */
    public Map<Integer, Map<Integer, List<Map<String, Object>>>> curriculum(int userId) throws SQLException {
        try (Connection c = Db.getConnection()) {
            Map<String, Object> info = studentInfo(c, userId);
            return loadCurriculum(c, userId, info);
        }
    }

    public Map<String, Object> studentProfileSummary(int userId) throws SQLException {
        try (Connection c = Db.getConnection()) {
            return studentInfo(c, userId);
        }
    }

    /** One course plus its published materials, grouped under readable headings and raw types. */
    public Map<String, Object> course(String idParam) throws SQLException {
        int id;
        try {
            id = Integer.parseInt(idParam == null ? "" : idParam.strip());
        } catch (NumberFormatException e) {
            throw new AuthException("Course not found.", 404);
        }
        Map<String, String> headings = new LinkedHashMap<>();
        headings.put("OFFICIAL_MODULE", "Official modules");
        headings.put("THIRD_PARTY_NOTES", "Notes");
        headings.put("PAST_MID_EXAM", "Past mid exams");
        headings.put("PAST_FINAL_EXAM", "Past final exams");
        headings.put("VIDEO_LINK", "Videos");

        try (Connection c = Db.getConnection()) {
            Map<String, Object> course = courses.findById(c, id)
                    .orElseThrow(() -> new AuthException("Course not found.", 404));
            var byType = materials.listApprovedByCourseGrouped(c, id);
            Map<String, List<Map<String, Object>>> sections = new LinkedHashMap<>();
            int total = 0;
            for (var entry : headings.entrySet()) {
                List<Map<String, Object>> list = byType.getOrDefault(entry.getKey(), List.of());
                if (!list.isEmpty()) {
                    sections.put(entry.getValue(), new ArrayList<>(list));
                    total += list.size();
                }
            }
            Map<String, Object> model = new LinkedHashMap<>();
            model.put("course", course);
            model.put("sections", sections);
            model.put("grouped", byType);
            model.put("totalMaterials", total);
            return model;
        }
    }

    public List<Map<String, Object>> searchApproved(String query) throws SQLException {
        try (Connection c = Db.getConnection()) {
            return materials.searchApproved(c, query);
        }
    }

    private Map<Integer, Map<Integer, List<Map<String, Object>>>> loadCurriculum(
            Connection c, int userId, Map<String, Object> info) throws SQLException {
        int programId = info.get("programId") instanceof Number n ? n.intValue() : 0;
        Map<Integer, Integer> counts = approvedCounts(c);
        var grouped = placements.listByProgramGrouped(c, programId);
        grouped.values().forEach(semesters -> semesters.values().forEach(list -> {
            list.removeIf(row -> !Boolean.TRUE.equals(row.get("courseActive")));
            list.forEach(row -> row.put("materialCount",
                    counts.getOrDefault((Integer) row.get("courseId"), 0)));
        }));
        // Remove empty semesters and years cleanly
        grouped.values().forEach(semesters -> semesters.values().removeIf(List::isEmpty));
        grouped.values().removeIf(Map::isEmpty);
        return grouped;
    }

    private record TermSelection(String label, List<Map<String, Object>> courses) {
    }

    private TermSelection selectCurrentTermCourses(
            Connection c,
            Map<String, Object> info,
            Map<Integer, Map<Integer, List<Map<String, Object>>>> grouped) throws SQLException {
        if (grouped.isEmpty()) {
            return new TermSelection("Current semester", List.of());
        }
        String termYear = null;
        int termSem = 1;
        String termSql = "SELECT academic_year, semester_number FROM academic_terms "
                + "WHERE is_current = TRUE ORDER BY id DESC LIMIT 1";
        try (PreparedStatement ps = c.prepareStatement(termSql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                termYear = rs.getString(1);
                termSem = rs.getInt(2);
            }
        }
        Integer entryYear = info.get("entryYear") instanceof Number n ? n.intValue() : null;
        Integer durationYears = info.get("durationYears") instanceof Number n ? n.intValue() : 5;
        int targetYear = 1;
        if (termYear != null && entryYear != null) {
            int startYear = parseTermStartYear(termYear);
            if (startYear > 0) {
                targetYear = Math.max(1, Math.min(durationYears, (startYear - entryYear) + 1));
            }
        }
        List<Map<String, Object>> list = grouped
                .getOrDefault(targetYear, Map.of())
                .getOrDefault(termSem, List.of());
        String termDesc = termYear != null
                ? "Year " + targetYear + " · " + termYear + " Semester " + termSem
                : "Year " + targetYear + " · Semester " + termSem;
        if (!list.isEmpty()) {
            return new TermSelection(termDesc, list);
        }
        // Fallback to first populated term in curriculum so student isn't stranded
        for (var yEntry : grouped.entrySet()) {
            for (var sEntry : yEntry.getValue().entrySet()) {
                if (!sEntry.getValue().isEmpty()) {
                    return new TermSelection(
                            "Year " + yEntry.getKey() + " · Semester " + sEntry.getKey(),
                            sEntry.getValue());
                }
            }
        }
        return new TermSelection(termDesc, List.of());
    }

    private static int parseTermStartYear(String academicYear) {
        if (academicYear == null || academicYear.length() < 4) {
            return -1;
        }
        try {
            return Integer.parseInt(academicYear.trim().substring(0, 4));
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static Map<String, Object> studentInfo(Connection c, int userId) throws SQLException {
        String sql = """
                SELECT u.id, u.email, u.full_name, u.entry_year, u.program_id,
                       p.name AS program_name, p.code AS program_code, p.duration_years,
                       d.name AS department_name, d.code AS department_code,
                       col.name AS college_name
                FROM users u
                LEFT JOIN programs p ON p.id = u.program_id
                LEFT JOIN departments d ON d.id = COALESCE(u.department_id, p.department_id)
                LEFT JOIN colleges col ON col.id = COALESCE(u.college_id, d.college_id)
                WHERE u.id = ?
                """;
        Map<String, Object> info = new LinkedHashMap<>();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    info.put("id", rs.getInt("id"));
                    info.put("email", rs.getString("email"));
                    info.put("fullName", rs.getString("full_name"));
                    info.put("entryYear", rs.getObject("entry_year"));
                    info.put("programId", rs.getObject("program_id"));
                    info.put("programName", rs.getString("program_name"));
                    info.put("programCode", rs.getString("program_code"));
                    info.put("durationYears", rs.getObject("duration_years"));
                    info.put("departmentName", rs.getString("department_name"));
                    info.put("departmentCode", rs.getString("department_code"));
                    info.put("collegeName", rs.getString("college_name"));
                }
            }
        }
        return info;
    }

    private static Map<Integer, Integer> approvedCounts(Connection c) throws SQLException {
        Map<Integer, Integer> counts = new HashMap<>();
        String sql = "SELECT course_id, COUNT(*) FROM materials WHERE status IN ('APPROVED', 'DEPRECATED') GROUP BY course_id";
        try (PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                counts.put(rs.getInt(1), rs.getInt(2));
            }
        }
        return counts;
    }
}
