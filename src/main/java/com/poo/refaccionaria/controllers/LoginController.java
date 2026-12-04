package com.poo.refaccionaria.controllers;

import com.poo.refaccionaria.services.LoginService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;


public class LoginController {

    private final LoginService loginService;
    private final Navigator navigator;
    private final UserSession userSession;
    @FXML private TextField txtEmail;
    @FXML private TextField txtPassword;
    @FXML private Label lblError;

    public LoginController(LoginService loginService, Navigator navigator, UserSession userSession) {
        this.loginService = loginService;
        this.navigator = navigator;
        this.userSession = userSession;
    }

    public void showError(String error) {
        lblError.setText(error);
        lblError.setVisible(true);
        lblError.setManaged(true);
    }

    public void hideError() {
        lblError.setText("");
        lblError.setVisible(false);
        lblError.setManaged(false);
    }

    @FXML
    public void goBack(ActionEvent event) {
        navigator.goTo((Node) event.getSource(), "/com/poo/refaccionaria/view/main-view.fxml");
    }

    @FXML
    public void handleLogin(ActionEvent event) {
        String email = txtEmail.getText().trim();
        String password = txtPassword.getText().trim();

        if(email.isEmpty() || password.isEmpty()) {
            showError("Campos faltantes");
            return;
        }

        if(!loginService.login(email, password)) {
            showError("El usuario y contraseña que ingresó son incorrectos");
            txtPassword.clear();
            return;
        }

        userSession.setCurrentEmail(email);
        hideError();
        navigator.goTo((Node)event.getSource(), "/com/poo/refaccionaria/view/home.fxml");
    }


}
