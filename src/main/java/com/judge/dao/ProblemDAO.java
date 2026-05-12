package com.judge.dao;

import com.judge.database.Database;
import com.judge.models.Problem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProblemDAO {

    public List<Problem> getAllProblems() {
        List<Problem> problems = new ArrayList<>();
        String sql = "SELECT * FROM Problems WHERE deleted_at IS NULL";
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                problems.add(mapResultSetToProblem(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return problems;
    }

    public Problem getProblemById(int id) {
        String sql = "SELECT * FROM Problems WHERE id = ? AND deleted_at IS NULL";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToProblem(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean addProblem(Problem problem) {
        String sql = "INSERT INTO Problems (title, content_text, image_url, image_data, time_limit, memory_limit, checker_code, checker_language, validator_code, validator_language) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            setProblemParameters(pstmt, problem);
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        problem.setId(rs.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateProblem(Problem problem) {
        String sql = "UPDATE Problems SET title=?, content_text=?, image_url=?, image_data=?, time_limit=?, memory_limit=?, checker_code=?, checker_language=?, validator_code=?, validator_language=? WHERE id=? AND deleted_at IS NULL";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            setProblemParameters(pstmt, problem);
            pstmt.setInt(11, problem.getId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteProblem(int id) {
        // Soft-delete: set deleted_at timestamp
        String sql = "UPDATE Problems SET deleted_at = NOW() WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private void setProblemParameters(PreparedStatement pstmt, Problem problem) throws SQLException {
        pstmt.setString(1, problem.getTitle());
        pstmt.setString(2, problem.getContentText());
        pstmt.setString(3, problem.getImageUrl());
        if (problem.getImageData() != null) {
            pstmt.setBytes(4, problem.getImageData());
        } else {
            pstmt.setNull(4, java.sql.Types.VARBINARY);
        }
        pstmt.setInt(5, problem.getTimeLimit());
        pstmt.setInt(6, problem.getMemoryLimit());
        pstmt.setString(7, problem.getCheckerCode());
        pstmt.setString(8, problem.getCheckerLanguage());
        pstmt.setString(9, problem.getValidatorCode());
        pstmt.setString(10, problem.getValidatorLanguage());
    }

    private Problem mapResultSetToProblem(ResultSet rs) throws SQLException {
        Problem p = new Problem(
                rs.getInt("id"),
                rs.getString("title"),
                rs.getString("content_text"),
                rs.getString("image_url"),
                rs.getInt("time_limit"),
                rs.getInt("memory_limit"),
                rs.getString("checker_code"),
                rs.getString("checker_language"),
                rs.getString("validator_code"),
                rs.getString("validator_language")
        );
        try {
            p.setImageData(rs.getBytes("image_data"));
        } catch (SQLException e) {
            // Column may not exist yet in older schema
        }
        return p;
    }
}
