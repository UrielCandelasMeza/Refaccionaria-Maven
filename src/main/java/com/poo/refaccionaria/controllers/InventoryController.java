package com.poo.refaccionaria.controllers;

import com.poo.refaccionaria.models.LocationModel;
import com.poo.refaccionaria.models.ProductInventoryModel;
import com.poo.refaccionaria.models.ProductModel;
import com.poo.refaccionaria.services.InventoryService;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.util.Optional;

public class InventoryController {

    private final InventoryService inventoryService;
    private final ObservableList<ProductInventoryModel> masterData = FXCollections.observableArrayList();
    private ProductInventoryModel selected;

    @FXML private TextField txtSearch;
    @FXML private TableView<ProductInventoryModel> tableInventory;
    @FXML private TableColumn<ProductInventoryModel, String> colSku;
    @FXML private TableColumn<ProductInventoryModel, String> colName;
    @FXML private TableColumn<ProductInventoryModel, String> colProvider;
    @FXML private TableColumn<ProductInventoryModel, String> colLocation;
    @FXML private TableColumn<ProductInventoryModel, Integer> colStock;
    @FXML private TableColumn<ProductInventoryModel, BigDecimal> colPrice;

    @FXML private ComboBox<ProductModel> cmbProduct;
    @FXML private ComboBox<LocationModel> cmbLocation;
    @FXML private TextField txtAmount;
    @FXML private Label lblFeedback;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @FXML
    public void initialize() {
        colSku.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getProduct().getProductId()));
        colName.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getProduct().getName()));
        colProvider.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getProduct().getProvider().getName()));
        colLocation.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getLocation().getName()));
        colStock.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getAmount()).asObject());
        colPrice.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getProduct().getPrice()));

        cmbProduct.setConverter(new StringConverter<>() {
            @Override public String toString(ProductModel p) {
                if (p == null) return "";
                String provider = p.getProvider() == null ? "" : " (" + p.getProvider().getName() + ")";
                return p.getProductId() + " - " + p.getName() + provider;
            }
            @Override public ProductModel fromString(String s) { return null; }
        });

        cmbLocation.setConverter(new StringConverter<>() {
            @Override public String toString(LocationModel l) { return l == null ? "" : l.getName(); }
            @Override public LocationModel fromString(String s) { return null; }
        });

        FilteredList<ProductInventoryModel> filtered = new FilteredList<>(masterData, i -> true);
        txtSearch.textProperty().addListener((obs, oldV, q) -> {
            String filter = q == null ? "" : q.trim().toLowerCase();
            filtered.setPredicate(item -> filter.isEmpty() || matches(item, filter));
        });
        tableInventory.setItems(filtered);

        tableInventory.getSelectionModel().selectedItemProperty().addListener((obs, oldV, row) -> {
            selected = row;
            if (row != null) {
                selectProduct(row.getProduct());
                selectLocation(row.getLocation());
                txtAmount.setText(Integer.toString(row.getAmount()));
                hideFeedback();
            }
        });

        reloadCatalogs();
        reloadData();
    }

    private boolean matches(ProductInventoryModel item, String filter) {
        String sku = lower(item.getProduct().getProductId());
        String name = lower(item.getProduct().getName());
        String provider = item.getProduct().getProvider() == null ? "" : lower(item.getProduct().getProvider().getName());
        String location = item.getLocation() == null ? "" : lower(item.getLocation().getName());
        return sku.contains(filter) || name.contains(filter) || provider.contains(filter) || location.contains(filter);
    }

    private static String lower(String value) {
        return value == null ? "" : value.toLowerCase();
    }

    private void reloadCatalogs() {
        try {
            cmbProduct.setItems(FXCollections.observableArrayList(inventoryService.findAllProducts()));
            cmbLocation.setItems(FXCollections.observableArrayList(inventoryService.findAllLocations()));
        } catch (Exception e) {
            showFeedback("Error al cargar catálogos: " + e.getMessage());
        }
    }

    private void reloadData() {
        try {
            masterData.setAll(inventoryService.findAll());
        } catch (Exception e) {
            showFeedback("Error al cargar inventario: " + e.getMessage());
        }
    }

    @FXML
    private void handleSave() {
        ProductModel product = cmbProduct.getValue();
        LocationModel location = cmbLocation.getValue();
        String amountText = txtAmount.getText() == null ? "" : txtAmount.getText().trim();

        if (product == null || location == null || amountText.isEmpty()) {
            showFeedback("Completa producto, ubicación y cantidad.");
            return;
        }

        int amount;
        try {
            amount = Integer.parseInt(amountText);
        } catch (NumberFormatException e) {
            showFeedback("Cantidad inválida.");
            return;
        }

        try {
            inventoryService.save(product, location, amount, selected);
            reloadData();
            clearForm();
        } catch (Exception e) {
            showFeedback(e.getMessage() == null ? "Error al guardar inventario." : e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        if (selected == null) {
            showFeedback("Selecciona un registro de inventario.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Eliminar inventario");
        confirm.setHeaderText("¿Eliminar el registro de inventario seleccionado?");
        confirm.setContentText(selected.getProduct().getName() + " - " + selected.getLocation().getName());
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isEmpty() || result.get() != ButtonType.OK) {
            return;
        }

        try {
            inventoryService.delete(selected);
            reloadData();
            clearForm();
        } catch (Exception e) {
            showFeedback("Error al eliminar inventario: " + e.getMessage());
        }
    }

    @FXML
    private void clearForm() {
        selected = null;
        tableInventory.getSelectionModel().clearSelection();
        cmbProduct.getSelectionModel().clearSelection();
        cmbLocation.getSelectionModel().clearSelection();
        txtAmount.clear();
        hideFeedback();
    }

    private void selectProduct(ProductModel target) {
        if (target == null) {
            cmbProduct.getSelectionModel().clearSelection();
            return;
        }
        for (ProductModel p : cmbProduct.getItems()) {
            if (p.getProductId().equals(target.getProductId())
                    && p.getProvider().getId().equals(target.getProvider().getId())) {
                cmbProduct.getSelectionModel().select(p);
                return;
            }
        }
    }

    private void selectLocation(LocationModel target) {
        if (target == null) {
            cmbLocation.getSelectionModel().clearSelection();
            return;
        }
        for (LocationModel l : cmbLocation.getItems()) {
            if (l.getId().equals(target.getId())) {
                cmbLocation.getSelectionModel().select(l);
                return;
            }
        }
    }

    private void showFeedback(String message) {
        lblFeedback.setText(message);
        lblFeedback.setVisible(true);
        lblFeedback.setManaged(true);
    }

    private void hideFeedback() {
        lblFeedback.setText("");
        lblFeedback.setVisible(false);
        lblFeedback.setManaged(false);
    }
}
