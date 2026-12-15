
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class UserDAO {

    // CREATE: Register a new user
    public boolean addUser(
            String username,
            String password,
            String fullName,
            String role) {

        if (username == null || username.trim().isEmpty()
                || password == null || password.isEmpty()
                || fullName == null || fullName.trim().isEmpty()
                || role == null || role.trim().isEmpty()) {

            System.out.println("All user fields are required.");
            return false;
        }

        String sql =
                "INSERT INTO users " +
                "(username, password_hash, full_name, role) " +
                "VALUES (?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                return false;
            }

            String passwordHash = PasswordUtil.hashPassword(password);

            try (PreparedStatement stmt = connection.prepareStatement(sql)) {

                stmt.setString(1, username.trim());
                stmt.setString(2, passwordHash);
                stmt.setString(3, fullName.trim());
                stmt.setString(4, role.trim().toUpperCase());

                stmt.executeUpdate();

                System.out.println("User account created successfully!");
                return true;
            }

        } catch (SQLException e) {

            System.out.println("Error creating user: " + e.getMessage());
            return false;
        }
    }

    // LOGIN: Authenticate user
    public Map<String, Object> login(String username, String password) {

        if (username == null || username.trim().isEmpty()
                || password == null || password.isEmpty()) {
            return null;
        }

        String sql =
                "SELECT user_id, username, password_hash, full_name, role " +
                "FROM users WHERE username = ?";

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                return null;
            }

            try (PreparedStatement stmt = connection.prepareStatement(sql)) {

                stmt.setString(1, username.trim());

                try (ResultSet rs = stmt.executeQuery()) {

                    if (rs.next()) {

                        String storedHash = rs.getString("password_hash");

                        if (PasswordUtil.verifyPassword(
                                password, storedHash)) {

                            Map<String, Object> user = new HashMap<>();

                            user.put("user_id", rs.getInt("user_id"));
                            user.put("username", rs.getString("username"));
                            user.put("full_name", rs.getString("full_name"));
                            user.put("role", rs.getString("role"));

                            System.out.println("Login successful!");
                            return user;
                        }
                    }
                }
            }

        } catch (SQLException e) {

            System.out.println("Login error: " + e.getMessage());
        }

        System.out.println("Invalid username or password.");
        return null;
    }
}
