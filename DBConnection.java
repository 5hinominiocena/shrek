import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3307/shrek_db";
    private static final String USER = "root";
    private static final String PASSWORD = "root"; // <-- Is this REALLY the password you type to open MySQL81? If you type a password in Workbench, put it here

    public static Connection getConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException | SQLException e) {
            throw new RuntimeException("DB Connect Failed: " + e.getMessage(), e);
        }
    }
}