
package com.logistics.controller;

import com.logistics.database.DatabaseConnection;
import com.logistics.model.User;
import com.logistics.view.StaffDashboard;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javafx.scene.control.Alert;

public class StaffController {

    private final StaffDashboard view;
    private final User user;

    private int currentParcelId = 0;
    private int currentHubId = 0;

    public StaffController(StaffDashboard view, User user) {

        this.view = view;
        this.user = user;

        // Search parcel
        view.getSearchButton().setOnAction(e -> searchParcel());

        // Update parcel status
        view.getUpdateButton().setOnAction(e -> updateStatus());

        // Assign delivery
        view.getAssignButton().setOnAction(e -> assignDelivery());

        // Load staff members
        loadStaffMembers();
    }

    // =====================================
    // 1. SEARCH PARCEL
    // =====================================

    private void searchParcel() {

        String trackingNumber = view.getTrackingNumber();

        if (trackingNumber.isEmpty()) {
            showAlert(
                Alert.AlertType.WARNING,
                "Input Error",
                "Please enter a tracking number."
            );
            return;
        }

        String sql = """
            SELECT P.PARCEL_ID,
                   P.TRACKING_NO,
                   P.HUB_ID,
                   P.CURRENT_STATUS,
                   P.EST_DELIVERY,
                   U.FULL_NAME
            FROM PARCEL P
            JOIN APP_USER U
                ON P.USER_ID = U.USER_ID
            WHERE P.TRACKING_NO = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, trackingNumber);

            try (ResultSet rs = pstmt.executeQuery()) {

                if (rs.next()) {

                    currentParcelId = rs.getInt("PARCEL_ID");
                    currentHubId = rs.getInt("HUB_ID");

                    view.setTracking(rs.getString("TRACKING_NO"));
                    view.setCustomer(rs.getString("FULL_NAME"));
                    view.setStatus(rs.getString("CURRENT_STATUS"));

                    if (rs.getDate("EST_DELIVERY") != null) {
                        view.setDeliveryDate(
                            rs.getDate("EST_DELIVERY").toString()
                        );
                    } else {
                        view.setDeliveryDate("Not available");
                    }

                    loadTrackingHistory(conn, currentParcelId);

                } else {

                    currentParcelId = 0;
                    currentHubId = 0;

                    view.clearParcelDetails();

                    showAlert(
                        Alert.AlertType.INFORMATION,
                        "Parcel Not Found",
                        "No parcel found with this tracking number."
                    );
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();

            showAlert(
                Alert.AlertType.ERROR,
                "Database Error",
                e.getMessage()
            );
        }
    }

    // =====================================
    // 2. LOAD TRACKING HISTORY
    // =====================================

    private void loadTrackingHistory(
            Connection conn,
            int parcelId) throws SQLException {

        String sql = """
            SELECT TE.EVENT_TIME,
                   TE.STATUS,
                   H.HUB_NAME
            FROM TRACKING_EVENT TE
            JOIN HUB H
                ON TE.HUB_ID = H.HUB_ID
            WHERE TE.PARCEL_ID = ?
            ORDER BY TE.EVENT_TIME ASC
            """;

        view.clearHistory();

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, parcelId);

            try (ResultSet rs = pstmt.executeQuery()) {

                while (rs.next()) {

                    String time =
                        rs.getTimestamp("EVENT_TIME").toString();

                    String status = rs.getString("STATUS");

                    String hub = rs.getString("HUB_NAME");

                    view.addHistory(
                        time + " | " + status + " | " + hub
                    );
                }
            }
        }
    }

    // =====================================
    // 3. UPDATE PARCEL STATUS
    // =====================================

    private void updateStatus() {

        if (currentParcelId == 0) {

            showAlert(
                Alert.AlertType.WARNING,
                "Input Error",
                "Please search for a parcel first."
            );

            return;
        }

        String newStatus = view.getSelectedStatus();

        if (newStatus == null || newStatus.isBlank()) {

            showAlert(
                Alert.AlertType.WARNING,
                "Input Error",
                "Please select a new parcel status."
            );

            return;
        }

        String updateSql = """
            UPDATE PARCEL
            SET CURRENT_STATUS = ?
            WHERE PARCEL_ID = ?
            """;

        String insertSql = """
            INSERT INTO TRACKING_EVENT
            (PARCEL_ID, USER_ID, HUB_ID, EVENT_TIME, STATUS)
            VALUES (?, ?, ?, SYSTIMESTAMP, ?)
            """;

        try (Connection conn = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try (
                PreparedStatement updateStmt =
                    conn.prepareStatement(updateSql);

                PreparedStatement insertStmt =
                    conn.prepareStatement(insertSql)
            ) {

                updateStmt.setString(1, newStatus);
                updateStmt.setInt(2, currentParcelId);

                int updated = updateStmt.executeUpdate();

                if (updated != 1) {
                    throw new SQLException(
                        "Parcel status update failed."
                    );
                }

                insertStmt.setInt(1, currentParcelId);
                insertStmt.setInt(2, user.getUserId());
                insertStmt.setInt(3, currentHubId);
                insertStmt.setString(4, newStatus);

                insertStmt.executeUpdate();

                conn.commit();

            } catch (SQLException e) {

                conn.rollback();
                throw e;
            }

        } catch (SQLException e) {

            e.printStackTrace();

            showAlert(
                Alert.AlertType.ERROR,
                "Database Error",
                e.getMessage()
            );

            return;
        }

        // Refresh displayed information after successful commit
        view.setStatus(newStatus);

        try (Connection conn = DatabaseConnection.getConnection()) {

            loadTrackingHistory(conn, currentParcelId);

        } catch (SQLException e) {

            e.printStackTrace();
        }

        showAlert(
            Alert.AlertType.INFORMATION,
            "Success",
            "Parcel status updated successfully!"
        );
    }

    // =====================================
    // 4. LOAD STAFF MEMBERS
    // =====================================

    private void loadStaffMembers() {

        String sql = """
            SELECT USER_ID, FULL_NAME, USERNAME
            FROM APP_USER
            WHERE UPPER(TRIM(ROLE)) = 'STAFF'
            ORDER BY USER_ID
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            view.getStaffComboBox().getItems().clear();

            while (rs.next()) {

                int staffId = rs.getInt("USER_ID");

                String fullName = rs.getString("FULL_NAME");

                String username = rs.getString("USERNAME");

                String option = staffId + " | "
                    + fullName + " (" + username + ")";

                view.addStaffOption(option);
            }

        } catch (SQLException e) {

            e.printStackTrace();

            showAlert(
                Alert.AlertType.ERROR,
                "Database Error",
                "Unable to load staff members: " + e.getMessage()
            );
        }
    }

    // =====================================
    // 5. ASSIGN DELIVERY
    // =====================================

    private void assignDelivery() {

        if (currentParcelId == 0) {

            showAlert(
                Alert.AlertType.WARNING,
                "Input Error",
                "Please search for a parcel first."
            );

            return;
        }

        String selectedStaff = view.getSelectedStaff();

        String routeName = view.getRouteName();

        if (selectedStaff == null || selectedStaff.isBlank()) {

            showAlert(
                Alert.AlertType.WARNING,
                "Input Error",
                "Please select delivery staff."
            );

            return;
        }

        if (routeName.isEmpty()) {

            showAlert(
                Alert.AlertType.WARNING,
                "Input Error",
                "Please enter a delivery route."
            );

            return;
        }

        int staffId;

        try {

            staffId = Integer.parseInt(
                selectedStaff.split("\\|")[0].trim()
            );

        } catch (NumberFormatException e) {

            showAlert(
                Alert.AlertType.ERROR,
                "Input Error",
                "Invalid staff selection."
            );

            return;
        }

        String insertSql = """
            INSERT INTO DELIVERY_ASSIGNMENT
            (USER_ID, ROUTE_NAME)
            VALUES (?, ?)
            """;

        String updateSql = """
            UPDATE PARCEL
            SET ASSIGNMENT_ID = ?
            WHERE PARCEL_ID = ?
            """;

        int assignmentId;

        try (Connection conn = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try (
                PreparedStatement insertStmt =
                    conn.prepareStatement(
                        insertSql,
                        new String[]{"ASSIGNMENT_ID"}
                    );

                PreparedStatement updateStmt =
                    conn.prepareStatement(updateSql)
            ) {

                insertStmt.setInt(1, staffId);
                insertStmt.setString(2, routeName);

                int inserted = insertStmt.executeUpdate();

                if (inserted != 1) {
                    throw new SQLException(
                        "Failed to create delivery assignment."
                    );
                }

                try (ResultSet rs = insertStmt.getGeneratedKeys()) {

                    if (!rs.next()) {
                        throw new SQLException(
                            "Unable to retrieve assignment ID."
                        );
                    }

                    assignmentId = rs.getInt(1);
                }

                updateStmt.setInt(1, assignmentId);
                updateStmt.setInt(2, currentParcelId);

                int updated = updateStmt.executeUpdate();

                if (updated != 1) {
                    throw new SQLException(
                        "Failed to update parcel assignment."
                    );
                }

                conn.commit();

            } catch (SQLException e) {

                conn.rollback();
                throw e;
            }

        } catch (SQLException e) {

            e.printStackTrace();

            showAlert(
                Alert.AlertType.ERROR,
                "Database Error",
                e.getMessage()
            );

            return;
        }

        showAlert(
            Alert.AlertType.INFORMATION,
            "Delivery Assignment Successful",
            "Delivery assigned successfully!\n\n"
            + "Assignment ID: " + assignmentId
            + "\nStaff: " + selectedStaff
            + "\nRoute: " + routeName
        );
    }

    // =====================================
    // 6. ALERT MESSAGE
    // =====================================

    private void showAlert(
            Alert.AlertType type,
            String title,
            String message) {

        Alert alert = new Alert(type);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }
}

