package projectbp2.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/bp2_project";
    private static final String USER = "root";
    private static final String PASSWORD = "wahyu@hkm#485"; // Isi password MySQL Anda

    public static Connection getConnection() throws SQLException {
        try {
            // Pastikan driver MySQL terload
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL Driver tidak ditemukan!", e);
        }
    }

    // Optional: Method untuk close connection
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                System.err.println("Gagal menutup koneksi: " + e.getMessage());
            }
        }
    }
}