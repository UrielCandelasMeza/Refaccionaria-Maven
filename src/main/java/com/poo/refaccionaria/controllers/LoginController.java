package com.poo.refaccionaria.controllers;

import com.poo.refaccionaria.services.LoginService;
import javafx.fxml.FXML;
import javafx.scene.control.Label;


public class LoginController {

    private final LoginService loginService;
    private final Navigator navigator;


    public LoginController(LoginService loginService, Navigator navigator) {
        this.loginService = loginService;
        this.navigator = navigator;
    }

}
