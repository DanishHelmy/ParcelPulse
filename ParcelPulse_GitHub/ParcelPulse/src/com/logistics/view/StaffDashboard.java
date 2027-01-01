
package com.logistics.view;

import com.logistics.controller.StaffController;
import com.logistics.model.User;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class StaffDashboard extends BorderPane {

    // Parcel Search
    private TextField tfTracking = new TextField();

    private Label lblTracking = new Label("-");
    private Label lblCustomer = new Label("-");
    private Label lblStatus = new Label("-");
    private Label lblDelivery = new Label("-");

    // Status Update
    private ComboBox<String> cbStatus = new ComboBox<>();
    private Button btSearch = new Button("Search");
    private Button btUpdate = new Button("Save Check-In & Update Status");

    // Delivery Assignment
    private ComboBox<String> cbStaff = new ComboBox<>();
    private TextField tfRoute = new TextField();
    private Button btAssign = new Button("Assign Delivery");

    // Navigation
    private Button btDashboard = new Button("Dashboard");
    private Button btCheckIn = new Button("Package Check-In");
    private Button btAssignments = new Button("Courier Assignments");
    private Button btRoutes = new Button("Dispatch & Routes");
    private Button btReports = new Button("Reports");

    // Other controls
    private Button btLogout = new Button("Logout");
    private ListView<String> lvHistory = new ListView<>();

    private ScrollPane centerScroll;

    private static final String BLUE = "#244A91";
    private static final String LIGHT_BLUE = "#EAF1FC";
    private static final String BACKGROUND = "#F3F6FA";
    private static final String BORDER = "#DCE2EA";

    public void show(Stage stage, User user) {

        setStyle("-fx-background-color: " + BACKGROUND + ";");

        createHeader(user);
        createSidebar();
        createMainContent();
        createFooter();

        // Connect existing controller
        new StaffController(this, user);

        // Logout
        btLogout.setOnAction(e -> {
            new LoginView().show(stage);
        });

        Scene scene = new Scene(this, 1250, 780);

        stage.setTitle(
            "ParcelPulse - Logistics Hub Staff Dashboard"
        );

        stage.setMinWidth(1050);
        stage.setMinHeight(680);

        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }

    // =====================================
    // HEADER
    // =====================================

    private void createHeader(User user) {

        Label logo = new Label("◆");
        logo.setStyle(
            "-fx-font-size: 25px;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-background-color: " + BLUE + ";" +
            "-fx-padding: 7px 12px;" +
            "-fx-background-radius: 7px;"
        );

        Label brand = new Label("ParcelPulse");
        brand.setStyle(
            "-fx-font-size: 17px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #17243A;"
        );

        Label subtitle = new Label(
            "Courier & Logistics Package Tracking System"
        );

        subtitle.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-text-fill: #687487;"
        );

        VBox brandText = new VBox(2, brand, subtitle);

        HBox logoArea = new HBox(10, logo, brandText);
        logoArea.setAlignment(Pos.CENTER_LEFT);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label staffIcon = new Label("●");
        staffIcon.setStyle(
            "-fx-font-size: 19px;" +
            "-fx-text-fill: " + BLUE + ";"
        );

        Label staffName = new Label(user.getFullName());

        staffName.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #263548;"
        );

        Label staffRole = new Label(
            "Staff Member | " + user.getUsername()
        );

        staffRole.setStyle(
            "-fx-font-size: 11px;" +
            "-fx-text-fill: #758196;"
        );

        VBox staffInfo = new VBox(2, staffName, staffRole);

        HBox accountArea = new HBox(
            8,
            staffIcon,
            staffInfo,
            btLogout
        );

        accountArea.setAlignment(Pos.CENTER_RIGHT);

        styleButton(btLogout, "normal");

        HBox header = new HBox(
            18,
            logoArea,
            spacer,
            accountArea
        );

        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(12, 18, 12, 18));

        header.setStyle(
            "-fx-background-color: white;" +
            "-fx-border-color: transparent transparent " +
            BORDER + " transparent;"
        );

        setTop(header);
    }

    // =====================================
    // LEFT SIDEBAR
    // =====================================

    private void createSidebar() {

        Label menuTitle = new Label("WORKSPACE");

        menuTitle.setStyle(
            "-fx-font-size: 10px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #8994A5;"
        );

        styleNavigationButton(btDashboard, "▦  Dashboard", true);
        styleNavigationButton(btCheckIn, "□  Package Check-In", false);
        styleNavigationButton(btAssignments, "♙  Courier Assignments", false);
        styleNavigationButton(btRoutes, "✈  Dispatch & Routes", false);
        styleNavigationButton(btReports, "▤  Reports", false);

        VBox menu = new VBox(
            7,
            menuTitle,
            btDashboard,
            btCheckIn,
            btAssignments,
            btRoutes,
            btReports
        );

        menu.setPadding(new Insets(20, 10, 10, 10));

        VBox sidebar = new VBox(menu);

        sidebar.setPrefWidth(190);
        sidebar.setMinWidth(175);

        sidebar.setStyle(
            "-fx-background-color: white;" +
            "-fx-border-color: transparent " +
            BORDER + " transparent transparent;"
        );

        setLeft(sidebar);

        // Navigation actions
        btDashboard.setOnAction(e -> {
            centerScroll.setVvalue(0);
        });

        btCheckIn.setOnAction(e -> {
            tfTracking.requestFocus();
        });

        btAssignments.setOnAction(e -> {
            cbStaff.requestFocus();
        });

        btRoutes.setOnAction(e -> {
            tfRoute.requestFocus();
        });

        btReports.setOnAction(e -> {
            lvHistory.requestFocus();
        });
    }

    private void styleNavigationButton(
            Button button,
            String text,
            boolean selected) {

        button.setText(text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);

        String background = selected ? LIGHT_BLUE : "white";
        String foreground = selected ? BLUE : "#526174";

        button.setStyle(
            "-fx-background-color: " + background + ";" +
            "-fx-text-fill: " + foreground + ";" +
            "-fx-font-size: 12px;" +
            "-fx-font-weight: " +
            (selected ? "bold;" : "normal;") +
            "-fx-padding: 12px 10px;" +
            "-fx-background-radius: 5px;" +
            "-fx-cursor: hand;"
        );
    }

    // =====================================
    // MAIN CONTENT
    // =====================================

    private void createMainContent() {

        // Search bar
        Label searchLabel = new Label("Tracking Number");

        searchLabel.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #354258;"
        );

        tfTracking.setPromptText(
            "Search by Tracking Number..."
        );

        tfTracking.setPrefHeight(36);
        tfTracking.setMaxWidth(Double.MAX_VALUE);

        styleInput(tfTracking);

        styleButton(btSearch, "primary");

        btSearch.setPrefHeight(36);

        HBox searchRow = new HBox(
            10,
            tfTracking,
            btSearch
        );

        searchRow.setAlignment(Pos.CENTER_LEFT);

        HBox.setHgrow(tfTracking, Priority.ALWAYS);

        VBox searchPanel = createPanel(
            "Package Search",
            searchLabel,
            searchRow
        );

        // Parcel information
        Label parcelTitle = new Label("Parcel Information");

        parcelTitle.setStyle(
            "-fx-font-size: 16px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #26364D;"
        );

        GridPane details = new GridPane();

        details.setHgap(15);
        details.setVgap(18);
        details.setPadding(new Insets(18));

        addDetail(details, "Tracking Number", lblTracking, 0);
        addDetail(details, "Customer", lblCustomer, 1);
        addDetail(details, "Current Status", lblStatus, 2);
        addDetail(details, "Estimated Delivery", lblDelivery, 3);

        VBox parcelPanel = createPanel(
            "Selected Parcel Details",
            parcelTitle,
            details
        );

        // Tracking history
        Label historyTitle = new Label("Tracking History");

        historyTitle.setStyle(
            "-fx-font-size: 16px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #26364D;"
        );

        lvHistory.setPlaceholder(
            new Label("Search for a parcel to view tracking history.")
        );

        lvHistory.setPrefHeight(260);
        lvHistory.setMinHeight(180);

        VBox historyPanel = createPanel(
            "Chronological Transit History",
            historyTitle,
            lvHistory
        );

        VBox centerContent = new VBox(
            14,
            searchPanel,
            parcelPanel,
            historyPanel
        );

        centerContent.setPadding(new Insets(15));
        centerContent.setFillWidth(true);

        centerScroll = new ScrollPane(centerContent);
        centerScroll.setFitToWidth(true);
        centerScroll.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-background: " + BACKGROUND + ";"
        );

        setCenter(centerScroll);

        // Right operation panel
        VBox operationPanel = createOperationPanel();

        operationPanel.setPrefWidth(330);
        operationPanel.setMinWidth(300);

        setRight(operationPanel);
    }

    // =====================================
    // RIGHT OPERATION PANEL
    // =====================================

    private VBox createOperationPanel() {

        // Status update
        cbStatus.getItems().setAll(
            "REGISTERED",
            "RECEIVED_AT_HUB",
            "SORTED",
            "IN_TRANSIT",
            "OUT_FOR_DELIVERY",
            "DELIVERED"
        );

        cbStatus.setPromptText("Select new status");
        cbStatus.setMaxWidth(Double.MAX_VALUE);

        styleInput(cbStatus);

        styleButton(btUpdate, "primary");
        btUpdate.setMaxWidth(Double.MAX_VALUE);

        Label statusHeading = new Label("Update Package Status");

        statusHeading.setStyle(
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #26364D;"
        );

        VBox statusSection = new VBox(
            10,
            statusHeading,
            new Label("New Package Status"),
            cbStatus,
            btUpdate
        );

        // Delivery assignment
        cbStaff.setPromptText("Select delivery staff");
        cbStaff.setMaxWidth(Double.MAX_VALUE);

        tfRoute.setPromptText("Enter delivery route");
        tfRoute.setMaxWidth(Double.MAX_VALUE);

        styleInput(cbStaff);
        styleInput(tfRoute);

        styleButton(btAssign, "secondary");
        btAssign.setMaxWidth(Double.MAX_VALUE);

        Label assignmentHeading = new Label(
            "Transit Routing & Courier"
        );

        assignmentHeading.setStyle(
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #26364D;"
        );

        VBox assignmentSection = new VBox(
            10,
            assignmentHeading,
            new Label("Assign Delivery Staff"),
            cbStaff,
            new Label("Delivery Route"),
            tfRoute,
            btAssign
        );

        VBox panel = new VBox(
            18,
            statusSection,
            new Separator(),
            assignmentSection
        );

        panel.setPadding(new Insets(18));
        panel.setPrefWidth(330);
        panel.setStyle(
            "-fx-background-color: white;" +
            "-fx-border-color: " + BORDER + ";" +
            "-fx-border-radius: 7px;" +
            "-fx-background-radius: 7px;"
        );

        return panel;
    }

    // =====================================
    // FOOTER
    // =====================================

    private void createFooter() {

        Label database = new Label(
            "Database Connected: Oracle JDBC"
        );

        Label separator1 = new Label(" | ");

        Label activeHub = new Label(
            "Active Hub: Staff Workspace"
        );

        Label separator2 = new Label(" | ");

        Label role = new Label(
            "System Role: Hub Staff"
        );

        Label separator3 = new Label(" | ");

        Label group = new Label("CCS3104 Group 6");

        HBox footer = new HBox(
            5,
            database,
            separator1,
            activeHub,
            separator2,
            role,
            separator3,
            group
        );

        footer.setAlignment(Pos.CENTER_LEFT);
        footer.setPadding(new Insets(9, 14, 9, 14));

        footer.setStyle(
            "-fx-background-color: white;" +
            "-fx-border-color: " + BORDER +
            " transparent transparent transparent;" +
            "-fx-font-size: 11px;" +
            "-fx-text-fill: #596579;"
        );

        setBottom(footer);
    }

    // =====================================
    // COMMON COMPONENTS
    // =====================================

    private VBox createPanel(
            String heading,
            javafx.scene.Node... nodes) {

        Label title = new Label(heading);

        title.setStyle(
            "-fx-font-size: 15px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #26364D;"
        );

        HBox titleBar = new HBox(title);

        titleBar.setPadding(new Insets(13, 15, 13, 15));

        titleBar.setStyle(
            "-fx-background-color: #F7F9FC;" +
            "-fx-border-color: transparent transparent " +
            BORDER + " transparent;"
        );

        VBox panel = new VBox(12);

        panel.getChildren().add(titleBar);
        panel.getChildren().addAll(nodes);

        panel.setPadding(new Insets(0, 13, 13, 13));

        panel.setStyle(
            "-fx-background-color: white;" +
            "-fx-border-color: " + BORDER + ";" +
            "-fx-border-radius: 7px;" +
            "-fx-background-radius: 7px;"
        );

        return panel;
    }

    private void addDetail(
            GridPane grid,
            String name,
            Label value,
            int row) {

        Label label = new Label(name);

        label.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-text-fill: #748094;"
        );

        value.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #26364D;"
        );

        grid.add(label, 0, row);
        grid.add(value, 1, row);
    }

    private void styleInput(Control control) {

        control.setStyle(
            "-fx-background-color: white;" +
            "-fx-border-color: #CBD3DE;" +
            "-fx-border-radius: 4px;" +
            "-fx-background-radius: 4px;" +
            "-fx-padding: 7px;" +
            "-fx-font-size: 12px;"
        );
    }

    private void styleButton(Button button, String type) {

        String background = "#E9EDF3";
        String foreground = "#34445A";

        if (type.equals("primary")) {
            background = "#3478D4";
            foreground = "white";
        }

        if (type.equals("secondary")) {
            background = "#EAF1FC";
            foreground = BLUE;
        }

        button.setStyle(
            "-fx-background-color: " + background + ";" +
            "-fx-text-fill: " + foreground + ";" +
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 9px 13px;" +
            "-fx-background-radius: 4px;" +
            "-fx-cursor: hand;"
        );
    }

    // =====================================
    // CONTROLLER GETTERS
    // Keep these names unchanged
    // =====================================

    public String getTrackingNumber() {
        return tfTracking.getText().trim();
    }

    public String getSelectedStatus() {
        return cbStatus.getValue();
    }

    public Button getSearchButton() {
        return btSearch;
    }

    public Button getUpdateButton() {
        return btUpdate;
    }

    public void setTracking(String value) {
        lblTracking.setText(value);
    }

    public void setCustomer(String value) {
        lblCustomer.setText(value);
    }

    public void setStatus(String value) {
        lblStatus.setText(value);
    }

    public void setDeliveryDate(String value) {
        lblDelivery.setText(value);
    }

    public void clearHistory() {
        lvHistory.getItems().clear();
    }

    public void addHistory(String value) {
        lvHistory.getItems().add(value);
    }

    public void clearParcelDetails() {

        lblTracking.setText("-");
        lblCustomer.setText("-");
        lblStatus.setText("-");
        lblDelivery.setText("-");

        cbStatus.getSelectionModel().clearSelection();

        clearHistory();
    }

    public ComboBox<String> getStaffComboBox() {
        return cbStaff;
    }

    public String getSelectedStaff() {
        return cbStaff.getValue();
    }

    public String getRouteName() {
        return tfRoute.getText().trim();
    }

    public Button getAssignButton() {
        return btAssign;
    }

    public void addStaffOption(String staff) {
        cbStaff.getItems().add(staff);
    }
}
