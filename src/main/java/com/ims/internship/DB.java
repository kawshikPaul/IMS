package com.ims.internship;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DB {
    private static final String URL = "jdbc:mysql://localhost:3306/ims_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&rewriteBatchedStatements=true";
    private static final String USER = "root";
    private static final String PASSWORD = "pal2202036";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("✅ MySQL Driver loaded");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            System.out.println("❌ MySQL Driver not found");
        }
    }

    public static Connection connect() throws SQLException {
        Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
        System.out.println("✅ Database connected: " + conn.getCatalog());
        return conn;
    }

    public static void testConnection() {
        try (Connection conn = connect()) {
            System.out.println("✅ Connection test successful");
        } catch (SQLException e) {
            System.out.println("❌ Connection test failed: " + e.getMessage());
        }
    }
}