package com.poo.refaccionaria.controllers;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.util.Callback;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URL;

public class Navigator {
    private final Callback<Class<?>, Object> controllerFactory;

    public Navigator(Callback<Class<?>, Object> controllerFactory) {
        this.controllerFactory = controllerFactory;
    }

    public void goTo(Node source, String fxmlPath) {
        URL url = Navigator.class.getResource(fxmlPath);
        if (url == null) {
            throw new IllegalStateException("No se encontro el archivo: " + fxmlPath);
        }
        try {
            FXMLLoader loader = new FXMLLoader(url);
            loader.setControllerFactory(controllerFactory);
            Parent root = loader.load();
            source.getScene().setRoot(root);
        } catch (IOException e) {
            throw new UncheckedIOException("Error al navegar a " + fxmlPath, e);
        }
    }
}
