
package com.logistics.controller;

import com.logistics.database.DatabaseConnection;
import com.logistics.model.User;
import com.logistics.view.AdminDashboard;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

public class AdminController {

    private final AdminDashboard view;
    private final User currentUser;

    public AdminController(AdminDashboard view, User user) {

        this.view = view;
        this.currentUser = user;

        // =====================================
        // USER MANAGEMENT BUTTONS
        // =====================================

        view.getAddUserButton().setOnAction(e -> addUser());

        view.getUpdateUserButton().setOnAction(e -> updateUser());

        view.getDeleteUserButton().setOnAction(e -> deleteUser());

        view.getClearUserButton().setOnAction(
            e -> view.clearUserFields()
        );

        view.getRefreshUsersButton().setOnAction(
            e -> loadUsers()
        );

        // =====================================
        // HUB MANAGEMENT BUTTONS
        // =====================================

        view.getAddHubButton().setOnAction(e -> addHub());

        view.getUpdateHubButton().setOnAction(e -> updateHub());

        view.getDeleteHubButton().setOnAction(e -> deleteHub());

        view.getClearHubButton().setOnAction(
            e -> view.clearHubFields()
        );

        view.getRefreshHubsButton().setOnAction(
            e -> loadHubs()
        );

        // =====================================
        // OTHER MANAGEMENT BUTTONS
        // =====================================

        view.getRefreshRatesButton().setOnAction(
            e -> loadRates()
        );

        view.getRefreshLogsButton().setOnAction(
            e -> loadLogs()
        );

        // =====================================
        // USER TABLE SELECTION
        // =====================================

        view.getUserTable().getSelectionModel()
            .selectedItemProperty()
            .addListener((obs, oldRow, newRow) -> {

                if (newRow != null) {

                    view.getUsernameField().setText(newRow.get(1));

                    view.getFullNameField().setText(newRow.get(2));

                    view.getRoleComboBox().setValue(newRow.get(3));

                    view.getPasswordField().clear();
                }
            });

        // =====================================
        // HUB TABLE SELECTION
        // =====================================

        view.getHubTable().getSelectionModel()
            .selectedItemProperty()
            .addListener((obs, oldRow, newRow) -> {

                if (newRow != null) {

                    view.getHubNameField().setText(newRow.get(1));

                    view.getHubCityField().setText(newRow.get(2));

                    view.getHubStateField().setText(newRow.get(3));
                }
            });

        // =====================================
        // LOAD DATABASE DATA
        // =====================================

        loadUsers();
        loadHubs();
        loadRates();
        loadLogs();
    }

    // =====================================
    // LOAD USERS
    // =====================================

    private void loadUsers() {

        String sql =
            "SELECT USER_ID, USERNAME, FULL_NAME, ROLE " +
            "FROM APP_USER ORDER BY USER_ID";

        loadTable(
            sql,
            view.getUserTable(),
            new String[]{
                "User ID", "Username", "Full Name", "Role"
            },
            "Users loaded."
        );
    }

    // =====================================
    // LOAD HUBS
    // =====================================

    private void loadHubs() {

        String sql =
            "SELECT HUB_ID, HUB_NAME, CITY, STATE " +
            "FROM HUB ORDER BY HUB_ID";

        loadTable(
            sql,
            view.getHubTable(),
            new String[]{
                "Hub ID", "Hub Name", "City", "State"
            },
            "Hubs loaded."
        );
    }

    // =====================================
    // LOAD SHIPPING RATES
    // =====================================

    private void loadRates() {

        String sql =
            "SELECT RATE_ID, ZONE_CODE, ZONE_NAME, " +
            "BASE_FEE, RATE_PER_KG, " +
            "VOLUMETRIC_DIVISOR, ACTIVE_FLAG " +
            "FROM SHIPPING_RATES ORDER BY RATE_ID";

        loadTable(
            sql,
            view.getRateTable(),
            new String[]{
                "Rate ID",
                "Zone Code",
                "Zone Name",
                "Base Fee",
                "Rate Per KG",
                "Volumetric Divisor",
                "Active"
            },
            "Shipping rates loaded."
        );
    }

    // =====================================
    // LOAD SYSTEM LOGS
    // =====================================

    private void loadLogs() {

        String sql =
            "SELECT LOG_ID, USER_ID, LOGGED_AT, ACTION " +
            "FROM SYSTEM_LOG ORDER BY LOGGED_AT DESC";

        loadTable(
            sql,
            view.getLogTable(),
            new String[]{
                "Log ID", "User ID", "Logged At", "Action"
            },
            "System logs loaded."
        );
    }

    // =====================================
    // GENERAL TABLE LOADER
    // =====================================

    private void loadTable(
            String sql,
            javafx.scene.control.TableView<
                ObservableList<String>> table,
            String[] columnNames,
            String successMessage) {

        ObservableList<ObservableList<String>> rows =
            FXCollections.observableArrayList();

        try (
            Connection connection =
                DatabaseConnection.getConnection();

            PreparedStatement statement =
                connection.prepareStatement(sql);

            ResultSet resultSet =
                statement.executeQuery()
        ) {

            while (resultSet.next()) {

                ObservableList<String> row =
                    FXCollections.observableArrayList();

                for (int i = 1; i <= columnNames.length; i++) {

                    Object value = resultSet.getObject(i);

                    row.add(
                        value == null ? "" : value.toString()
                    );
                }

                rows.add(row);
            }

            view.displayTable(table, columnNames, rows);

            view.setStatus(
                successMessage + " Total records: " + rows.size()
            );

        } catch (SQLException e) {

            view.setStatus("Database error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // =====================================
    // ADD USER
    // =====================================

    private void addUser() {

        String username =
            view.getUsernameField().getText().trim();

        String fullName =
            view.getFullNameField().getText().trim();

        String password =
            view.getPasswordField().getText();

        String role =
            view.getRoleComboBox().getValue();

        if (username.isEmpty() ||
            fullName.isEmpty() ||
            password.isEmpty() ||
            role == null) {

            showAlert(
                Alert.AlertType.WARNING,
                "Missing Information",
                "Please fill in all fields."
            );
            return;
        }

        try {

            String passwordHash =
                PasswordHasher.hashPassword(password);

            String sql =
                "INSERT INTO APP_USER " +
                "(USERNAME, FULL_NAME, ROLE, PASSWORD_HASH) " +
                "VALUES (?, ?, ?, ?)";

            try (
                Connection connection =
                    DatabaseConnection.getConnection();

                PreparedStatement statement =
                    connection.prepareStatement(sql)
            ) {

                statement.setString(1, username);
                statement.setString(2, fullName);
                statement.setString(3, role);
                statement.setString(4, passwordHash);

                statement.executeUpdate();
            }

            view.clearUserFields();
            loadUsers();

            showAlert(
                Alert.AlertType.INFORMATION,
                "Success",
                "User added successfully."
            );

        } catch (SQLException e) {

            showAlert(
                Alert.AlertType.ERROR,
                "Database Error",
                e.getMessage()
            );

            e.printStackTrace();

        } catch (Exception e) {

            showAlert(
                Alert.AlertType.ERROR,
                "Password Error",
                e.getMessage()
            );
        }
    }

    // =====================================
    // UPDATE USER
    // =====================================

    private void updateUser() {

        ObservableList<String> selected =
            view.getUserTable()
                .getSelectionModel()
                .getSelectedItem();

        if (selected == null) {

            showAlert(
                Alert.AlertType.WARNING,
                "No Selection",
                "Please select a user from the table first."
            );
            return;
        }

        int userId = Integer.parseInt(selected.get(0));

        String username =
            view.getUsernameField().getText().trim();

        String fullName =
            view.getFullNameField().getText().trim();

        String role =
            view.getRoleComboBox().getValue();

        if (username.isEmpty() ||
            fullName.isEmpty() ||
            role == null) {

            showAlert(
                Alert.AlertType.WARNING,
                "Missing Information",
                "Username, full name and role are required."
            );
            return;
        }

        String sql =
            "UPDATE APP_USER " +
            "SET USERNAME = ?, FULL_NAME = ?, ROLE = ? " +
            "WHERE USER_ID = ?";

        try (
            Connection connection =
                DatabaseConnection.getConnection();

            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {

            statement.setString(1, username);
            statement.setString(2, fullName);
            statement.setString(3, role);
            statement.setInt(4, userId);

            int result = statement.executeUpdate();

            if (result > 0) {

                view.clearUserFields();
                loadUsers();

                showAlert(
                    Alert.AlertType.INFORMATION,
                    "Success",
                    "User updated successfully."
                );
            }

        } catch (SQLException e) {

            showAlert(
                Alert.AlertType.ERROR,
                "Database Error",
                e.getMessage()
            );

            e.printStackTrace();
        }
    }

    // =====================================
    // DELETE USER
    // =====================================

    private void deleteUser() {

        ObservableList<String> selected =
            view.getUserTable()
                .getSelectionModel()
                .getSelectedItem();

        if (selected == null) {

            showAlert(
                Alert.AlertType.WARNING,
                "No Selection",
                "Please select a user first."
            );
            return;
        }

        int userId = Integer.parseInt(selected.get(0));

        if (userId == currentUser.getUserId()) {

            showAlert(
                Alert.AlertType.WARNING,
                "Operation Not Allowed",
                "You cannot delete your own administrator account."
            );
            return;
        }

        Alert confirmation = new Alert(
            Alert.AlertType.CONFIRMATION,
            "Are you sure you want to delete this user?",
            ButtonType.YES,
            ButtonType.NO
        );

        confirmation.setHeaderText("Confirm User Deletion");

        if (confirmation.showAndWait().orElse(ButtonType.NO)
                != ButtonType.YES) {
            return;
        }

        String sql =
            "DELETE FROM APP_USER WHERE USER_ID = ?";

        try (
            Connection connection =
                DatabaseConnection.getConnection();

            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {

            statement.setInt(1, userId);

            int result = statement.executeUpdate();

            if (result > 0) {

                view.clearUserFields();
                loadUsers();

                showAlert(
                    Alert.AlertType.INFORMATION,
                    "Success",
                    "User deleted successfully."
                );
            }

        } catch (SQLException e) {

            showAlert(
                Alert.AlertType.ERROR,
                "Delete Failed",
                "The user may be referenced by other records. " +
                "Check database foreign key constraints.\n\n" +
                e.getMessage()
            );

            e.printStackTrace();
        }
    }

    // =====================================
    // ADD HUB
    // =====================================

    private void addHub() {

        String name =
            view.getHubNameField().getText().trim();

        String city =
            view.getHubCityField().getText().trim();

        String state =
            view.getHubStateField().getText().trim();

        if (name.isEmpty() ||
            city.isEmpty() ||
            state.isEmpty()) {

            showAlert(
                Alert.AlertType.WARNING,
                "Missing Information",
                "Please fill in all hub information."
            );
            return;
        }

        String sql =
            "INSERT INTO HUB (HUB_NAME, CITY, STATE) " +
            "VALUES (?, ?, ?)";

        try (
            Connection connection =
                DatabaseConnection.getConnection();

            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {

            statement.setString(1, name);
            statement.setString(2, city);
            statement.setString(3, state);

            statement.executeUpdate();

            view.clearHubFields();
            loadHubs();

            showAlert(
                Alert.AlertType.INFORMATION,
                "Success",
                "Hub added successfully."
            );

        } catch (SQLException e) {

            showAlert(
                Alert.AlertType.ERROR,
                "Database Error",
                e.getMessage()
            );

            e.printStackTrace();
        }
    }

    // =====================================
    // UPDATE HUB
    // =====================================

    private void updateHub() {

        ObservableList<String> selected =
            view.getHubTable()
                .getSelectionModel()
                .getSelectedItem();

        if (selected == null) {

            showAlert(
                Alert.AlertType.WARNING,
                "No Selection",
                "Please select a hub first."
            );
            return;
        }

        String name =
            view.getHubNameField().getText().trim();

        String city =
            view.getHubCityField().getText().trim();

        String state =
            view.getHubStateField().getText().trim();

        if (name.isEmpty() ||
            city.isEmpty() ||
            state.isEmpty()) {

            showAlert(
                Alert.AlertType.WARNING,
                "Missing Information",
                "Please fill in all hub fields."
            );
            return;
        }

        int hubId = Integer.parseInt(selected.get(0));

        String sql =
            "UPDATE HUB " +
            "SET HUB_NAME = ?, CITY = ?, STATE = ? " +
            "WHERE HUB_ID = ?";

        try (
            Connection connection =
                DatabaseConnection.getConnection();

            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {

            statement.setString(1, name);
            statement.setString(2, city);
            statement.setString(3, state);
            statement.setInt(4, hubId);

            int result = statement.executeUpdate();

            if (result > 0) {

                view.clearHubFields();
                loadHubs();

                showAlert(
                    Alert.AlertType.INFORMATION,
                    "Success",
                    "Hub updated successfully."
                );
            }

        } catch (SQLException e) {

            showAlert(
                Alert.AlertType.ERROR,
                "Database Error",
                e.getMessage()
            );

            e.printStackTrace();
        }
    }

    // =====================================
    // DELETE HUB
    // =====================================

    private void deleteHub() {

        ObservableList<String> selected =
            view.getHubTable()
                .getSelectionModel()
                .getSelectedItem();

        if (selected == null) {

            showAlert(
                Alert.AlertType.WARNING,
                "No Selection",
                "Please select a hub first."
            );
            return;
        }

        int hubId = Integer.parseInt(selected.get(0));

        Alert confirmation = new Alert(
            Alert.AlertType.CONFIRMATION,
            "Are you sure you want to delete this hub?",
            ButtonType.YES,
            ButtonType.NO
        );

        confirmation.setHeaderText("Confirm Hub Deletion");

        if (confirmation.showAndWait().orElse(ButtonType.NO)
                != ButtonType.YES) {
            return;
        }

        String checkSql =
            "SELECT " +
            "(SELECT COUNT(*) FROM PARCEL WHERE HUB_ID = ?) + " +
            "(SELECT COUNT(*) FROM TRACKING_EVENT WHERE HUB_ID = ?) " +
            "AS REF_COUNT FROM DUAL";

        String deleteSql =
            "DELETE FROM HUB WHERE HUB_ID = ?";

        try (
            Connection connection =
                DatabaseConnection.getConnection()
        ) {

            try (
                PreparedStatement checkStatement =
                    connection.prepareStatement(checkSql)
            ) {

                checkStatement.setInt(1, hubId);
                checkStatement.setInt(2, hubId);

                try (ResultSet rs = checkStatement.executeQuery()) {

                    if (rs.next() && rs.getInt("REF_COUNT") > 0) {

                        showAlert(
                            Alert.AlertType.WARNING,
                            "Deletion Not Allowed",
                            "This hub is referenced by parcels or " +
                            "tracking events. It cannot be deleted."
                        );

                        return;
                    }
                }
            }

            try (
                PreparedStatement deleteStatement =
                    connection.prepareStatement(deleteSql)
            ) {

                deleteStatement.setInt(1, hubId);

                int result = deleteStatement.executeUpdate();

                if (result > 0) {

                    view.clearHubFields();
                    loadHubs();

                    showAlert(
                        Alert.AlertType.INFORMATION,
                        "Success",
                        "Hub deleted successfully."
                    );
                }
            }

        } catch (SQLException e) {

            showAlert(
                Alert.AlertType.ERROR,
                "Delete Failed",
                "The hub may be referenced by another record.\n\n" +
                e.getMessage()
            );

            e.printStackTrace();
        }
    }

    // =====================================
    // ALERT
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
