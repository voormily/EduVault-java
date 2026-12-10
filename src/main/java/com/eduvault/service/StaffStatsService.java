package com.eduvault.service;

import com.eduvault.model.Assignment;
import com.eduvault.model.Role;
import com.eduvault.util.Db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Read-only, role- and scope-filtered summary statistics for the web staff view.
 */
public class StaffStatsService {

    public record StatCard(String label, long value, String detail, String icon) {
        public String getLabel() {
            return label;
        }

        public long getValue() {
            return value;
        }

        public String getDetail() {
            return detail;
        }

        public String getIcon() {
            return icon;
        }
    }

    public record StaffOverview(
            Role role,
            String scopeSummary,
            List<StatCard> cards,
            String breakdownTitle,
            List<String> breakdownColumns,
            List<List<String>> breakdownRows
    ) {
        public Role getRole() {
            return role;
        }

        public String getScopeSummary() {
            return scopeSummary;
        }

        public List<StatCard> getCards() {
            return cards;
        }

        public String getBreakdownTitle() {
            return breakdownTitle;
        }

        public List<String> getBreakdownColumns() {
            return breakdownColumns;
        }

        public List<List<String>> getBreakdownRows() {
            return breakdownRows;
        }
    }

    public StaffOverview loadOverview(Role activeRole, List<Assignment> assignments) throws SQLException {
        if (activeRole == null || !activeRole.isStaff()) {
            throw AuthException.forbidden("A staff role is required to view staff statistics.");
        }
        List<Assignment> matching = assignments == null ? List.of() : assignments.stream()
                .filter(a -> a.role() == activeRole && a.scope() != null && a.scope().id() >= 0)
                .toList();
        if (matching.isEmpty()) {
            throw AuthException.forbidden("You do not hold the requested staff role.");
        }

        try (Connection c = Db.getConnection()) {
            return switch (activeRole) {
                case DEPARTMENT_DEAN -> loadDeanStats(c, matching);
                case INSTRUCTOR -> loadInstructorStats(c, matching);
                case COLLEGE_ADMIN -> loadCollegeAdminStats(c, matching);
                case SYSTEM_ADMIN -> loadSystemAdminStats(c);
                case STUDENT -> throw AuthException.forbidden("Staff role required.");
            };
        }
    }

    private StaffOverview loadDeanStats(Connection c, List<Assignment> matching) throws SQLException {
        List<Integer> deptIds = distinctIds(matching);
        String scopeNames = distinctScopeNames(matching);
        String in = placeholders(deptIds.size());

        long activeCourses = countInt(c,
                "SELECT COUNT(*) FROM courses WHERE department_id IN (" + in + ") AND active = TRUE", deptIds);
        long pendingReviews = countInt(c,
                "SELECT COUNT(*) FROM materials m JOIN courses c ON c.id = m.course_id "
                        + "WHERE c.department_id IN (" + in + ") AND m.status = 'PENDING'", deptIds);
        long approvedMaterials = countInt(c,
                "SELECT COUNT(*) FROM materials m JOIN courses c ON c.id = m.course_id "
                        + "WHERE c.department_id IN (" + in + ") AND m.status = 'APPROVED'", deptIds);
        long openReports = countInt(c,
                "SELECT COUNT(*) FROM material_reports mr "
                        + "JOIN materials m ON m.id = mr.material_id "
                        + "JOIN courses c ON c.id = m.course_id "
                        + "WHERE c.department_id IN (" + in + ") AND mr.resolved = FALSE", deptIds);

        List<StatCard> cards = List.of(
                new StatCard("Department Courses", activeCourses, "Active catalog courses in scope", "menu_book"),
                new StatCard("Pending Reviews", pendingReviews, "Awaiting review decision", "hourglass_top"),
                new StatCard("Approved Materials", approvedMaterials, "Published department resources", "verified"),
                new StatCard("Open Reports", openReports, "Unresolved material reports", "flag")
        );

        String sql = "SELECT c.code, c.title, "
                + "COALESCE(SUM(CASE WHEN m.status = 'APPROVED' THEN 1 ELSE 0 END), 0) AS approved_cnt, "
                + "COALESCE(SUM(CASE WHEN m.status = 'PENDING' THEN 1 ELSE 0 END), 0) AS pending_cnt "
                + "FROM courses c LEFT JOIN materials m ON m.course_id = c.id "
                + "WHERE c.department_id IN (" + in + ") AND c.active = TRUE "
                + "GROUP BY c.id, c.code, c.title ORDER BY c.code LIMIT 15";
        List<List<String>> rows = queryStringRows(c, sql, deptIds, 4);

        return new StaffOverview(
                Role.DEPARTMENT_DEAN,
                scopeNames,
                cards,
                "Department Courses Summary",
                List.of("Code", "Course Title", "Approved", "Pending"),
                rows
        );
    }

    private StaffOverview loadInstructorStats(Connection c, List<Assignment> matching) throws SQLException {
        List<Integer> offeringIds = distinctIds(matching);
        String in = placeholders(offeringIds.size());

        long assignedOfferings = countInt(c,
                "SELECT COUNT(*) FROM course_offerings WHERE id IN (" + in + ")", offeringIds);
        long openOfferings = countInt(c,
                "SELECT COUNT(*) FROM course_offerings WHERE id IN (" + in + ") AND status = 'OPEN'", offeringIds);
        long approvedMaterials = countInt(c,
                "SELECT COUNT(*) FROM materials WHERE course_id IN "
                        + "(SELECT DISTINCT course_id FROM course_offerings WHERE id IN (" + in + ")) "
                        + "AND status = 'APPROVED'", offeringIds);
        long pendingMaterials = countInt(c,
                "SELECT COUNT(*) FROM materials WHERE course_id IN "
                        + "(SELECT DISTINCT course_id FROM course_offerings WHERE id IN (" + in + ")) "
                        + "AND status = 'PENDING'", offeringIds);

        List<StatCard> cards = List.of(
                new StatCard("Assigned Offerings", assignedOfferings, "Active & closed sections assigned", "co_present"),
                new StatCard("Open Offerings", openOfferings, "Currently open offerings", "event_available"),
                new StatCard("Published Materials", approvedMaterials, "Approved items for your courses", "library_books"),
                new StatCard("Pending Materials", pendingMaterials, "Pending items for your courses", "pending_actions")
        );

        String sql = "SELECT c.code, c.title, CONCAT(t.academic_year, ' · S', t.semester_number, ' · Sec ', co.section) AS term_label, "
                + "co.status, "
                + "(SELECT COUNT(*) FROM materials m WHERE m.course_id = c.id AND m.status = 'APPROVED') AS approved_cnt "
                + "FROM course_offerings co "
                + "JOIN courses c ON c.id = co.course_id "
                + "JOIN academic_terms t ON t.id = co.term_id "
                + "WHERE co.id IN (" + in + ") "
                + "ORDER BY t.academic_year DESC, t.semester_number, c.code, co.section";
        List<List<String>> rows = queryStringRows(c, sql, offeringIds, 5);

        return new StaffOverview(
                Role.INSTRUCTOR,
                assignedOfferings + (assignedOfferings == 1 ? " assigned course offering" : " assigned course offerings"),
                cards,
                "Your Assigned Course Offerings",
                List.of("Code", "Course Title", "Offering", "Status", "Approved Materials"),
                rows
        );
    }

    private StaffOverview loadCollegeAdminStats(Connection c, List<Assignment> matching) throws SQLException {
        List<Integer> collegeIds = distinctIds(matching);
        String scopeNames = distinctScopeNames(matching);
        String in = placeholders(collegeIds.size());

        long activeUsers = countInt(c,
                "SELECT COUNT(*) FROM users WHERE active = TRUE AND college_id IN (" + in + ")", collegeIds);
        long departments = countInt(c,
                "SELECT COUNT(*) FROM departments WHERE college_id IN (" + in + ")", collegeIds);
        long approvedMaterials = countInt(c,
                "SELECT COUNT(*) FROM materials m JOIN courses c ON c.id = m.course_id "
                        + "JOIN departments d ON d.id = c.department_id "
                        + "WHERE d.college_id IN (" + in + ") AND m.status = 'APPROVED'", collegeIds);
        long pendingItems = countInt(c,
                "SELECT COUNT(*) FROM materials m JOIN courses c ON c.id = m.course_id "
                        + "JOIN departments d ON d.id = c.department_id "
                        + "WHERE d.college_id IN (" + in + ") AND m.status = 'PENDING'", collegeIds);

        List<StatCard> cards = List.of(
                new StatCard("College Users", activeUsers, "Active accounts in your college", "group"),
                new StatCard("Departments", departments, "Departments under your college", "account_balance"),
                new StatCard("Published Materials", approvedMaterials, "Approved college resources", "library_books"),
                new StatCard("Pending Materials", pendingItems, "Awaiting department review", "hourglass_top")
        );

        String sql = "SELECT d.code, d.name, COUNT(DISTINCT c.id) AS course_cnt, "
                + "COALESCE(SUM(CASE WHEN m.status = 'APPROVED' THEN 1 ELSE 0 END), 0) AS approved_cnt, "
                + "COALESCE(SUM(CASE WHEN m.status = 'PENDING' THEN 1 ELSE 0 END), 0) AS pending_cnt "
                + "FROM departments d "
                + "LEFT JOIN courses c ON c.department_id = d.id AND c.active = TRUE "
                + "LEFT JOIN materials m ON m.course_id = c.id "
                + "WHERE d.college_id IN (" + in + ") "
                + "GROUP BY d.id, d.code, d.name ORDER BY d.code";
        List<List<String>> rows = queryStringRows(c, sql, collegeIds, 5);

        return new StaffOverview(
                Role.COLLEGE_ADMIN,
                scopeNames,
                cards,
                "College Departments Summary",
                List.of("Dept Code", "Department", "Courses", "Approved", "Pending"),
                rows
        );
    }

    private StaffOverview loadSystemAdminStats(Connection c) throws SQLException {
        long activeUsers = countInt(c, "SELECT COUNT(*) FROM users WHERE active = TRUE", List.of());
        long totalMaterials = countInt(c, "SELECT COUNT(*) FROM materials", List.of());
        long pendingMaterials = countInt(c, "SELECT COUNT(*) FROM materials WHERE status = 'PENDING'", List.of());
        long openReports = countInt(c, "SELECT COUNT(*) FROM material_reports WHERE resolved = FALSE", List.of());

        List<StatCard> cards = List.of(
                new StatCard("Active Users", activeUsers, "Active platform accounts", "group"),
                new StatCard("Total Materials", totalMaterials, "All submitted library items", "inventory_2"),
                new StatCard("Pending Reviews", pendingMaterials, "Submissions awaiting review", "hourglass_top"),
                new StatCard("Open Reports", openReports, "Unresolved content reports", "flag")
        );

        String sql = "SELECT col.code, col.name, COUNT(DISTINCT d.id) AS dept_cnt, "
                + "COUNT(DISTINCT c.id) AS course_cnt, "
                + "COALESCE(SUM(CASE WHEN m.status = 'PENDING' THEN 1 ELSE 0 END), 0) AS pending_cnt "
                + "FROM colleges col "
                + "LEFT JOIN departments d ON d.college_id = col.id "
                + "LEFT JOIN courses c ON c.department_id = d.id AND c.active = TRUE "
                + "LEFT JOIN materials m ON m.course_id = c.id "
                + "GROUP BY col.id, col.code, col.name ORDER BY col.code";
        List<List<String>> rows = queryStringRows(c, sql, List.of(), 5);

        return new StaffOverview(
                Role.SYSTEM_ADMIN,
                "All Colleges & Platform Scope",
                cards,
                "Platform Colleges Summary",
                List.of("College Code", "College Name", "Departments", "Courses", "Pending Reviews"),
                rows
        );
    }

    private static List<Integer> distinctIds(List<Assignment> assignments) {
        Set<Integer> ids = new LinkedHashSet<>();
        for (Assignment a : assignments) {
            if (a.scope().id() >= 0) {
                ids.add(a.scope().id());
            }
        }
        return new ArrayList<>(ids);
    }

    private static String distinctScopeNames(List<Assignment> assignments) {
        return assignments.stream()
                .map(a -> a.scope().name())
                .filter(n -> n != null && !n.isBlank())
                .distinct()
                .collect(Collectors.joining(", "));
    }

    private static String placeholders(int count) {
        return String.join(", ", Collections.nCopies(count, "?"));
    }

    private static long countInt(Connection c, String sql, List<Integer> params) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) {
                ps.setInt(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0L;
            }
        }
    }

    private static List<List<String>> queryStringRows(Connection c, String sql, List<Integer> params, int cols)
            throws SQLException {
        List<List<String>> rows = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) {
                ps.setInt(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    List<String> row = new ArrayList<>(cols);
                    for (int col = 1; col <= cols; col++) {
                        String val = rs.getString(col);
                        row.add(val == null ? "" : val);
                    }
                    rows.add(row);
                }
            }
        }
        return rows;
    }
}
