
package com.logistics.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL =
        "jdbc:oracle:thin:@localhost:1521:xe";

    private static final String USERNAME = "system";
    private static final String PASSWORD = "1234";

    public static Connection getConnection() throws SQLException {

        return DriverManager.getConnection(
            URL,
            USERNAME,
            PASSWORD
        );
    }

    public static void main(String[] args) {

        try (Connection connection = getConnection()) {

            if (connection != null) {
                System.out.println(
                    "Database Connection Successful!"
                );
            }

        } catch (SQLException e) {

            System.out.println(
                "Database Connection Failed!"
            );

            e.printStackTrace();
        }
    }
}
