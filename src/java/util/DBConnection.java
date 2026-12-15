package util;

import exception.DatabaseException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Utility class static untuk mengelola koneksi JDBC ke database MySQL bankwise_db.
 */
public class DBConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/bankwise_db";
    private static final String USER = "root";
    private static final String PASSWORD = "";
    private static Connection connection;

    private DBConnection() {
        // Mencegah instansiasi karena seluruh akses dilakukan secara static
    }

    public static synchronized Connection getConnection() throws DatabaseException {
        try {
            if (connection == null || connection.isClosed() || !connection.isValid(2)) {
                loadDriver();
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
            }
            return connection;
        } catch (SQLException e) {
            throw new DatabaseException(
                    "Gagal membuka koneksi ke database bankwise_db: " + e.getMessage(), e);
        }
    }

    public static synchronized void closeConnection() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException ignored) {
                // Diabaikan saat penutupan koneksi
            } finally {
                connection = null;
            }
        }
    }

    private static void loadDriver() throws DatabaseException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException modernDriverEx) {
            try {
                Class.forName("com.mysql.jdbc.Driver");
            } catch (ClassNotFoundException legacyDriverEx) {
                throw new DatabaseException(
                        "Driver JDBC MySQL tidak ditemukan di classpath.", modernDriverEx);
            }
        }
    }
}
