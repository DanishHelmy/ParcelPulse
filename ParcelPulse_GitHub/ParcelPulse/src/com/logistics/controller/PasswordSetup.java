
package com.logistics.controller;

import java.sql.Connection;
import java.sql.PreparedStatement;

import com.logistics.database.DatabaseConnection;

public class PasswordSetup {

    public static void main(String[] args) {

        String[][] users = {
            {"Customer@123", "customer01"},
            {"Staff@123", "staff01"},
            {"Admin@123", "admin01"}
        };

        String sql =
            "UPDATE APP_USERS SET PASSWORD_HASH = ? " +
            "WHERE USERNAME = ?";

        try (Connection con =
                DatabaseConnection.getConnection();
             PreparedStatement ps =
                con.prepareStatement(sql)) {

            for (String[] user : users) {

                String hash =
                    PasswordHasher.hashPassword(user[0]);

                ps.setString(1, hash);
                ps.setString(2, user[1]);

                int rows = ps.executeUpdate();

                System.out.println(
                    user[1] + " updated: " + rows
                );
            }

            System.out.println(
                "Password initialization completed."
            );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
