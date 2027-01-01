
package com.logistics.view;

import com.logistics.controller.LoginController;
import com.logistics.model.User;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;

public class LoginView {

    private final LoginController controller =
        new LoginController();

    public void show(Stage stage) {

        // =========================
        // LEFT BRANDING PANEL
        // =========================

        StackPane leftPanel = new StackPane();
        leftPanel.setStyle(
            "-fx-background-color: #173B72;"
        );

        VBox branding = new VBox(22);
        branding.setAlignment(Pos.CENTER_LEFT);
        branding.setPadding(new Insets(55));

        Label logo = new Label("◆");
        logo.setAlignment(Pos.CENTER);
        logo.setPrefSize(65, 65);
        logo.setStyle(
            "-fx-background-color: white;" +
            "-fx-text-fill: #244D91;" +
            "-fx-font-size: 30px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 14px;"
        );

        Label brandName = new Label("ParcelPulse");
        brandName.setStyle(
            "-fx-font-size: 35px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: white;"
        );

        Label brandSubtitle = new Label(
            "Courier & Logistics\nPackage Tracking System"
        );

        brandSubtitle.setStyle(
            "-fx-font-size: 17px;" +
            "-fx-text-fill: #D6E3F5;" +
            "-fx-line-spacing: 7px;"
        );

        Separator separator = new Separator();
        separator.setStyle(
            "-fx-background-color: #6684B0;"
        );

        Label welcomeText = new Label(
            "Delivering trust.\nTracking every journey."
        );

        welcomeText.setStyle(
            "-fx-font-size: 24px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: white;" +
            "-fx-line-spacing: 10px;"
        );

        Label description = new Label(
            "A centralized platform for managing and\n" +
            "monitoring parcel delivery operations."
        );

        description.setWrapText(true);
        description.setStyle(
            "-fx-font-size: 14px;" +
            "-fx-text-fill: #C5D5EA;" +
            "-fx-line-spacing: 5px;"
        );

        branding.getChildren().addAll(
            logo,
            brandName,
            brandSubtitle,
            separator,
            welcomeText,
            description
        );

        Circle decoration1 = new Circle(
            150, Color.rgb(255, 255, 255, 0.045)
        );

        Circle decoration2 = new Circle(
            95, Color.rgb(255, 255, 255, 0.035)
        );

        StackPane.setAlignment(
            decoration1, Pos.BOTTOM_RIGHT
        );

        StackPane.setAlignment(
            decoration2, Pos.TOP_RIGHT
        );

        StackPane.setMargin(
            decoration1, new Insets(0, -50, -50, 0)
        );

        StackPane.setMargin(
            decoration2, new Insets(-30, -30, 0, 0)
        );

        leftPanel.getChildren().addAll(
            decoration1,
            decoration2,
            branding
        );

        StackPane.setAlignment(
            branding, Pos.CENTER_LEFT
        );

        // =========================
        // RIGHT LOGIN PANEL
        // =========================

        VBox loginContent = new VBox(17);
        loginContent.setMaxWidth(390);
        loginContent.setAlignment(Pos.CENTER_LEFT);

        Label welcomeTitle = new Label("Welcome Back");
        welcomeTitle.setStyle(
            "-fx-font-size: 30px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #24364D;"
        );

        Label instruction = new Label(
            "Sign in to access your ParcelPulse account."
        );

        instruction.setStyle(
            "-fx-font-size: 14px;" +
            "-fx-text-fill: #8290A1;"
        );

        // Username
        Label usernameLabel = new Label("Username");

        usernameLabel.setStyle(labelStyle());

        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter your username");
        usernameField.setPrefHeight(48);
        usernameField.setStyle(inputStyle());

        // Password
        Label passwordLabel = new Label("Password");

        passwordLabel.setStyle(labelStyle());

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.setPrefHeight(48);
        passwordField.setStyle(inputStyle());

        // Status message
        Label message = new Label();
        message.setWrapText(true);
        message.setMinHeight(22);
        message.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-text-fill: #C0392B;"
        );

        // Login button
        Button loginButton = new Button("Sign In");

        loginButton.setMaxWidth(Double.MAX_VALUE);
        loginButton.setPrefHeight(50);

        loginButton.setStyle(
            "-fx-background-color: #347BD1;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 16px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 7px;" +
            "-fx-cursor: hand;"
        );

        // Clear button
        Button clearButton = new Button("Clear Fields");

        clearButton.setMaxWidth(Double.MAX_VALUE);
        clearButton.setPrefHeight(43);

        clearButton.setStyle(
            "-fx-background-color: #EDF2F8;" +
            "-fx-text-fill: #34547C;" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 7px;" +
            "-fx-cursor: hand;"
        );

        // Login process
        Runnable performLogin = () -> {

            String username = usernameField.getText().trim();
            String password = passwordField.getText();

            if (username.isBlank() || password.isBlank()) {

                message.setStyle(
                    "-fx-text-fill: #C0392B;" +
                    "-fx-font-size: 12px;"
                );

                message.setText(
                    "Please enter your username and password."
                );

                return;
            }

            loginButton.setDisable(true);

            message.setStyle(
                "-fx-text-fill: #347BD1;" +
                "-fx-font-size: 12px;"
            );

            message.setText("Authenticating account...");

            try {

                User user = controller.login(
                    username,
                    password
                );

                if (user == null) {

                    message.setStyle(
                        "-fx-text-fill: #C0392B;" +
                        "-fx-font-size: 12px;"
                    );

                    message.setText(
                        "Invalid credentials or inactive account."
                    );

                } else {

                    new DashboardView().show(stage, user);

                }

            } catch (RuntimeException ex) {

                message.setStyle(
                    "-fx-text-fill: #C0392B;" +
                    "-fx-font-size: 12px;"
                );

                message.setText(
                    "Database connection error. Check Console."
                );

            } finally {

                loginButton.setDisable(false);

            }
        };

        loginButton.setOnAction(e -> performLogin.run());

        passwordField.setOnAction(
            e -> performLogin.run()
        );

        usernameField.setOnAction(
            e -> passwordField.requestFocus()
        );

        clearButton.setOnAction(e -> {

            usernameField.clear();
            passwordField.clear();
            message.setText("");

            usernameField.requestFocus();

        });

        loginContent.getChildren().addAll(
            welcomeTitle,
            instruction,
            new Region(),
            usernameLabel,
            usernameField,
            passwordLabel,
            passwordField,
            message,
            loginButton,
            clearButton
        );

        VBox.setMargin(
            loginContent.getChildren().get(2),
            new Insets(8)
        );

        // Footer
        Label footer = new Label(
            "© 2027 ParcelPulse | Secure Account Access"
        );

        footer.setStyle(
            "-fx-font-size: 11px;" +
            "-fx-text-fill: #9AA5B3;"
        );

        VBox rightContent = new VBox(30);
        rightContent.setAlignment(Pos.CENTER);
        rightContent.setPadding(
            new Insets(45, 55, 25, 55)
        );

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        rightContent.getChildren().addAll(
            loginContent,
            spacer,
            footer
        );

        rightContent.setStyle(
            "-fx-background-color: #F7F9FC;"
        );

        // =========================
        // MAIN LAYOUT
        // =========================

        HBox mainLayout = new HBox(
            leftPanel,
            rightContent
        );

        HBox.setHgrow(leftPanel, Priority.ALWAYS);
        HBox.setHgrow(rightContent, Priority.ALWAYS);

        leftPanel.setPrefWidth(480);
        rightContent.setPrefWidth(620);

        leftPanel.setMinWidth(350);
        rightContent.setMinWidth(450);

        Scene scene = new Scene(
            mainLayout,
            1100,
            700
        );

        stage.setTitle(
            "ParcelPulse - Secure Login"
        );

        stage.setMinWidth(900);
        stage.setMinHeight(600);

        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();

    }

    // =========================
    // STYLE METHODS
    // =========================

    private String labelStyle() {

        return
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #34465D;";

    }

    private String inputStyle() {

        return
            "-fx-background-color: white;" +
            "-fx-border-color: #D5DDE7;" +
            "-fx-border-radius: 7px;" +
            "-fx-background-radius: 7px;" +
            "-fx-padding: 10px;" +
            "-fx-font-size: 14px;";

    }
}

