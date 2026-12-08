package com.poo.refaccionaria.controllers;

import com.poo.refaccionaria.models.LocationModel;
import com.poo.refaccionaria.models.ProductModel;
import com.poo.refaccionaria.models.UserModel;
import com.poo.refaccionaria.services.LocationService;
import com.poo.refaccionaria.services.LoginService;
import com.poo.refaccionaria.services.SalesService;
import com.poo.refaccionaria.services.SellerPosService;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.util.StringConverter;
import org.kordamp.ikonli.javafx.FontIcon;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SellerPosController {

    private static final String VIEW_LOGIN = "/com/poo/refaccionaria/view/login.fxml";
    private static final String VIEW_TICKET = "/com/poo/refaccionaria/view/ticket-view.fxml";

    private final SellerPosService sellerPosService;
    private final SalesService salesService;
    private final LocationService locationService;
    private final LoginService loginService;
    private final Navigator navigator;
    private final UserSession userSession;
    private final TicketContext ticketContext;

    private final ObservableList<ProductModel> results = FXCollections.observableArrayList();
    private final ObservableList<CartRow> cart = FXCollections.observableArrayList();

    @FXML private TextField txtSearch;
    @FXML private Button btnSearch;

    @FXML private TableView<ProductModel> tableResults;
    @FXML private TableColumn<ProductModel, String> colResultCode;
    @FXML private TableColumn<ProductModel, String> colResultName;
    @FXML private TableColumn<ProductModel, BigDecimal> colResultPrice;
    @FXML private TableColumn<ProductModel, Void> colResultAdd;

    @FXML private TableView<CartRow> tableCart;
    @FXML private TableColumn<CartRow, String> colName;
    @FXML private TableColumn<CartRow, Integer> colQuantity;
    @FXML private TableColumn<CartRow, BigDecimal> colPrice;
    @FXML private Label lblSubtotal;
    @FXML private Label lblFeedback;

    public SellerPosController(SellerPosService sellerPosService,
                               SalesService salesService,
                               LocationService locationService,
                               LoginService loginService,
                               Navigator navigator,
                               UserSession userSession,
                               TicketContext ticketContext) {
        this.sellerPosService = sellerPosService;
        this.salesService = salesService;
        this.locationService = locationService;
        this.loginService = loginService;
        this.navigator = navigator;
        this.userSession = userSession;
        this.ticketContext = ticketContext;
    }

    @FXML
    public void initialize() {
        colResultCode.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getProductId()));
        colResultName.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));
        colResultPrice.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getPrice()));
        setupAddButtonColumn();
        tableResults.setItems(results);

        colName.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));
        colQuantity.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getQuantity()).asObject());
        colPrice.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getUnitPrice()));
        tableCart.setItems(cart);

        refreshResults("");
        updateSubtotal();
    }

    private void setupAddButtonColumn() {
        colResultAdd.setCellFactory(col -> new TableCell<>() {
            private final Button btn = new Button();
            private final HBox box = new HBox(btn);

            {
                FontIcon icon = new FontIcon("mdi2p-plus");
                icon.setIconSize(14);
                icon.getStyleClass().add("icon-white");
                btn.setGraphic(icon);
                btn.getStyleClass().add("btn-primary");
                btn.setOnAction(e -> {
                    ProductModel product = getTableView().getItems().get(getIndex());
                    addToCart(product);
                });
                box.setStyle("-fx-alignment: CENTER;");
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
            }
        });
    }

    @FXML
    private void handleSearch() {
        String q = txtSearch.getText() == null ? "" : txtSearch.getText().trim();
        refreshResults(q);
    }

    private void refreshResults(String query) {
        clearFeedback();
        try {
            results.setAll(sellerPosService.searchProducts(query));
        } catch (Exception e) {
            results.clear();
            showFeedback("Error al buscar productos: " + e.getMessage());
        }
    }

    private void addToCart(ProductModel product) {
        if (product == null) return;
        clearFeedback();
        for (CartRow row : cart) {
            if (row.sameProduct(product)) {
                row.increment();
                tableCart.refresh();
                updateSubtotal();
                return;
            }
        }
        cart.add(new CartRow(product));
        updateSubtotal();
    }

    private void updateSubtotal() {
        BigDecimal subtotal = cart.stream()
                .map(CartRow::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        lblSubtotal.setText("$" + subtotal);
    }

    @FXML
    private void handleCloseSale() {
        clearFeedback();
        if (cart.isEmpty()) {
            showFeedback("El carrito está vacío.");
            return;
        }

        Optional<CloseSaleData> data = showCloseSaleDialog();
        if (data.isEmpty()) return;

        try {
            UserModel seller = null;
            String email = userSession.getCurrentEmail();
            if (email != null && !email.isBlank()) {
                seller = loginService.getUser(email).orElse(null);
            }

            List<SalesService.SaleLineRequest> lines = new ArrayList<>();
            for (CartRow row : cart) {
                lines.add(new SalesService.SaleLineRequest(row.product, row.quantity));
            }

            var sale = salesService.createSale(data.get().location, seller, data.get().paymentMethod, lines);
            cart.clear();
            updateSubtotal();
            ticketContext.setCurrentSaleId(sale.getId());
            navigator.goTo(lblSubtotal, VIEW_TICKET);
        } catch (Exception e) {
            showFeedback("Error al cerrar venta: " + e.getMessage());
        }
    }

    private Optional<CloseSaleData> showCloseSaleDialog() {
        Dialog<CloseSaleData> dialog = new Dialog<>();
        dialog.setTitle("Cerrar venta");
        dialog.setHeaderText("Selecciona ubicación y método de pago");

        ButtonType confirmButton = new ButtonType("Confirmar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(confirmButton, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        ComboBox<LocationModel> locationCombo = new ComboBox<>();
        locationCombo.setPromptText("Selecciona ubicación");
        locationCombo.setConverter(new StringConverter<>() {
            @Override public String toString(LocationModel l) { return l == null ? "" : l.getName(); }
            @Override public LocationModel fromString(String s) { return null; }
        });

        ComboBox<String> paymentCombo = new ComboBox<>();
        paymentCombo.getItems().setAll("Efectivo", "Tarjeta", "Transferencia");
        paymentCombo.setPromptText("Método de pago");

        try {
            locationCombo.setItems(FXCollections.observableArrayList(locationService.findAll()));
        } catch (Exception e) {
            showFeedback("Error al cargar ubicaciones: " + e.getMessage());
        }

        grid.add(new Label("Ubicación:"), 0, 0);
        grid.add(locationCombo, 1, 0);
        grid.add(new Label("Pago:"), 0, 1);
        grid.add(paymentCombo, 1, 1);

        dialog.getDialogPane().setContent(grid);
        dialog.setResultConverter(btn -> {
            if (btn == confirmButton) {
                return new CloseSaleData(locationCombo.getValue(), paymentCombo.getValue());
            }
            return null;
        });

        Optional<CloseSaleData> result = dialog.showAndWait();
        if (result.isPresent()) {
            CloseSaleData d = result.get();
            if (d.location == null || d.paymentMethod == null || d.paymentMethod.isBlank()) {
                showFeedback("Selecciona ubicación y método de pago.");
                return Optional.empty();
            }
        }
        return result;
    }

    @FXML
    private void handleLogout() {
        userSession.clear();
        navigator.goTo(lblSubtotal, VIEW_LOGIN);
    }

    private void showFeedback(String message) {
        lblFeedback.setText(message);
        lblFeedback.setVisible(true);
        lblFeedback.setManaged(true);
    }

    private void clearFeedback() {
        lblFeedback.setText("");
        lblFeedback.setVisible(false);
        lblFeedback.setManaged(false);
    }

    public static class CartRow {
        private final ProductModel product;
        private final String name;
        private final BigDecimal unitPrice;
        private int quantity;

        public CartRow(ProductModel product) {
            this.product = product;
            this.name = product.getName();
            this.unitPrice = product.getPrice();
            this.quantity = 1;
        }

        public boolean sameProduct(ProductModel p) {
            return product.getProductId().equals(p.getProductId())
                    && product.getProvider().getId().equals(p.getProvider().getId());
        }

        public void increment() { quantity++; }
        public String getName() { return name; }
        public int getQuantity() { return quantity; }
        public BigDecimal getUnitPrice() { return unitPrice; }
        public BigDecimal getLineTotal() {
            return unitPrice.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);
        }
    }

    private static class CloseSaleData {
        final LocationModel location;
        final String paymentMethod;

        CloseSaleData(LocationModel location, String paymentMethod) {
            this.location = location;
            this.paymentMethod = paymentMethod;
        }
    }
}
