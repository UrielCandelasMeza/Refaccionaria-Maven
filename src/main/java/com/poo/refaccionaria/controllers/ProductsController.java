package com.poo.refaccionaria.controllers;

import com.poo.refaccionaria.models.ProductModel;
import com.poo.refaccionaria.models.ProviderModel;
import com.poo.refaccionaria.services.ProductService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.StringConverter;

import java.math.BigDecimal;

public class ProductsController {

    private final ProductService productService;
    private final ObservableList<ProductModel> masterData = FXCollections.observableArrayList();
    private ProductModel selected;

    @FXML private TextField txtSearch;
    @FXML private TableView<ProductModel> tableProducts;
    @FXML private TableColumn<ProductModel, String> colCode;
    @FXML private TableColumn<ProductModel, String> colName;
    @FXML private TableColumn<ProductModel, String> colProvider;
    @FXML private TableColumn<ProductModel, String> colPrice;
    @FXML private TableColumn<ProductModel, String> colDescription;

    @FXML private TextField txtProductId;
    @FXML private ComboBox<ProviderModel> cmbProvider;
    @FXML private TextField txtName;
    @FXML private TextField txtPrice;
    @FXML private TextArea txtDescription;
    @FXML private Label lblFeedback;

    public ProductsController(ProductService productService) {
        this.productService = productService;
    }

    @FXML
    public void initialize() {
        colCode.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getProductId()));
        colName.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));
        colProvider.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getProvider().getName()));
        colPrice.setCellValueFactory(d -> new SimpleStringProperty("$" + d.getValue().getPrice()));
        colDescription.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDescription()));

        cmbProvider.setConverter(new StringConverter<>() {
            @Override public String toString(ProviderModel p) { return p == null ? "" : p.getName(); }
            @Override public ProviderModel fromString(String s) { return null; }
        });

        FilteredList<ProductModel> filtered = new FilteredList<>(masterData, p -> true);
        txtSearch.textProperty().addListener((obs, oldV, q) -> {
            String filter = q == null ? "" : q.trim().toLowerCase();
            filtered.setPredicate(p -> filter.isEmpty()
                    || p.getProductId().toLowerCase().contains(filter)
                    || p.getName().toLowerCase().contains(filter));
        });
        tableProducts.setItems(filtered);

        tableProducts.getSelectionModel().selectedItemProperty().addListener((obs, oldV, row) -> {
            selected = row;
            if (row != null) {
                txtProductId.setText(row.getProductId());
                txtProductId.setDisable(true); // parte del @IdClass
                cmbProvider.getSelectionModel().select(row.getProvider());
                cmbProvider.setDisable(true);  // parte del @IdClass
                txtName.setText(row.getName());
                txtPrice.setText(row.getPrice().toPlainString());
                txtDescription.setText(row.getDescription());
            }
        });

        reloadProviders();
        reloadProducts();
    }

    private void reloadProviders() {
        cmbProvider.setItems(FXCollections.observableArrayList(productService.findAllProviders()));
    }

    private void reloadProducts() {
        masterData.setAll(productService.findAll());
    }

    @FXML
    private void handleSave() {
        String code = txtProductId.getText().trim();
        ProviderModel prov = cmbProvider.getValue();
        String name = txtName.getText().trim();
        String priceStr = txtPrice.getText().trim();
        String desc = txtDescription.getText().trim();

        if (code.isEmpty() || prov == null || name.isEmpty() || priceStr.isEmpty() || desc.isEmpty()) {
            showFeedback("Completa todos los campos obligatorios.");
            return;
        }

        BigDecimal price;
        try {
            price = new BigDecimal(priceStr);
        } catch (NumberFormatException ex) {
            showFeedback("Precio inválido.");
            return;
        }

        try {
            productService.save(code, prov, name, price, desc, selected);
            reloadProducts();
            clearForm();
        } catch (Exception e) {
            showFeedback("Error al guardar producto: " + e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        if (selected == null) {
            showFeedback("Selecciona un producto.");
            return;
        }
        try {
            productService.delete(selected);
            reloadProducts();
            clearForm();
        } catch (Exception e) {
            showFeedback("Error al eliminar producto.");
        }
    }

    @FXML
    private void clearForm() {
        selected = null;
        tableProducts.getSelectionModel().clearSelection();
        txtProductId.clear();
        txtProductId.setDisable(false);
        cmbProvider.getSelectionModel().clearSelection();
        cmbProvider.setDisable(false);
        txtName.clear();
        txtPrice.clear();
        txtDescription.clear();
        lblFeedback.setVisible(false);
        lblFeedback.setManaged(false);
    }

    private void showFeedback(String msg) {
        lblFeedback.setText(msg);
        lblFeedback.setVisible(true);
        lblFeedback.setManaged(true);
    }
}
