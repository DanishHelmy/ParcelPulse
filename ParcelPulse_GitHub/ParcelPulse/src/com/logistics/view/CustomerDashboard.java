
package com.logistics.view;

import com.logistics.controller.CustomerController;
import com.logistics.controller.ShippingRateController;
import com.logistics.model.User;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class CustomerDashboard extends BorderPane {

    // Tracking controls
    private TextField tfTracking = new TextField();
    private Button btTrack = new Button("Track Package");

    private Label lblTracking = new Label("-");
    private Label lblStatus = new Label("-");
    private Label lblDelivery = new Label("-");

    private ListView<String> lvHistory = new ListView<>();

    // Shipping calculator controls
    private TextField tfWeight = new TextField();
    private TextField tfLength = new TextField();
    private TextField tfWidth = new TextField();
    private TextField tfHeight = new TextField();

    private Button btCalculate = new Button("Calculate Shipping Fee");
    private Label lblRate = new Label("RM -");

    private Button btLogout = new Button("Logout");

    private Label lblSystemStatus =
        new Label("Database Connected: Oracle JDBC");

    public void show(Stage stage, User user) {

        setStyle("-fx-background-color: #f3f7fa;");

        // =========================
        // HEADER
        // =========================

        Label logo = new Label("◆");
        logo.setStyle(
            "-fx-background-color: #244d91;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 25px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 15px 22px;" +
            "-fx-background-radius: 10px;"
        );

        Label brand = new Label("ParcelPulse");
        brand.setStyle(
            "-fx-font-size: 25px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #25364d;"
        );

        Label subtitle = new Label(
            "Courier & Logistics Package Tracking System"
        );
        subtitle.setStyle(
            "-fx-font-size: 14px;" +
            "-fx-text-fill: #778394;"
        );

        VBox brandInfo = new VBox(3, brand, subtitle);

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        Label customerName =
            new Label(user.getFullName());

        customerName.setStyle(
            "-fx-font-size: 16px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #25364d;"
        );

        Label customerRole =
            new Label("Customer | " + user.getUsername());

        customerRole.setStyle(
            "-fx-text-fill: #778394;" +
            "-fx-font-size: 12px;"
        );

        VBox userInfo = new VBox(3, customerName, customerRole);
        userInfo.setAlignment(Pos.CENTER_RIGHT);

        btLogout.setStyle(
            "-fx-background-color: #e9edf3;" +
            "-fx-text-fill: #26364a;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 12px 22px;" +
            "-fx-background-radius: 7px;"
        );

        HBox header = new HBox(
            15, logo, brandInfo,
            headerSpacer, userInfo, btLogout
        );

        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(18, 25, 18, 25));
        header.setStyle(
            "-fx-background-color: white;" +
            "-fx-border-color: #dce2e8;" +
            "-fx-border-width: 0 0 1 0;"
        );

        setTop(header);

        // =========================
        // LEFT NAVIGATION
        // =========================

        Label workspace = new Label("CUSTOMER WORKSPACE");
        workspace.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #8994a3;"
        );

        Button dashboardButton =
            createNavButton("▦   Dashboard", true);

        Button trackingButton =
            createNavButton("□   Track My Package", false);

        Button rateButton =
            createNavButton("◇   Shipping Calculator", false);

        VBox navigation = new VBox(
            18,
            workspace,
            dashboardButton,
            trackingButton,
            rateButton
        );

        navigation.setPadding(new Insets(30, 15, 20, 15));
        navigation.setPrefWidth(235);
        navigation.setStyle(
            "-fx-background-color: white;" +
            "-fx-border-color: #dce2e8;" +
            "-fx-border-width: 0 1 0 0;"
        );

        setLeft(navigation);

        // =========================
        // TRACKING CARD
        // =========================

        tfTracking.setPromptText(
            "Enter your tracking number..."
        );

        tfTracking.setPrefHeight(45);
        tfTracking.setStyle(inputStyle());

        btTrack.setPrefHeight(45);
        btTrack.setStyle(primaryButtonStyle());

        HBox searchRow = new HBox(12, tfTracking, btTrack);
        searchRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(tfTracking, Priority.ALWAYS);

        VBox searchCard = createCard(
            "Package Tracking",
            new Label("Tracking Number"),
            searchRow
        );

        // =========================
        // PARCEL INFORMATION
        // =========================

        GridPane details = new GridPane();
        details.setHgap(25);
        details.setVgap(24);
        details.setPadding(new Insets(15, 20, 20, 20));

        addDetail(details, "Tracking Number", lblTracking, 0);
        addDetail(details, "Current Status", lblStatus, 1);
        addDetail(details, "Estimated Delivery", lblDelivery, 2);

        VBox detailsCard = createCard(
            "Package Information",
            details
        );

        // =========================
        // TRACKING HISTORY
        // =========================

        lvHistory.setPrefHeight(220);
        lvHistory.setPlaceholder(
            new Label("Search a tracking number to view transit history.")
        );

        lvHistory.setStyle(
            "-fx-background-color: white;" +
            "-fx-border-color: #e0e5eb;" +
            "-fx-border-radius: 5px;"
        );

        VBox historyCard = createCard(
            "Chronological Transit History",
            lvHistory
        );

        // =========================
        // MAIN CONTENT
        // =========================

        VBox mainContent = new VBox(
            20,
            searchCard,
            detailsCard,
            historyCard
        );

        mainContent.setPadding(new Insets(25));
        mainContent.setFillWidth(true);

        ScrollPane mainScroll = new ScrollPane(mainContent);
        mainScroll.setFitToWidth(true);
        mainScroll.setStyle(
            "-fx-background: #f3f7fa;" +
            "-fx-background-color: #f3f7fa;"
        );

        setCenter(mainScroll);

        // =========================
        // SHIPPING CALCULATOR
        // =========================

        Label calculatorTitle =
            new Label("Shipping Rate Calculator");

        calculatorTitle.setStyle(
            "-fx-font-size: 21px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #26364a;"
        );

        Label calculatorDescription =
            new Label(
                "Estimate your shipping fee based on parcel dimensions and weight."
            );

        calculatorDescription.setWrapText(true);
        calculatorDescription.setStyle(
            "-fx-text-fill: #778394;" +
            "-fx-font-size: 13px;"
        );

        VBox calculatorForm = new VBox(12);

        addInput(calculatorForm, "Weight (KG)", tfWeight);
        addInput(calculatorForm, "Length (CM)", tfLength);
        addInput(calculatorForm, "Width (CM)", tfWidth);
        addInput(calculatorForm, "Height (CM)", tfHeight);

        btCalculate.setMaxWidth(Double.MAX_VALUE);
        btCalculate.setPrefHeight(45);
        btCalculate.setStyle(primaryButtonStyle());

        Label resultHeading = new Label("Estimated Shipping Fee");
        resultHeading.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-text-fill: #778394;"
        );

        lblRate.setStyle(
            "-fx-font-size: 28px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #244d91;"
        );

        VBox resultBox = new VBox(
            10, resultHeading, lblRate
        );

        resultBox.setPadding(new Insets(18));
        resultBox.setStyle(
            "-fx-background-color: #edf3fc;" +
            "-fx-background-radius: 8px;"
        );

        VBox calculatorContent = new VBox(
            18,
            calculatorTitle,
            calculatorDescription,
            new Separator(),
            calculatorForm,
            btCalculate,
            new Separator(),
            resultBox
        );

        calculatorContent.setPadding(new Insets(22));

        VBox calculatorCard = new VBox(calculatorContent);
        calculatorCard.setStyle(cardStyle());

        calculatorCard.setPrefWidth(310);
        calculatorCard.setMinWidth(280);
        calculatorCard.setMaxWidth(350);

        BorderPane rightPanel = new BorderPane();
        rightPanel.setCenter(calculatorCard);
        rightPanel.setPadding(new Insets(25, 20, 25, 0));
        rightPanel.setStyle("-fx-background-color: #f3f7fa;");

        setRight(rightPanel);

        // =========================
        // FOOTER
        // =========================

        lblSystemStatus.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-text-fill: #667386;"
        );

        HBox footer = new HBox(lblSystemStatus);
        footer.setAlignment(Pos.CENTER_LEFT);
        footer.setPadding(new Insets(13, 22, 13, 22));
        footer.setStyle(
            "-fx-background-color: white;" +
            "-fx-border-color: #dce2e8;" +
            "-fx-border-width: 1 0 0 0;"
        );

        setBottom(footer);

        // =========================
        // CONTROLLER CONNECTION
        // =========================

        new CustomerController(this);
        new ShippingRateController(this);

        // =========================
        // NAVIGATION
        // =========================

        dashboardButton.setOnAction(e -> {
            mainScroll.setVvalue(0);
        });

        trackingButton.setOnAction(e -> {
            mainScroll.setVvalue(0);
            tfTracking.requestFocus();
        });

        rateButton.setOnAction(e -> {
            tfWeight.requestFocus();
        });

        btLogout.setOnAction(e -> {
            new LoginView().show(stage);
        });

        // =========================
        // WINDOW
        // =========================

        Scene scene = new Scene(this, 1250, 800);

        stage.setTitle("ParcelPulse - Customer Dashboard");
        stage.setScene(scene);
        stage.setMinWidth(1000);
        stage.setMinHeight(700);
        stage.centerOnScreen();
        stage.show();
    }

    // =========================
    // UI HELPER METHODS
    // =========================

    private Button createNavButton(
            String text, boolean active) {

        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setPadding(new Insets(15));

        if (active) {
            button.setStyle(
                "-fx-background-color: #eaf1fc;" +
                "-fx-text-fill: #244d91;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 8px;"
            );
        } else {
            button.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-text-fill: #586678;" +
                "-fx-background-radius: 8px;"
            );
        }

        return button;
    }

    private VBox createCard(
            String title, javafx.scene.Node... contents) {

        Label heading = new Label(title);
        heading.setStyle(
            "-fx-font-size: 19px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #26364a;"
        );

        VBox card = new VBox(18);
        card.getChildren().add(heading);
        card.getChildren().addAll(contents);
        card.setPadding(new Insets(22));

        card.setStyle(cardStyle());

        return card;
    }

    private void addDetail(
            GridPane grid,
            String name,
            Label value,
            int row) {

        Label heading = new Label(name);
        heading.setStyle(
            "-fx-text-fill: #788597;" +
            "-fx-font-size: 14px;"
        );

        value.setStyle(
            "-fx-text-fill: #26364a;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;"
        );

        grid.add(heading, 0, row);
        grid.add(value, 1, row);
    }

    private void addInput(
            VBox parent,
            String labelText,
            TextField field) {

        Label label = new Label(labelText);
        label.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #4d5b6d;"
        );

        field.setPromptText("Enter " + labelText);
        field.setPrefHeight(42);
        field.setStyle(inputStyle());

        VBox group = new VBox(7, label, field);
        parent.getChildren().add(group);
    }

    private String cardStyle() {
        return
            "-fx-background-color: white;" +
            "-fx-background-radius: 10px;" +
            "-fx-border-color: #dce2e8;" +
            "-fx-border-radius: 10px;";
    }

    private String inputStyle() {
        return
            "-fx-background-color: white;" +
            "-fx-border-color: #d2d8df;" +
            "-fx-border-radius: 6px;" +
            "-fx-background-radius: 6px;" +
            "-fx-padding: 10px;";
    }

    private String primaryButtonStyle() {
        return
            "-fx-background-color: #347bd1;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 6px;" +
            "-fx-padding: 10px 18px;";
    }

    // =========================
    // CONTROLLER GETTERS
    // =========================
    public void setTrackingNumber(String value) {
        lblTracking.setText(value);
    }
    
    public String getTrackingNumber() {
        return tfTracking.getText().trim();
    }

    public Button getTrackButton() {
        return btTrack;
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

    public String getWeight() {
        return tfWeight.getText().trim();
    }

    public String getLength() {
        return tfLength.getText().trim();
    }

    public String getParcelWidth() {
        return tfWidth.getText().trim();
    }

    public String getParcelHeight() {
        return tfHeight.getText().trim();
    }
    public Button getCalculateButton() {
        return btCalculate;
    }

    public void setRate(String value) {
        lblRate.setText(value);
    }
}
