package com.poo.refaccionaria;

import java.io.IOException;

import com.poo.refaccionaria.config.ConfigProvider;
import com.poo.refaccionaria.controllers.AdminController;
import com.poo.refaccionaria.controllers.HomeController;
import com.poo.refaccionaria.controllers.InventoryController;
import com.poo.refaccionaria.controllers.LocationsController;
import com.poo.refaccionaria.controllers.LoginController;
import com.poo.refaccionaria.controllers.MainViewController;
import com.poo.refaccionaria.controllers.Navigator;
import com.poo.refaccionaria.controllers.ProductsController;
import com.poo.refaccionaria.controllers.ProvidersController;
import com.poo.refaccionaria.controllers.SalesController;
import com.poo.refaccionaria.controllers.SellerController;
import com.poo.refaccionaria.controllers.SellerPosController;
import com.poo.refaccionaria.controllers.SellersController;
import com.poo.refaccionaria.controllers.TicketContext;
import com.poo.refaccionaria.controllers.TicketController;
import com.poo.refaccionaria.controllers.UserSession;
import com.poo.refaccionaria.controllers.ViewRegistry;
import com.poo.refaccionaria.services.AdminService;
import com.poo.refaccionaria.services.InventoryService;
import com.poo.refaccionaria.services.LocationService;
import com.poo.refaccionaria.services.LoginService;
import com.poo.refaccionaria.services.ProductService;
import com.poo.refaccionaria.services.ProviderService;
import com.poo.refaccionaria.services.SalesService;
import com.poo.refaccionaria.services.SellerPosService;
import com.poo.refaccionaria.services.SellersService;
import com.poo.refaccionaria.services.TicketPdfService;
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
        AdminService adminService = new AdminService(sessionFactory);
        ProductService productService = new ProductService(sessionFactory);
        ProviderService providerService = new ProviderService(sessionFactory);
        LocationService locationService = new LocationService(sessionFactory);
        InventoryService inventoryService = new InventoryService(sessionFactory);
        SalesService salesService = new SalesService(sessionFactory);
        SellersService sellersService = new SellersService(sessionFactory);
        SellerPosService sellerPosService = new SellerPosService(sessionFactory);
        TicketPdfService ticketPdfService = new TicketPdfService();
        TicketContext ticketContext = new TicketContext();
        UserSession userSession = new UserSession();

        ViewRegistry registry = new ViewRegistry();
        Navigator navigator = new Navigator(registry.controllerFactory());

        registry.register(LoginController.class, () -> new LoginController(loginService, navigator, userSession));
        registry.register(MainViewController.class, () -> new MainViewController(navigator));
        registry.register(HomeController.class, () -> new HomeController(adminService, navigator, userSession));
        registry.register(AdminController.class, () -> new AdminController(adminService, navigator, userSession, registry.controllerFactory()));
        registry.register(SellerController.class, SellerController::new);
        registry.register(SellerPosController.class, () -> new SellerPosController(
                sellerPosService, salesService, locationService, loginService, navigator, userSession, ticketContext));
        registry.register(TicketController.class, () -> new TicketController(
                salesService, ticketPdfService, ticketContext, navigator));
        registry.register(ProductsController.class, () -> new ProductsController(productService));
        registry.register(ProvidersController.class, () -> new ProvidersController(providerService));
        registry.register(LocationsController.class, () -> new LocationsController(locationService));
        registry.register(InventoryController.class, () -> new InventoryController(inventoryService));
        registry.register(SalesController.class, () -> new SalesController(salesService));
        registry.register(SellersController.class, () -> new SellersController(sellersService));

        var fxmlUrl = App.class.getResource("/com/poo/refaccionaria/view/main-view.fxml");
        if (fxmlUrl == null)
            throw new IllegalStateException("No se encontro el archivo main-view.fxml, deberia crearlo");
        FXMLLoader loader = new FXMLLoader(fxmlUrl);
        loader.setControllerFactory(registry.controllerFactory());
        Parent root = loader.load();
        Scene scene = new Scene(root, WIDTH, HEIGHT);
        navigator.setScene(scene);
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
