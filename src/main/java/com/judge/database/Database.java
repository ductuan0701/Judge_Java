package com.judge.database;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.SQLException;

public class Database {
    private static HikariDataSource dataSource;

    static {
        try {
            HikariConfig config = new HikariConfig();
            config.setJdbcUrl("jdbc:mysql://localhost:3306/judge_db?useSSL=false&serverTimezone=UTC");
            config.setUsername("root");
            config.setPassword("MatKhauCuaTuan123"); // Đổi thành mật khẩu của bạn
            
            // Connection Pool settings
            config.setMaximumPoolSize(10);
            config.setMinimumIdle(2);
            config.setIdleTimeout(30000);
            config.setMaxLifetime(1800000);
            config.setConnectionTimeout(10000);

            dataSource = new HikariDataSource(config);
            System.out.println("✅ HikariCP Connection Pool initialized successfully.");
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
}
