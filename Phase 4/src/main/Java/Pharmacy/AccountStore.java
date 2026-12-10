package Pharmacy;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Locale;

public class AccountStore {

    // Normalizes email so uppercase and lowercase addresses match.
    private static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    // Finds a registered account in MySQL using its email address.
    public static Account find(String email) {
        if (email == null || email.trim().isEmpty()) {
            return null;
        }

        String sql = "SELECT name, phone, email, password_hash "
                   + "FROM users WHERE email = ?";

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            // Supplies the email safely to the SQL query.
            statement.setString(1, normalizeEmail(email));

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    // Recreates the Account object from saved database details.
                    return new Account(
                            result.getString("name"),
                            result.getString("phone"),
                            result.getString("email"),
                            result.getString("password_hash"));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Could not find account in MySQL.", e);
        }

        // Returns null if no account has that email.
        return null;
    }

    // Saves a new account permanently in MySQL.
    public static boolean register(Account account) {
        String sql = "INSERT INTO users "
                   + "(name, phone, email, password_hash) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            // Supplies each account value to the INSERT query.
            statement.setString(1, account.getName());
            statement.setString(2, account.getPhone());
            statement.setString(3, normalizeEmail(account.getEmail()));
            statement.setString(4, account.getPasswordHash());

            // Returns true if MySQL inserts the account.
            return statement.executeUpdate() == 1;

        } catch (SQLException e) {
            // MySQL error 1062 means a duplicate value for a unique key.
            if (e.getErrorCode() == 1062) {
                return false;
            }

            throw new RuntimeException("Could not register account in MySQL.", e);
        }
    }

    // Updates the user's name and phone number in MySQL.
    public static boolean updateProfile(String email, String name, String phone) {
        String sql = "UPDATE users SET name = ?, phone = ? WHERE email = ?";

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, name);
            statement.setString(2, phone);
            statement.setString(3, normalizeEmail(email));

            // Returns true if an account row was updated.
            return statement.executeUpdate() == 1;

        } catch (SQLException e) {
            throw new RuntimeException("Could not update account profile.", e);
        }
    }
}
