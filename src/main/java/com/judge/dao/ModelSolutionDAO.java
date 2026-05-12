package com.judge.dao;

import com.judge.database.Database;
import com.judge.models.ModelSolution;
import com.judge.models.SolutionResult;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ModelSolutionDAO {

    public List<ModelSolution> getSolutionsByProblemId(int problemId) {
        List<ModelSolution> solutions = new ArrayList<>();
        String sql = "SELECT * FROM ModelSolutions WHERE problem_id = ? AND deleted_at IS NULL";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, problemId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    solutions.add(mapResultSetToSolution(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return solutions;
    }

    public boolean addSolution(ModelSolution solution) {
        String sql = "INSERT INTO ModelSolutions (problem_id, source_code, language, expected_verdict, actual_verdict, is_ai_generated, execution_time) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, solution.getProblemId());
            pstmt.setString(2, solution.getSourceCode());
            pstmt.setString(3, solution.getLanguage());
            pstmt.setString(4, solution.getExpectedVerdict());
            pstmt.setString(5, solution.getActualVerdict());
            pstmt.setBoolean(6, solution.isAiGenerated());
            pstmt.setInt(7, solution.getExecutionTime());
            
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        solution.setId(rs.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateActualVerdict(int solutionId, String actualVerdict) {
        String sql = "UPDATE ModelSolutions SET actual_verdict = ? WHERE id = ? AND deleted_at IS NULL";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, actualVerdict);
            pstmt.setInt(2, solutionId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public void addSolutionResult(SolutionResult result) {
        String sql = "INSERT INTO SolutionResults (solution_id, testcase_id, status, execution_time, memory_used, error_message) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, result.getSolutionId());
            if (result.getTestcaseId() <= 0) {
                pstmt.setNull(2, java.sql.Types.INTEGER);
            } else {
                pstmt.setInt(2, result.getTestcaseId());
            }
            pstmt.setString(3, result.getStatus());
            pstmt.setInt(4, result.getExecutionTime());
            pstmt.setInt(5, result.getMemoryUsed());
            pstmt.setString(6, result.getErrorMessage());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public List<SolutionResult> getResultsBySolutionId(int solutionId) {
        List<SolutionResult> results = new ArrayList<>();
        String sql = "SELECT * FROM SolutionResults WHERE solution_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, solutionId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    results.add(new SolutionResult(
                            rs.getInt("id"),
                            rs.getInt("solution_id"),
                            rs.getInt("testcase_id"),
                            rs.getString("status"),
                            rs.getInt("execution_time"),
                            rs.getInt("memory_used"),
                            rs.getString("error_message")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return results;
    }

    /**
     * Xoá toàn bộ kết quả chấm cũ của một solution trước khi chấm lại.
     */
    public void deleteResultsBySolutionId(int solutionId) {
        String sql = "DELETE FROM SolutionResults WHERE solution_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, solutionId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Xoá một Solution khỏi DB.
     */
    public boolean deleteSolution(int solutionId) {
        // Soft-delete
        String sql = "UPDATE ModelSolutions SET deleted_at = NOW() WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, solutionId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Cập nhật tổng thời gian thực thi vào bảng ModelSolutions.
     */
    public boolean updateExecutionTime(int solutionId, int executionTime) {
        String sql = "UPDATE ModelSolutions SET execution_time = ? WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, executionTime);
            pstmt.setInt(2, solutionId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * ICPC/IOI Pipeline: Tìm Reference Solution (code chuẩn AC) cho một bài toán.
     * Ưu tiên: actual_verdict = 'AC' trước, sau đó expected_verdict = 'AC'.
     */
    public ModelSolution getACSolutionByProblemId(int problemId) {
        String sql = "SELECT * FROM ModelSolutions WHERE problem_id = ? AND deleted_at IS NULL AND (actual_verdict = 'AC' OR expected_verdict = 'AC') ORDER BY CASE WHEN actual_verdict = 'AC' THEN 0 ELSE 1 END LIMIT 1";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, problemId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToSolution(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    private ModelSolution mapResultSetToSolution(ResultSet rs) throws SQLException {
        return new ModelSolution(
                rs.getInt("id"),
                rs.getInt("problem_id"),
                rs.getString("source_code"),
                rs.getString("language"),
                rs.getString("expected_verdict"),
                rs.getString("actual_verdict"),
                rs.getBoolean("is_ai_generated"),
                rs.getInt("execution_time")
        );
    }
}
