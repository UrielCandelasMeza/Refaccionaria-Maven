package com.poo.refaccionaria.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Label;


public class UserController {
    @FXML
    private Label welcome;

    public void initialize(){
        welcome.setText("Bienvenido");
    }
}
