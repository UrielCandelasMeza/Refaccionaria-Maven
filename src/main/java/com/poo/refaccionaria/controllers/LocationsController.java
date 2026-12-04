package com.poo.refaccionaria.controllers;

import com.poo.refaccionaria.models.LocationModel;
import com.poo.refaccionaria.services.LocationService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class LocationsController {

    private final LocationService locationService;
    private final ObservableList<LocationModel> masterData = FXCollections.observableArrayList();
    private LocationModel selected;

    @FXML private TextField txtSearch;
    @FXML private TableView<LocationModel> tableLocations;
    @FXML private TableColumn<LocationModel, String> colName;
    @FXML private TableColumn<LocationModel, String> colDirection;
    @FXML private TextField txtName;
    @FXML private TextArea txtDirection;
    @FXML private Label lblFeedback;

    public LocationsController(LocationService locationService) {
        this.locationService = locationService;
    }

    @FXML
    public void initialize() {
        colName.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));
        colDirection.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDirection()));

        FilteredList<LocationModel> filtered = new FilteredList<>(masterData, l -> true);
        txtSearch.textProperty().addListener((obs, oldV, q) -> {
            String filter = q == null ? "" : q.trim().toLowerCase();
            filtered.setPredicate(l -> filter.isEmpty()
                    || l.getName().toLowerCase().contains(filter)
                    || l.getDirection().toLowerCase().contains(filter));
        });
        tableLocations.setItems(filtered);

        tableLocations.getSelectionModel().selectedItemProperty().addListener((obs, oldV, row) -> {
            selected = row;
            if (row != null) {
                txtName.setText(row.getName());
                txtDirection.setText(row.getDirection());
            }
        });

        reloadData();
    }

    private void reloadData() {
        masterData.setAll(locationService.findAll());
    }

    @FXML
    private void handleSave() {
        String name = txtName.getText().trim();
        String direction = txtDirection.getText().trim();
        if (name.isEmpty() || direction.isEmpty()) {
            showFeedback("Nombre y dirección son obligatorios.");
            return;
        }

        try {
            locationService.save(selected, name, direction);
            reloadData();
            clearForm();
        } catch (Exception e) {
            showFeedback("Error al guardar: " + e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        if (selected == null) {
            showFeedback("Selecciona una locación.");
            return;
        }
        try {
            locationService.delete(selected);
            reloadData();
            clearForm();
        } catch (Exception e) {
            showFeedback("Error al eliminar locación.");
        }
    }

    @FXML
    private void clearForm() {
        selected = null;
        tableLocations.getSelectionModel().clearSelection();
        txtName.clear();
        txtDirection.clear();
        lblFeedback.setVisible(false);
        lblFeedback.setManaged(false);
    }

    private void showFeedback(String msg) {
        lblFeedback.setText(msg);
        lblFeedback.setVisible(true);
        lblFeedback.setManaged(true);
    }
}
