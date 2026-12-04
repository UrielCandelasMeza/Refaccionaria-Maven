package com.poo.refaccionaria.controllers;

import com.poo.refaccionaria.services.AdminService;
import javafx.application.Platform;
import javafx.fxml.Initializable;

import java.net.URL;
import java.util.ResourceBundle;

public class HomeController implements Initializable {

    private static final String VIEW_ADMIN = "/com/poo/refaccionaria/view/admin.fxml";
    private static final String VIEW_SELLER = "/com/poo/refaccionaria/view/seller.fxml";
    private static final String VIEW_LOGIN = "/com/poo/refaccionaria/view/login.fxml";

    private final AdminService adminService;
    private final Navigator navigator;
    private final UserSession userSession;

    public HomeController(AdminService adminService, Navigator navigator, UserSession userSession) {
        this.adminService = adminService;
        this.navigator = navigator;
        this.userSession = userSession;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        routeByRole();
    }

    private void routeByRole() {
        // Esperar a que la vista este en la Scene
        Platform.runLater(this::route);
    }

    private void route() {
        String email = userSession.getCurrentEmail();

        if (email == null || email.isBlank()) {
            safeGoTo(VIEW_LOGIN);
            return;
        }

        boolean admin;
        try {
            admin = adminService.isAdmin(email);
        } catch (RuntimeException e) {
            System.err.println("[HomeController] isAdmin fallo para " + email + ": " + e);
            e.printStackTrace();
            admin = false;
        }

        // debug
        System.out.println("[HomeController] email=" + email + " admin=" + admin);
        safeGoTo(admin ? VIEW_ADMIN : VIEW_SELLER);
    }

    private void safeGoTo(String fxml) {
        try {
            navigator.goTo(fxml);
        } catch (RuntimeException e) {
            System.err.println("[HomeController] no se pudo navegar a " + fxml + ": " + e);
            e.printStackTrace();
        }
    }
}
