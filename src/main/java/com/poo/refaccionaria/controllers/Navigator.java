package com.poo.refaccionaria.controllers;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.util.Callback;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URL;

public class Navigator {
    private final Callback<Class<?>, Object> controllerFactory;
    private Scene scene;

    public Navigator(Callback<Class<?>, Object> controllerFactory) {
        this.controllerFactory = controllerFactory;
    }

    public void setScene(Scene scene) {
        this.scene = scene;
    }

    public Scene getScene() {
        return scene;
    }

    /** Navega usando la {@link Scene} registrada con {@link #setScene(Scene)}. */
    public void goTo(String fxmlPath) {
        Scene target = scene;
        if (target == null) {
            throw new IllegalStateException("Navigator no tiene Scene; llama a setScene(scene)");
        }
        load(fxmlPath, target);
    }

    public void goTo(Node source, String fxmlPath) {
        Scene target = source.getScene();
        if (target == null) {
            throw new IllegalStateException("El nodo no esta asociado a una Scene: " + source);
        }
        load(fxmlPath, target);
    }

    private void load(String fxmlPath, Scene target) {
        URL url = Navigator.class.getResource(fxmlPath);
        if (url == null) {
            throw new IllegalStateException("No se encontro el archivo: " + fxmlPath);
        }
        try {
            FXMLLoader loader = new FXMLLoader(url);
            loader.setControllerFactory(controllerFactory);
            Parent root = loader.load();
            target.setRoot(root);
        } catch (IOException e) {
            throw new UncheckedIOException("Error al navegar a " + fxmlPath, e);
        }
    }
}
