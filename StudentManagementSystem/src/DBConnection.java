import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DBConnection.java
 * Centralizes JDBC connection setup so credentials/config live in ONE place.
 *
 * IMPORTANT: Update DB_URL, DB_USER, DB_PASSWORD below to match your local
 * MySQL setup before running the app.
 */
public class DBConnection {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/student_management?useSSL=false&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "your_mysql_password"; // <-- change this

    /**
     * Opens and returns a new JDBC Connection to the MySQL database.
     * Each caller is responsible for closing it (try-with-resources recommended).
     */
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found. Make sure mysql-connector-j jar is on the classpath.", e);
        }
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }
}
