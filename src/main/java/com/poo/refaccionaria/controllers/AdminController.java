package com.poo.refaccionaria.controllers;

import com.poo.refaccionaria.services.AdminService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.util.Callback;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;

public class AdminController {

    private static final String VIEW_LOGIN = "/com/poo/refaccionaria/view/login.fxml";
    private static final String VIEW_PRODUCTS = "/com/poo/refaccionaria/view/products-view.fxml";
    private static final String VIEW_PROVIDERS = "/com/poo/refaccionaria/view/providers-view.fxml";
    private static final String VIEW_LOCATIONS = "/com/poo/refaccionaria/view/locations-view.fxml";
    private static final String VIEW_INVENTORY = "/com/poo/refaccionaria/view/inventory-view.fxml";
    private static final String VIEW_SALES = "/com/poo/refaccionaria/view/sales-view.fxml";
    private static final String VIEW_SELLERS = "/com/poo/refaccionaria/view/seller-view.fxml";

    private final AdminService adminService;
    private final Navigator navigator;
    private final UserSession userSession;
    private final Callback<Class<?>, Object> controllerFactory;

    @FXML private Button btnProductos;
    @FXML private Button btnProveedores;
    @FXML private Button btnLocaciones;
    @FXML private Button btnInventario;
    @FXML private Button btnVentas;
    @FXML private Button btnVendedores;
    @FXML private StackPane contentArea;

    public AdminController(AdminService adminService,
                           Navigator navigator,
                           UserSession userSession,
                           Callback<Class<?>, Object> controllerFactory) {
        this.adminService = adminService;
        this.navigator = navigator;
        this.userSession = userSession;
        this.controllerFactory = controllerFactory;
    }

    private List<Button> navButtons() {
        return List.of(btnProductos, btnProveedores, btnLocaciones, btnInventario, btnVentas, btnVendedores);
    }

    private void setActive(Button active) {
        for (Button btn : navButtons()) {
            if (btn != null) {
                btn.getStyleClass().remove("active");
            }
        }
        if (active != null && !active.getStyleClass().contains("active")) {
            active.getStyleClass().add("active");
        }
    }

    private void loadSubView(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            if (controllerFactory != null) {
                loader.setControllerFactory(controllerFactory);
            }
            Parent view = loader.load();
            contentArea.getChildren().setAll(view);
        } catch (IOException e) {
            throw new UncheckedIOException("Error cargando vista: " + fxmlPath, e);
        }
    }

    @FXML
    public void handleLogout(ActionEvent event) {
        userSession.clear();
        navigator.goTo((Node) event.getSource(), VIEW_LOGIN);
    }

    @FXML
    private void onGestionarProductos() {
        setActive(btnProductos);
        loadSubView(VIEW_PRODUCTS);
    }

    @FXML
    private void onGestionarProveedores() {
        setActive(btnProveedores);
        loadSubView(VIEW_PROVIDERS);
    }

    @FXML
    private void onGestionarLocaciones() {
        setActive(btnLocaciones);
        loadSubView(VIEW_LOCATIONS);
    }

    @FXML
    private void onGestionarInventario() {
        setActive(btnInventario);
        loadSubView(VIEW_INVENTORY);
    }

    @FXML
    private void onConsultarVentas() {
        setActive(btnVentas);
        loadSubView(VIEW_SALES);
    }

    @FXML
    private void onGestionarVendedores() {
        setActive(btnVendedores);
        loadSubView(VIEW_SELLERS);
    }
}