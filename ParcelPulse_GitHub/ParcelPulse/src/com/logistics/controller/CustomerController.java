
package com.logistics.controller;

import com.logistics.database.DatabaseConnection;
import com.logistics.view.CustomerDashboard;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javafx.scene.control.Alert;

public class CustomerController {

    private CustomerDashboard view;

    public CustomerController(CustomerDashboard view) {
        this.view = view;

        view.getTrackButton().setOnAction(e -> trackPackage());
    }

    private void trackPackage() {

        String trackingNumber = view.getTrackingNumber();

        if (trackingNumber.isEmpty()) {
            showAlert("Input Error", "Please enter a tracking number.");
            return;
        }

        String sql = """
            SELECT TRACKING_NO, CURRENT_STATUS, EST_DELIVERY
            FROM PARCEL
            WHERE TRACKING_NO = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, trackingNumber);

            try (ResultSet rs = pstmt.executeQuery()) {

                if (rs.next()) {
                	view.setTrackingNumber(rs.getString("TRACKING_NO"));
                    view.setStatus(rs.getString("CURRENT_STATUS"));

                    if (rs.getDate("EST_DELIVERY") != null) {
                        view.setDeliveryDate(
                            rs.getDate("EST_DELIVERY").toString()
                        );
                    } else {
                        view.setDeliveryDate("Not available");
                    }

                    loadTrackingHistory(conn, trackingNumber);

                } else {

                    view.setStatus("Package Not Found");
                    view.setDeliveryDate("-");
                    view.clearHistory();

                }
            }

        } catch (SQLException e) {

            e.printStackTrace();

            showAlert(
                "Database Error",
                "Unable to retrieve package information.\n"
                + e.getMessage()
            );
        }
    }

    private void loadTrackingHistory(
            Connection conn, String trackingNumber) throws SQLException {

        String sql = """
            SELECT TE.EVENT_TIME, TE.STATUS, H.HUB_NAME
            FROM TRACKING_EVENT TE
            JOIN PARCEL P ON TE.PARCEL_ID = P.PARCEL_ID
            JOIN HUB H ON TE.HUB_ID = H.HUB_ID
            WHERE P.TRACKING_NO = ?
            ORDER BY TE.EVENT_TIME ASC
            """;

        view.clearHistory();

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, trackingNumber);

            try (ResultSet rs = pstmt.executeQuery()) {

                while (rs.next()) {

                    String time = rs.getTimestamp("EVENT_TIME").toString();
                    String status = rs.getString("STATUS");
                    String hub = rs.getString("HUB_NAME");

                    view.addHistory(
                        time + " | " + status + " | " + hub
                    );
                }
            }
        }
    }

    private void showAlert(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
