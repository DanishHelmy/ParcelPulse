
package com.logistics.view;
import com.logistics.view.AdminDashboard;
import javafx.scene.Scene;
import com.logistics.model.User;

import javafx.stage.Stage;

public class DashboardView {

    public void show(Stage stage, User user) {

        String role = user.getRole().trim().toUpperCase();

        switch (role) {

            case "CUSTOMER":

                CustomerDashboard customerDashboard =
                    new CustomerDashboard();

                customerDashboard.show(stage, user);

                break;

            case "STAFF":

                StaffDashboard staffDashboard =
                    new StaffDashboard();

                staffDashboard.show(stage, user);

                break;

            case "ADMIN":

                AdminDashboard adminDashboard =
                        new AdminDashboard(user);

                Scene adminScene = new Scene(
                        adminDashboard, 1000, 700
                );

                stage.setScene(adminScene);
                stage.setTitle("Admin Dashboard");
                stage.show();

                break;

            default:

                System.out.println("Unknown user role: " + role);

                break;
        }
    }
}
