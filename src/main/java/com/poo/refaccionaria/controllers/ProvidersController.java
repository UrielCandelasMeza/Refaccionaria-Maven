package com.poo.refaccionaria.controllers;

import com.poo.refaccionaria.models.ProviderModel;
import com.poo.refaccionaria.services.ProviderService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class ProvidersController {

    private final ProviderService providerService;
    private final ObservableList<ProviderModel> masterData = FXCollections.observableArrayList();
    private ProviderModel selected;

    @FXML private TextField txtSearch;
    @FXML private TableView<ProviderModel> tableProviders;
    @FXML private TableColumn<ProviderModel, String> colName;
    @FXML private TableColumn<ProviderModel, String> colDescription;
    @FXML private TextField txtName;
    @FXML private TextArea txtDescription;
    @FXML private Label lblFeedback;

    public ProvidersController(ProviderService providerService) {
        this.providerService = providerService;
    }

    @FXML
    public void initialize() {
        colName.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));
        colDescription.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDescription()));

        FilteredList<ProviderModel> filtered = new FilteredList<>(masterData, p -> true);
        txtSearch.textProperty().addListener((obs, oldV, q) -> {
            String filter = q == null ? "" : q.trim().toLowerCase();
            filtered.setPredicate(p -> filter.isEmpty() || p.getName().toLowerCase().contains(filter));
        });
        tableProviders.setItems(filtered);

        tableProviders.getSelectionModel().selectedItemProperty().addListener((obs, oldV, row) -> {
            selected = row;
            if (row != null) {
                txtName.setText(row.getName());
                txtDescription.setText(row.getDescription());
            }
        });

        reloadData();
    }

    private void reloadData() {
        masterData.setAll(providerService.findAll());
    }

    @FXML
    private void handleSave() {
        String name = txtName.getText().trim();
        String desc = txtDescription.getText().trim();
        if (name.isEmpty() || desc.isEmpty()) {
            showFeedback("Nombre y descripción son obligatorios.");
            return;
        }

        try {
            providerService.save(selected, name, desc);
            reloadData();
            clearForm();
        } catch (Exception e) {
            showFeedback("Error al guardar: " + e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        if (selected == null) {
            showFeedback("Selecciona un proveedor.");
            return;
        }
        try {
            providerService.delete(selected);
            reloadData();
            clearForm();
        } catch (Exception e) {
            showFeedback("No se puede eliminar (puede tener productos asociados).");
        }
    }

    @FXML
    private void clearForm() {
        selected = null;
        tableProviders.getSelectionModel().clearSelection();
        txtName.clear();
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
