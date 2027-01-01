
package com.logistics.controller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import com.logistics.database.DatabaseConnection;
import com.logistics.model.User;

public class LoginController {

    public User login(String username, String password) {

        String sql =
            "SELECT USER_ID, USERNAME, FULL_NAME, " +
            "ROLE, PASSWORD_HASH " +
            "FROM APP_USER " +
            "WHERE USERNAME = ?";

        try (Connection con =
                DatabaseConnection.getConnection();

             PreparedStatement ps =
                con.prepareStatement(sql)) {

            ps.setString(1, username.trim());

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    return null;
                }

                String storedHash =
                    rs.getString("PASSWORD_HASH");

                String role = rs.getString("ROLE");

                if (role == null ||
                    !role.matches("CUSTOMER|STAFF|ADMIN")) {
                    return null;
                }

                if (!PasswordHasher.verifyPassword(
                        password, storedHash)) {
                    return null;
                }

                return new User(
                    rs.getInt("USER_ID"),
                    rs.getString("USERNAME"),
                    rs.getString("FULL_NAME"),
                    null,
                    role,
                    "ACTIVE"
                );
            }

        } catch (Exception e) {

            e.printStackTrace();

            throw new RuntimeException(
                "Login database error.", e
            );
        }
    }
}

