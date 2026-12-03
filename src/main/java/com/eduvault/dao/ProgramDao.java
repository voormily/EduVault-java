package com.eduvault.dao;

import com.eduvault.model.Program;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProgramDao {

    public List<Program> findAll(Connection c) throws SQLException {
        String sql = "SELECT p.id, p.name, p.department_id, d.college_id FROM programs p "
                + "JOIN departments d ON d.id = p.department_id ORDER BY p.name";
        List<Program> programs = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                programs.add(new Program(rs.getInt(1), rs.getString(2), rs.getInt(3), rs.getInt(4)));
            }
        }
        return programs;
    }
}
