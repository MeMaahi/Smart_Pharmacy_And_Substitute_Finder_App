package Pharmacy;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Database {

    private static final String URL =
            "jdbc:mysql://localhost:3306/smart_pharmacy"
            + "?useSSL=false&serverTimezone=UTC";

    private static final String USER = "root";

    // Replace this with your actual MySQL password.
    private static final String PASSWORD = "ADBMS@2026";

    public static Connection getConnection() throws SQLException {
        try {
            // Explicitly load the MySQL JDBC driver.
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                    "MySQL JDBC driver was not found in the application.", e);
        }

        // Open the connection to the smart_pharmacy database.
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
