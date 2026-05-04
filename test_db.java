import com.judge.database.Database;
import java.sql.*;

public class test_db {
    public static void main(String[] args) {
        String sql = "INSERT INTO Problems (title, content_text, image_path, time_limit_ms, memory_limit_kb, code_checker) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, "Test Title");
            pstmt.setString(2, "Test Content");
            pstmt.setString(3, "");
            pstmt.setInt(4, 1000);
            pstmt.setInt(5, 256);
            pstmt.setString(6, "");
            
            int affectedRows = pstmt.executeUpdate();
            System.out.println("Affected rows: " + affectedRows);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
