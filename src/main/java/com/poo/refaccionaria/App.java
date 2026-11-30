package com.poo.refaccionaria;

import java.io.IOException;

import com.poo.refaccionaria.config.ConfigProvider;
import com.poo.refaccionaria.controllers.LoginController;
import com.poo.refaccionaria.controllers.MainViewController;
import com.poo.refaccionaria.controllers.Navigator;
import com.poo.refaccionaria.controllers.ViewRegistry;
import com.poo.refaccionaria.services.LoginService;
import com.poo.refaccionaria.services.UserService;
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

        var sessionFactory = ConfigProvider.getConfigProvider().getSessionFactory();

        UserService userService = new UserService(sessionFactory);
        LoginService loginService = new LoginService(sessionFactory);

        ViewRegistry registry = new ViewRegistry();
        Navigator navigator = new Navigator(registry.controllerFactory());

        registry.register(LoginController.class, () -> new LoginController(loginService, navigator));
        registry.register(MainViewController.class, () -> new MainViewController(navigator));


        var fxmlUrl = App.class.getResource("/com/poo/refaccionaria/view/main-view.fxml");
        if (fxmlUrl == null)
            throw new IllegalStateException("No se encontro el archivo main-view.fxml, deberia crearlo");
        FXMLLoader loader = new FXMLLoader(fxmlUrl);
        loader.setControllerFactory(registry.controllerFactory());
        Parent root = loader.load();
        Scene scene = new Scene(root, WIDTH, HEIGHT);
        stage.setTitle("Refaccionaria");
        stage.setScene(scene);
        stage.setMaximized(true);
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
