
package com.logistics.controller;

import com.logistics.database.DatabaseConnection;
import com.logistics.view.CustomerDashboard;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javafx.scene.control.Alert;

public class ShippingRateController {

    private CustomerDashboard view;

    public ShippingRateController(CustomerDashboard view) {
        this.view = view;

        view.getCalculateButton().setOnAction(e -> calculateShipping());
    }

    private void calculateShipping() {

        try {
            double weight = Double.parseDouble(view.getWeight());
            double length = Double.parseDouble(view.getLength());
            double width = Double.parseDouble(view.getParcelWidth());
            double height = Double.parseDouble(view.getParcelHeight());

            if (weight <= 0 || length <= 0 || width <= 0 || height <= 0) {
                showAlert("Input Error", "All values must be greater than zero.");
                return;
            }

            String sql = """
                SELECT BASE_FEE, RATE_PER_KG, VOLUMETRIC_DIVISOR
                FROM SHIPPING_RATES
                WHERE ACTIVE_FLAG = 'Y'
                FETCH FIRST 1 ROW ONLY
                """;

            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql);
                 ResultSet rs = pstmt.executeQuery()) {

                if (rs.next()) {

                    double baseFee = rs.getDouble("BASE_FEE");
                    double perKgRate = rs.getDouble("RATE_PER_KG");
                    double divisor = rs.getDouble("VOLUMETRIC_DIVISOR");

                    double volumetricWeight =
                            (length * width * height) / divisor;

                    double chargeableWeight =
                            Math.max(weight, volumetricWeight);

                    double shippingFee =
                            baseFee + chargeableWeight * perKgRate;

                    view.setRate(String.format("RM %.2f", shippingFee));

                } else {
                    showAlert("Rate Not Found",
                            "No active shipping rate is available.");
                }
            }

        } catch (NumberFormatException e) {
            showAlert("Input Error",
                    "Please enter valid numeric values.");
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", e.getMessage());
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
