package com.judge.database;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.io.InputStream;
import java.util.Properties;
import java.sql.Connection;
import java.sql.SQLException;

public class Database {
    private static HikariDataSource dataSource;

    static {
        try {
            Properties props = new Properties();
            try (InputStream in = Database.class.getResourceAsStream("/config.properties")) {
                if (in != null) props.load(in);
            } catch (Exception ex) {
                System.err.println("Không đọc được config.properties từ classpath: " + ex.getMessage());
            }

            String jdbcUrl = props.getProperty("db.url", "jdbc:mysql://localhost:3306/judge_db2?useSSL=false&serverTimezone=UTC");
            String dbUser = props.getProperty("db.user", "root");
            String dbPass = props.getProperty("db.password", "MatKhauCuaTuan123");

            HikariConfig config = new HikariConfig();
            config.setJdbcUrl(jdbcUrl);
            config.setUsername(dbUser);
            config.setPassword(dbPass);

            // Connection Pool settings
            config.setMaximumPoolSize(10);
            config.setMinimumIdle(2);
            config.setIdleTimeout(30000);
            config.setMaxLifetime(1800000);
            config.setConnectionTimeout(10000);

            dataSource = new HikariDataSource(config);
            System.out.println("✅ HikariCP initialized. URL=" + jdbcUrl + " user=" + dbUser);
        } catch (Exception e) {
            System.err.println("⚠ Failed to initialize HikariCP Connection Pool: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static Connection getConnection() {
        try {
            if (dataSource != null) {
                return dataSource.getConnection();
            } else {
                throw new SQLException("HikariDataSource is null");
            }
        } catch (SQLException e) {
            System.err.println("Lỗi kết nối cơ sở dữ liệu (HikariCP): " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public static void close() {
        try {
            if (dataSource != null && !dataSource.isClosed()) {
                dataSource.close();
                System.out.println("HikariCP closed.");
            }
        } catch (Exception ex) {
            System.err.println("Error closing HikariCP: " + ex.getMessage());
        }
    }
}
