package com.poo.refaccionaria.controllers;

import com.poo.refaccionaria.models.SalesModel;
import com.poo.refaccionaria.models.SalesProductsModel;
import com.poo.refaccionaria.services.SalesService;
import com.poo.refaccionaria.services.TicketPdfService;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.FileChooser;

import java.io.File;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class TicketController {

    private static final String VIEW_SELLER = "/com/poo/refaccionaria/view/seller.fxml";
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneId.systemDefault());

    private final SalesService salesService;
    private final TicketPdfService ticketPdfService;
    private final TicketContext ticketContext;
    private final Navigator navigator;

    private SalesModel sale;
    private List<SalesProductsModel> details = List.of();

    @FXML private Label lblFolio;
    @FXML private Label lblFecha;
    @FXML private Label lblUbicacion;
    @FXML private Label lblVendedor;
    @FXML private Label lblPago;
    @FXML private Label lblSubtotal;
    @FXML private Label lblIva;
    @FXML private Label lblTotal;
    @FXML private Label lblFeedback;

    @FXML private TableView<SalesProductsModel> tableDetails;
    @FXML private TableColumn<SalesProductsModel, String> colSku;
    @FXML private TableColumn<SalesProductsModel, String> colProduct;
    @FXML private TableColumn<SalesProductsModel, Integer> colQty;
    @FXML private TableColumn<SalesProductsModel, BigDecimal> colUnitPrice;
    @FXML private TableColumn<SalesProductsModel, BigDecimal> colSubtotal;

    public TicketController(SalesService salesService,
                            TicketPdfService ticketPdfService,
                            TicketContext ticketContext,
                            Navigator navigator) {
        this.salesService = salesService;
        this.ticketPdfService = ticketPdfService;
        this.ticketContext = ticketContext;
        this.navigator = navigator;
    }

    @FXML
    public void initialize() {
        colSku.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getProduct().getProductId()));
        colProduct.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getProduct().getName()));
        colQty.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getAmount()).asObject());
        colUnitPrice.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getUnitPrice()));
        colSubtotal.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getSubtotal()));

        loadTicket();
    }

    private void loadTicket() {
        clearFeedback();
        String saleId = ticketContext.getCurrentSaleId();
        if (saleId == null || saleId.isBlank()) {
            showFeedback("No hay una venta seleccionada para mostrar ticket.");
            return;
        }

        try {
            sale = salesService.findById(saleId);
            details = salesService.findDetails(saleId);

            if (sale == null) {
                showFeedback("No se encontró la venta del ticket.");
                return;
            }

            lblFolio.setText("Folio: " + sale.getId());
            lblFecha.setText("Fecha: " + (sale.getDateTime() == null ? "-" : DATE_FORMAT.format(sale.getDateTime())));
            lblUbicacion.setText("Ubicación: " + (sale.getLocation() == null ? "-" : sale.getLocation().getName()));
            lblVendedor.setText("Vendedor: " + (sale.getSeller() == null ? "-" : sale.getSeller().getFullName()));
            lblPago.setText("Método de pago: " + (sale.getPaymentMethod() == null ? "-" : sale.getPaymentMethod()));

            lblSubtotal.setText(money(sale.getSubtotal()));
            lblIva.setText(money(sale.getTax()));
            lblTotal.setText(money(sale.getTotal()));

            tableDetails.setItems(FXCollections.observableArrayList(details));
        } catch (Exception e) {
            showFeedback("Error al cargar ticket: " + e.getMessage());
        }
    }

    @FXML
    private void handleGeneratePdf() {
        clearFeedback();
        if (sale == null) {
            showFeedback("No hay ticket cargado para generar PDF.");
            return;
        }

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Guardar ticket PDF");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF", "*.pdf"));
        chooser.setInitialFileName("ticket-" + safeFileName(sale.getId()) + ".pdf");

        File file = chooser.showSaveDialog(lblTotal.getScene().getWindow());
        if (file == null) return;

        try {
            ticketPdfService.generate(sale, details, file.toPath());
            showFeedback("PDF generado correctamente: " + file.getAbsolutePath());
        } catch (Exception e) {
            showFeedback("Error al generar PDF: " + e.getMessage());
        }
    }

    @FXML
    private void handleBack() {
        ticketContext.clear();
        navigator.goTo(lblTotal, VIEW_SELLER);
    }

    private String money(BigDecimal value) {
        if (value == null) return "$0.00";
        return "$" + value.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private String safeFileName(String value) {
        if (value == null || value.isBlank()) return "venta";
        return value.replaceAll("[^a-zA-Z0-9-_]", "_");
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
}
