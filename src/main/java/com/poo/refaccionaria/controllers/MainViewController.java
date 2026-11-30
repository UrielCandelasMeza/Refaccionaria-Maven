package com.poo.refaccionaria.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.Node;


public class MainViewController {

    private final Navigator navigator;

    @FXML
    private Button begin;

    public MainViewController(Navigator navigator) {
        this.navigator = navigator;
    }

    @FXML
    public void next(ActionEvent event) {
        navigator.goTo((Node) event.getSource(), "/com/poo/refaccionaria/view/login.fxml");
    }
}
