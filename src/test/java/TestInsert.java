import com.judge.database.Database;
import java.sql.*;

public class TestInsert {
    public static void main(String[] args) {
        String sql = "INSERT INTO Problems (title, content_text, image_url, time_limit, memory_limit, checker_code, checker_language) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, "Test Title");
            pstmt.setString(2, "Test Content");
            pstmt.setString(3, "");
            pstmt.setInt(4, 1000);
            pstmt.setInt(5, 256);
            pstmt.setString(6, "");
            pstmt.setString(7, "C++");
            pstmt.executeUpdate();
            System.out.println("SUCCESS");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
