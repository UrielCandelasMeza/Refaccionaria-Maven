package com.poo.refaccionaria;

import java.io.IOException;

import com.poo.refaccionaria.config.ConfigProvider;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.stage.Stage;
import javafx.scene.Scene;

/**
 * Programa de una refaccionaria, redireccion hacia una main views
 */
public class App extends Application {

    public static int WIDTH = 800;
    public static int HEIGHT = 600;

    @Override
    public void start(Stage stage) throws IOException {
        var fxmlUrl = App.class.getResource("/com/poo/refaccionaria/view/main-view.fxml");
        ConfigProvider.getConfigProvider().getSessionFactory();
        if (fxmlUrl == null)
            throw new IllegalStateException("No se encontro el archivo main-view.fxml, deberia crearlo");
        Parent root = FXMLLoader.load(fxmlUrl);
        Scene scene = new Scene(root, WIDTH, HEIGHT);
        stage.setTitle("Refaccionaria");
        stage.setScene(scene);
        stage.show();
    }

     @Override
     public void stop() {
        ConfigProvider.getConfigProvider().closeSessionFactory();
     }

    public static void main(String[] args) {

        launch(args);
    }
}
