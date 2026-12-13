package cl.duoc.brumaaustral.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class MainController {
    @FXML
    private TextField txtBuscar;

    @FXML
    private Button btnNuevo;

    @FXML
    private Button btnEditar;

    @FXML
    private Button btnEliminar;

    @FXML
    private Button btnEtiqueta;

    @FXML
    public void initialize() {
        this.txtBuscar.requestFocus();
    }

    @FXML
    void handleNuevo(ActionEvent event) {
    }

    @FXML
    void handleEditar(ActionEvent event) {
    }

    @FXML
    void handleEliminar(ActionEvent event) {
    }

    @FXML
    void handleVerEtiqueta(ActionEvent event) {
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}