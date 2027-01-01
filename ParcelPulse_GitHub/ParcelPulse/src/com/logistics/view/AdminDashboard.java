
package com.logistics.view;

import com.logistics.model.User;
import com.logistics.controller.AdminController;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class AdminDashboard extends BorderPane {

    private TableView<ObservableList<String>> userTable;
    private TableView<ObservableList<String>> hubTable;
    private TableView<ObservableList<String>> rateTable;
    private TableView<ObservableList<String>> logTable;

    private TextField tfUsername;
    private TextField tfFullName;
    private PasswordField pfPassword;
    private ComboBox<String> cbRole;

    private Button btAddUser;
    private Button btUpdateUser;
    private Button btDeleteUser;
    private Button btClearUser;
    private Button btRefreshUsers;

    private TextField tfHubName;
    private TextField tfHubCity;
    private TextField tfHubState;

    private Button btAddHub;
    private Button btUpdateHub;
    private Button btDeleteHub;
    private Button btClearHub;
    private Button btRefreshHubs;

    private Button btRefreshRates;
    private Button btRefreshLogs;

    private Label statusLabel;

    private static final String BLUE = "#2878C8";
    private static final String BACKGROUND = "#F1F3F5";
    private static final String BORDER = "#D5D9DE";

    public AdminDashboard(User user) {

        userTable = new TableView<>();
        hubTable = new TableView<>();
        rateTable = new TableView<>();
        logTable = new TableView<>();

        createUserManagementUI();
        createHubManagementUI();

        btRefreshRates = createButton("Refresh Rates", "normal");
        btRefreshLogs = createButton("Refresh Logs", "normal");

        statusLabel = new Label("System ready.");

        createMainLayout(user);

        new AdminController(this, user);
    }

    // =====================================
    // MAIN LAYOUT
    // =====================================

    private void createMainLayout(User user) {

        setStyle("-fx-background-color: " + BACKGROUND + ";");

        // Header
        Label title = new Label("System Administrator Console");

        title.setStyle(
            "-fx-font-size: 21px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #20252B;"
        );

        Label adminInfo = new Label(
            "Admin: " + user.getUsername() +
            " (System Administrator)"
        );

        adminInfo.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-text-fill: #555555;"
        );

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        HBox header = new HBox(
            15,
            title,
            headerSpacer,
            adminInfo
        );

        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(16, 20, 16, 20));

        header.setStyle(
            "-fx-background-color: white;" +
            "-fx-border-color: transparent transparent #D5D9DE transparent;"
        );

        setTop(header);

        // Tabs
        TabPane tabPane = new TabPane();

        tabPane.setTabClosingPolicy(
            TabPane.TabClosingPolicy.UNAVAILABLE
        );

        Tab userTab = new Tab(
            "Users Module",
            createUserTab()
        );

        Tab hubTab = new Tab(
            "Hubs & Locations",
            createHubTab()
        );

        Tab rateTab = new Tab(
            "Rate Configuration",
            createRateTab()
        );

        Tab logTab = new Tab(
            "Transaction & Audit Logs",
            createLogTab()
        );

        tabPane.getTabs().addAll(
            userTab,
            hubTab,
            rateTab,
            logTab
        );

        VBox mainContent = new VBox(tabPane);

        mainContent.setPadding(new Insets(15));
        VBox.setVgrow(tabPane, Priority.ALWAYS);

        setCenter(mainContent);

        // Footer
        Label connectionLabel = new Label(
            "Database Connected: Oracle JDBC"
        );

        connectionLabel.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-text-fill: #444444;"
        );

        Label separator1 = new Label(" | ");

        Label systemLabel = new Label(
            "System Status: Operational"
        );

        systemLabel.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-text-fill: #24834A;"
        );

        Label separator2 = new Label(" | ");

        Label groupLabel = new Label("CCS3104 Group 6");

        groupLabel.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-text-fill: #444444;"
        );

        Region footerSpacer = new Region();
        HBox.setHgrow(footerSpacer, Priority.ALWAYS);

        statusLabel.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-text-fill: #555555;"
        );

        HBox footer = new HBox(
            5,
            connectionLabel,
            separator1,
            systemLabel,
            separator2,
            groupLabel,
            footerSpacer,
            statusLabel
        );

        footer.setAlignment(Pos.CENTER_LEFT);
        footer.setPadding(new Insets(9, 15, 9, 15));

        footer.setStyle(
            "-fx-background-color: white;" +
            "-fx-border-color: #D5D9DE transparent transparent transparent;"
        );

        setBottom(footer);
    }

    // =====================================
    // USER MANAGEMENT
    // =====================================

    private void createUserManagementUI() {

        tfUsername = new TextField();
        tfFullName = new TextField();
        pfPassword = new PasswordField();

        tfUsername.setPromptText("Enter username");
        tfFullName.setPromptText("Enter full name");
        pfPassword.setPromptText("Password for new user");

        cbRole = new ComboBox<>();

        cbRole.getItems().addAll(
            "CUSTOMER",
            "STAFF",
            "ADMIN"
        );

        cbRole.setPromptText("Select role");
        cbRole.setMaxWidth(Double.MAX_VALUE);

        styleInput(tfUsername);
        styleInput(tfFullName);
        styleInput(pfPassword);
        styleInput(cbRole);

        btAddUser = createButton("+ Add User", "primary");
        btUpdateUser = createButton("Update", "normal");
        btDeleteUser = createButton("Delete", "danger");
        btClearUser = createButton("Clear", "normal");
        btRefreshUsers = createButton("Refresh", "normal");
    }

    private VBox createUserTab() {

        GridPane form = new GridPane();

        form.setHgap(10);
        form.setVgap(17);
        form.setPadding(new Insets(18));

        addFormField(form, "Username:", tfUsername, 0);
        addFormField(form, "Full Name:", tfFullName, 1);
        addFormField(form, "Password:", pfPassword, 2);
        addFormField(form, "Role:", cbRole, 3);

        HBox buttons = new HBox(
            5,
            btAddUser,
            btUpdateUser,
            btDeleteUser,
            btClearUser,
            btRefreshUsers
        );

        buttons.setAlignment(Pos.CENTER_LEFT);

        VBox formPanel = createPanel(
            "Add / Update User",
            form,
            buttons
        );

        VBox tablePanel = createTablePanel(
            "Registered System Users",
            userTable,
            null
        );

        HBox content = new HBox(
            14,
            formPanel,
            tablePanel
        );

        content.setAlignment(Pos.TOP_LEFT);

        formPanel.setPrefWidth(440);
        formPanel.setMinWidth(380);
        formPanel.setMaxWidth(440);
        HBox.setHgrow(formPanel, Priority.NEVER);

        HBox.setHgrow(tablePanel, Priority.ALWAYS);
        VBox.setVgrow(content, Priority.ALWAYS);
        VBox.setVgrow(userTable, Priority.ALWAYS);

        VBox root = new VBox(content);

        root.setPadding(new Insets(12, 10, 10, 10));
        VBox.setVgrow(content, Priority.ALWAYS);

        return root;
    }

    // =====================================
    // HUB MANAGEMENT
    // =====================================

    private void createHubManagementUI() {

        tfHubName = new TextField();
        tfHubCity = new TextField();
        tfHubState = new TextField();

        tfHubName.setPromptText("Enter hub name");
        tfHubCity.setPromptText("Enter city");
        tfHubState.setPromptText("Enter state");

        styleInput(tfHubName);
        styleInput(tfHubCity);
        styleInput(tfHubState);

        btAddHub = createButton("+ Add Hub", "primary");
        btUpdateHub = createButton("Update", "normal");
        btDeleteHub = createButton("Delete", "danger");
        btClearHub = createButton("Clear Form", "normal");
        btRefreshHubs = createButton("Refresh", "normal");
    }

    private VBox createHubTab() {

        GridPane form = new GridPane();

        form.setHgap(10);
        form.setVgap(17);
        form.setPadding(new Insets(18));

        addFormField(form, "Hub Name:", tfHubName, 0);
        addFormField(form, "City:", tfHubCity, 1);
        addFormField(form, "State:", tfHubState, 2);

        HBox buttons = new HBox(
            6,
            btAddHub,
            btUpdateHub,
            btDeleteHub,
            btClearHub,
            btRefreshHubs
        );

        buttons.setAlignment(Pos.CENTER_LEFT);

        VBox formPanel = createPanel(
            "Add / Update Hub Location",
            form,
            buttons
        );

        VBox tablePanel = createTablePanel(
            "Registered Shipping Hubs & Locations",
            hubTable,
            null
        );

        HBox content = new HBox(
            14,
            formPanel,
            tablePanel
        );

        formPanel.setPrefWidth(440);
        formPanel.setMinWidth(380);
        formPanel.setMaxWidth(440);
        HBox.setHgrow(formPanel, Priority.NEVER);

        HBox.setHgrow(tablePanel, Priority.ALWAYS);

        VBox root = new VBox(content);

        root.setPadding(new Insets(12, 10, 10, 10));

        VBox.setVgrow(content, Priority.ALWAYS);
        VBox.setVgrow(hubTable, Priority.ALWAYS);

        return root;
    }

    // =====================================
    // RATE MANAGEMENT
    // =====================================

    private VBox createRateTab() {

        VBox panel = createTablePanel(
            "Registered Shipping Rates",
            rateTable,
            btRefreshRates
        );

        VBox root = new VBox(panel);

        root.setPadding(new Insets(12, 10, 10, 10));

        VBox.setVgrow(panel, Priority.ALWAYS);
        VBox.setVgrow(rateTable, Priority.ALWAYS);

        return root;
    }

    // =====================================
    // LOG MANAGEMENT
    // =====================================

    private VBox createLogTab() {

        VBox panel = createTablePanel(
            "Transaction & System Audit Logs",
            logTable,
            btRefreshLogs
        );

        VBox root = new VBox(panel);

        root.setPadding(new Insets(12, 10, 10, 10));

        VBox.setVgrow(panel, Priority.ALWAYS);
        VBox.setVgrow(logTable, Priority.ALWAYS);

        return root;
    }

    // =====================================
    // COMMON COMPONENTS
    // =====================================

    private VBox createPanel(
            String heading,
            Node... contents) {

        Label title = new Label(heading);

        title.setStyle(
            "-fx-font-size: 15px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #252A30;"
        );

        HBox titleBar = new HBox(title);

        titleBar.setPadding(
            new Insets(13, 14, 13, 14)
        );

        titleBar.setStyle(
            "-fx-background-color: #F7F8FA;" +
            "-fx-border-color: transparent transparent " +
            BORDER + " transparent;"
        );

        VBox panel = new VBox();

        panel.getChildren().add(titleBar);
        panel.getChildren().addAll(contents);

        panel.setStyle(
            "-fx-background-color: white;" +
            "-fx-border-color: " + BORDER + ";" +
            "-fx-border-radius: 7px;" +
            "-fx-background-radius: 7px;"
        );

        return panel;
    }

    private VBox createTablePanel(
            String heading,
            TableView<ObservableList<String>> table,
            Node toolbar) {

        Label title = new Label(heading);

        title.setStyle(
            "-fx-font-size: 15px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #252A30;"
        );

        HBox titleBar = new HBox(title);

        titleBar.setAlignment(Pos.CENTER_LEFT);
        titleBar.setPadding(
            new Insets(13, 14, 13, 14)
        );

        titleBar.setStyle(
            "-fx-background-color: #F7F8FA;" +
            "-fx-border-color: transparent transparent " +
            BORDER + " transparent;"
        );

        VBox panel = new VBox(10);

        panel.getChildren().add(titleBar);

        if (toolbar != null) {
            HBox toolbarBox = new HBox(toolbar);
            toolbarBox.setAlignment(Pos.CENTER_LEFT);
            panel.getChildren().add(toolbarBox);
        }

        panel.getChildren().add(table);

        panel.setPadding(new Insets(0, 12, 12, 12));

        VBox.setVgrow(table, Priority.ALWAYS);

        table.setColumnResizePolicy(
        	    TableView.UNCONSTRAINED_RESIZE_POLICY
        	);
        table.setPlaceholder(
            new Label("No records available.")
        );

        table.setStyle(
            "-fx-background-color: white;" +
            "-fx-border-color: #D8DDE3;"
        );

        panel.setStyle(
            "-fx-background-color: white;" +
            "-fx-border-color: " + BORDER + ";" +
            "-fx-border-radius: 7px;" +
            "-fx-background-radius: 7px;"
        );

        return panel;
    }

    private void addFormField(
            GridPane grid,
            String label,
            Control control,
            int row) {

        Label fieldLabel = new Label(label);

        fieldLabel.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-text-fill: #333333;"
        );

        control.setMaxWidth(Double.MAX_VALUE);

        grid.add(fieldLabel, 0, row);
        grid.add(control, 1, row);

        GridPane.setHgrow(control, Priority.ALWAYS);
    }

    private void styleInput(Control control) {

        control.setStyle(
            "-fx-background-color: white;" +
            "-fx-border-color: #C8CDD3;" +
            "-fx-border-radius: 4px;" +
            "-fx-background-radius: 4px;" +
            "-fx-padding: 7px;"
        );
    }

    private Button createButton(
            String text,
            String type) {

        Button button = new Button(text);

        String background = "#E9ECEF";
        String foreground = "#30363D";

        if (type.equals("primary")) {
            background = BLUE;
            foreground = "white";
        }

        if (type.equals("danger")) {
            background = "#D9534F";
            foreground = "white";
        }

        button.setStyle(
            "-fx-background-color: " + background + ";" +
            "-fx-text-fill: " + foreground + ";" +
            "-fx-font-size: 11px;" +
            "-fx-padding: 7px 8px;" +
            "-fx-background-radius: 4px;" +
            "-fx-cursor: hand;"
        );

        return button;
    }

    // =====================================
    // TABLE DISPLAY
    // =====================================

    public void displayTable(
            TableView<ObservableList<String>> table,
            String[] columnNames,
            ObservableList<ObservableList<String>> rows) {

        table.getColumns().clear();

        for (int i = 0; i < columnNames.length; i++) {

            final int columnIndex = i;

            TableColumn<ObservableList<String>, String> column =
            	    new TableColumn<>(columnNames[i]);

            	column.setCellValueFactory(data ->
            	    new javafx.beans.property.ReadOnlyStringWrapper(
            	        data.getValue().get(columnIndex)
            	    )
            	);

            	// Set Hub Table column widths
            	if (table == hubTable) {
            	    switch (columnIndex) {
            	        case 0:
            	            column.setPrefWidth(90);
            	            break;
            	        case 1:
            	            column.setPrefWidth(280);
            	            break;
            	        case 2:
            	            column.setPrefWidth(200);
            	            break;
            	        case 3:
            	            column.setPrefWidth(150);
            	            break;
            	    }
            	}

            	table.getColumns().add(column);
        }

        table.setItems(
            FXCollections.observableArrayList(rows)
        );

        table.setColumnResizePolicy(
        	    TableView.UNCONSTRAINED_RESIZE_POLICY
        	);
    }

    // =====================================
    // USER GETTERS
    // =====================================

    public TableView<ObservableList<String>> getUserTable() {
        return userTable;
    }

    public TextField getUsernameField() {
        return tfUsername;
    }

    public TextField getFullNameField() {
        return tfFullName;
    }

    public PasswordField getPasswordField() {
        return pfPassword;
    }

    public ComboBox<String> getRoleComboBox() {
        return cbRole;
    }

    public Button getAddUserButton() {
        return btAddUser;
    }

    public Button getUpdateUserButton() {
        return btUpdateUser;
    }

    public Button getDeleteUserButton() {
        return btDeleteUser;
    }

    public Button getClearUserButton() {
        return btClearUser;
    }

    public Button getRefreshUsersButton() {
        return btRefreshUsers;
    }

    public void clearUserFields() {
        tfUsername.clear();
        tfFullName.clear();
        pfPassword.clear();
        cbRole.setValue(null);
    }

    // =====================================
    // HUB GETTERS
    // =====================================

    public TableView<ObservableList<String>> getHubTable() {
        return hubTable;
    }

    public TextField getHubNameField() {
        return tfHubName;
    }

    public TextField getHubCityField() {
        return tfHubCity;
    }

    public TextField getHubStateField() {
        return tfHubState;
    }

    public Button getAddHubButton() {
        return btAddHub;
    }

    public Button getUpdateHubButton() {
        return btUpdateHub;
    }

    public Button getDeleteHubButton() {
        return btDeleteHub;
    }

    public Button getClearHubButton() {
        return btClearHub;
    }

    public Button getRefreshHubsButton() {
        return btRefreshHubs;
    }

    public void clearHubFields() {
        tfHubName.clear();
        tfHubCity.clear();
        tfHubState.clear();
    }

    // =====================================
    // OTHER GETTERS
    // =====================================

    public TableView<ObservableList<String>> getRateTable() {
        return rateTable;
    }

    public TableView<ObservableList<String>> getLogTable() {
        return logTable;
    }

    public Button getRefreshRatesButton() {
        return btRefreshRates;
    }

    public Button getRefreshLogsButton() {
        return btRefreshLogs;
    }

    public void setStatus(String message) {
        statusLabel.setText(message);
    }
}

