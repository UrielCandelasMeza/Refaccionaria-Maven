package com.poo.refaccionaria.controllers;

import com.poo.refaccionaria.models.SalesModel;
import com.poo.refaccionaria.models.SalesProductsModel;
import com.poo.refaccionaria.services.SalesService;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.math.BigDecimal;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class SalesController {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneId.systemDefault());

    private final SalesService salesService;

    private final ObservableList<SalesModel> masterSales = FXCollections.observableArrayList();
    private final ObservableList<SalesProductsModel> detailRows = FXCollections.observableArrayList();
    private FilteredList<SalesModel> filteredSales;

    @FXML private TextField searchField;
    @FXML private Label feedbackLabel;

    @FXML private TableView<SalesModel> salesTable;
    @FXML private TableColumn<SalesModel, String> colSaleDate;
    @FXML private TableColumn<SalesModel, String> colSaleLocation;
    @FXML private TableColumn<SalesModel, String> colSaleSeller;
    @FXML private TableColumn<SalesModel, String> colSalePayment;
    @FXML private TableColumn<SalesModel, BigDecimal> colSaleSubtotal;
    @FXML private TableColumn<SalesModel, BigDecimal> colSaleTax;
    @FXML private TableColumn<SalesModel, BigDecimal> colSaleTotal;

    @FXML private TableView<SalesProductsModel> detailsTable;
    @FXML private TableColumn<SalesProductsModel, String> colDetailSku;
    @FXML private TableColumn<SalesProductsModel, String> colDetailName;
    @FXML private TableColumn<SalesProductsModel, Integer> colDetailQty;
    @FXML private TableColumn<SalesProductsModel, BigDecimal> colDetailUnitPrice;
    @FXML private TableColumn<SalesProductsModel, BigDecimal> colDetailSubtotal;

    public SalesController(SalesService salesService) {
        this.salesService = salesService;
    }

    @FXML
    public void initialize() {
        colSaleDate.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getDateTime() == null ? "" : DATE_FORMAT.format(d.getValue().getDateTime())));
        colSaleLocation.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getLocation() == null ? "" : d.getValue().getLocation().getName()));
        colSaleSeller.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getSeller() == null ? "-" : d.getValue().getSeller().getFullName()));
        colSalePayment.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getPaymentMethod() == null ? "-" : d.getValue().getPaymentMethod()));
        colSaleSubtotal.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getSubtotal()));
        colSaleTax.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getTax()));
        colSaleTotal.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getTotal()));

        colDetailSku.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getProduct().getProductId()));
        colDetailName.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getProduct().getName()));
        colDetailQty.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getAmount()).asObject());
        colDetailUnitPrice.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getUnitPrice()));
        colDetailSubtotal.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getSubtotal()));

        filteredSales = new FilteredList<>(masterSales, s -> true);
        salesTable.setItems(filteredSales);
        detailsTable.setItems(detailRows);

        searchField.textProperty().addListener((obs, oldV, newV) -> applyFilter(newV));
        salesTable.getSelectionModel().selectedItemProperty().addListener((obs, oldV, sale) -> loadDetails(sale));

        loadSales();
    }

    private void loadSales() {
        clearFeedback();
        try {
            masterSales.setAll(salesService.findAll());
            if (masterSales.isEmpty()) {
                showFeedback("No hay ventas registradas.");
            }
        } catch (Exception e) {
            showFeedback("Error al cargar ventas: " + e.getMessage());
        }
    }

    private void loadDetails(SalesModel sale) {
        detailRows.clear();
        if (sale == null) return;
        try {
            List<SalesProductsModel> details = salesService.findDetails(sale.getId());
            detailRows.setAll(details);
        } catch (Exception e) {
            showFeedback("Error al cargar detalle de venta: " + e.getMessage());
        }
    }

    private void applyFilter(String query) {
        String normalized = query == null ? "" : query.trim().toLowerCase();
        filteredSales.setPredicate(sale -> {
            if (normalized.isEmpty()) return true;
            String location = sale.getLocation() == null || sale.getLocation().getName() == null ? "" : sale.getLocation().getName().toLowerCase();
            String seller = sale.getSeller() == null ? "" : sale.getSeller().getFullName().toLowerCase();
            String payment = sale.getPaymentMethod() == null ? "" : sale.getPaymentMethod().toLowerCase();
            return location.contains(normalized) || seller.contains(normalized) || payment.contains(normalized);
        });
    }

    @FXML
    private void onRefresh() {
        salesTable.getSelectionModel().clearSelection();
        detailRows.clear();
        loadSales();
    }

    private void showFeedback(String message) {
        feedbackLabel.setText(message);
        feedbackLabel.setVisible(true);
        feedbackLabel.setManaged(true);
    }

    private void clearFeedback() {
        feedbackLabel.setText("");
        feedbackLabel.setVisible(false);
        feedbackLabel.setManaged(false);
    }
}
