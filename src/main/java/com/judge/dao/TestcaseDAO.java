package com.judge.dao;

import com.judge.database.Database;
import com.judge.models.Testcase;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TestcaseDAO {

    public List<Testcase> getTestcasesByProblemId(int problemId) {
        List<Testcase> testcases = new ArrayList<>();
        String sql = "SELECT * FROM Testcases WHERE problem_id = ? AND deleted_at IS NULL";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, problemId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    testcases.add(mapResultSetToTestcase(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return testcases;
    }

    public boolean addTestcase(Testcase testcase) {
        String sql = "INSERT INTO Testcases (problem_id, input_data, expected_output, is_hidden, is_ai_generated, ai_explanation) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            setTestcaseParameters(pstmt, testcase);
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        testcase.setId(rs.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteTestcase(int id) {
        // Soft-delete
        String sql = "UPDATE Testcases SET deleted_at = NOW() WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private void setTestcaseParameters(PreparedStatement pstmt, Testcase testcase) throws SQLException {
        pstmt.setInt(1, testcase.getProblemId());
        pstmt.setString(2, testcase.getInputData());
        pstmt.setString(3, testcase.getExpectedOutput());
        pstmt.setBoolean(4, testcase.getIsHidden());
        pstmt.setBoolean(5, testcase.getIsAiGenerated());
        pstmt.setString(6, testcase.getAiExplanation());
    }

    private Testcase mapResultSetToTestcase(ResultSet rs) throws SQLException {
        return new Testcase(
                rs.getInt("id"),
                rs.getInt("problem_id"),
                rs.getString("input_data"),
                rs.getString("expected_output"),
                rs.getBoolean("is_hidden"),
                rs.getBoolean("is_ai_generated"),
                rs.getString("ai_explanation")
        );
    }
}
