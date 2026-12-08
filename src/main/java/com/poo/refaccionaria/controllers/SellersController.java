package com.poo.refaccionaria.controllers;

import com.poo.refaccionaria.models.UserModel;
import com.poo.refaccionaria.services.SellersService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.Optional;

public class SellersController {

    private final SellersService sellersService;
    private final ObservableList<UserModel> masterSellers = FXCollections.observableArrayList();
    private FilteredList<UserModel> filteredSellers;
    private UserModel selected;

    @FXML private TextField searchSellerField;
    @FXML private TableView<UserModel> sellerTable;
    @FXML private TableColumn<UserModel, String> colSellerName;
    @FXML private TableColumn<UserModel, String> colSellerLastName;
    @FXML private TableColumn<UserModel, String> colSellerEmail;
    @FXML private TableColumn<UserModel, String> colSellerActive;

    @FXML private TextField txtName;
    @FXML private TextField txtLastName;
    @FXML private TextField txtEmail;
    @FXML private PasswordField txtPassword;
    @FXML private Label lblStatus;
    @FXML private Label feedbackLabel;
    @FXML private Button toggleStatusButton;

    public SellersController(SellersService sellersService) {
        this.sellersService = sellersService;
    }

    @FXML
    public void initialize() {
        colSellerName.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));
        colSellerLastName.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getLastName()));
        colSellerEmail.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEmail()));
        colSellerActive.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().isActive() ? "Activo" : "Inactivo"));

        filteredSellers = new FilteredList<>(masterSellers, s -> true);
        sellerTable.setItems(filteredSellers);

        searchSellerField.textProperty().addListener((obs, oldVal, newVal) -> applyFilter(newVal));
        sellerTable.getSelectionModel().selectedItemProperty().addListener((obs, oldV, row) -> {
            selected = row;
            if (row != null) {
                txtName.setText(row.getName());
                txtLastName.setText(row.getLastName());
                txtEmail.setText(row.getEmail());
                txtPassword.clear();
                lblStatus.setText("Estado: " + (row.isActive() ? "Activo" : "Inactivo"));
                if (toggleStatusButton != null) toggleStatusButton.setDisable(false);
            } else {
                if (toggleStatusButton != null) toggleStatusButton.setDisable(true);
                lblStatus.setText("Estado: -");
            }
        });

        if (toggleStatusButton != null) toggleStatusButton.setDisable(true);
        loadSellers();
    }

    private void loadSellers() {
        clearFeedback();
        try {
            masterSellers.setAll(sellersService.findAllSellers());
        } catch (Exception e) {
            showFeedback("Error al cargar vendedores: " + e.getMessage());
        }
    }

    private void applyFilter(String query) {
        String normalized = query == null ? "" : query.trim().toLowerCase();
        filteredSellers.setPredicate(seller -> {
            if (normalized.isEmpty()) return true;
            String fullName = seller.getFullName().toLowerCase();
            String email = seller.getEmail() == null ? "" : seller.getEmail().toLowerCase();
            return fullName.contains(normalized) || email.contains(normalized);
        });
    }

    @FXML
    private void handleSave() {
        String name = txtName.getText() == null ? "" : txtName.getText().trim();
        String lastName = txtLastName.getText() == null ? "" : txtLastName.getText().trim();
        String email = txtEmail.getText() == null ? "" : txtEmail.getText().trim();
        String password = txtPassword.getText() == null ? "" : txtPassword.getText();

        if (name.isEmpty() || lastName.isEmpty() || email.isEmpty()) {
            showFeedback("Nombre, apellido y correo son obligatorios.");
            return;
        }
        if (!email.contains("@") || !email.contains(".")) {
            showFeedback("Correo inválido.");
            return;
        }
        if (selected == null && password.isBlank()) {
            showFeedback("La contraseña es obligatoria para un nuevo vendedor.");
            return;
        }
        if (!password.isBlank() && password.length() < 4) {
            showFeedback("La contraseña debe tener al menos 4 caracteres.");
            return;
        }

        try {
            if (selected == null) {
                sellersService.create(name, lastName, email, password);
            } else {
                sellersService.update(selected.getId(), name, lastName, email, password);
            }
            loadSellers();
            clearForm();
        } catch (Exception e) {
            showFeedback("Error al guardar vendedor: " + e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        if (selected == null) {
            showFeedback("Selecciona un vendedor.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Eliminar vendedor");
        confirm.setHeaderText("¿Eliminar al vendedor seleccionado?");
        confirm.setContentText(selected.getFullName() + " (" + selected.getEmail() + ")");
        Optional<ButtonType> res = confirm.showAndWait();
        if (res.isEmpty() || res.get() != ButtonType.OK) return;

        try {
            sellersService.delete(selected.getId());
            loadSellers();
            clearForm();
        } catch (Exception e) {
            showFeedback("Error al eliminar vendedor: " + e.getMessage());
        }
    }

    @FXML
    private void onToggleStatus() {
        if (selected == null) {
            showFeedback("Selecciona un vendedor.");
            return;
        }
        try {
            sellersService.toggleActive(selected.getId());
            String selectedId = selected.getId();
            loadSellers();
            // re-seleccionar para mantener el formulario actualizado
            masterSellers.stream()
                    .filter(u -> u.getId().equals(selectedId))
                    .findFirst()
                    .ifPresent(u -> sellerTable.getSelectionModel().select(u));
        } catch (Exception e) {
            showFeedback("Error al cambiar estado: " + e.getMessage());
        }
    }

    @FXML
    private void clearForm() {
        selected = null;
        sellerTable.getSelectionModel().clearSelection();
        txtName.clear();
        txtLastName.clear();
        txtEmail.clear();
        txtPassword.clear();
        lblStatus.setText("Estado: -");
        if (toggleStatusButton != null) toggleStatusButton.setDisable(true);
        clearFeedback();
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
