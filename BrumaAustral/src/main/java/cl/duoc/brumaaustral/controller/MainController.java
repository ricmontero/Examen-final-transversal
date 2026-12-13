package cl.duoc.brumaaustral.controller;

import cl.duoc.brumaaustral.model.Cliente;
import cl.duoc.brumaaustral.model.Pedido;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class MainController {
    @FXML
    private TextField txtBuscar;

    @FXML
    private TableView<Pedido> tablaPedidos;

    @FXML
    private TableColumn<Pedido, String> colCodigo;

    @FXML
    private TableColumn<Pedido, String> ColTipo;

    @FXML
    private TableColumn<Pedido, String> colVariedad;

    @FXML
    private TableColumn<Pedido, String> colCliente;

    @FXML
    private TableColumn<Pedido, String> ColEstado;

    @FXML
    private TableColumn<Pedido, String> colPrecio;

    @FXML
    private Button btnNuevo;

    @FXML
    private Button btnEditar;

    @FXML
    private Button btnEliminar;

    @FXML
    private Button btnEtiqueta;

    private final ObservableList<Pedido> pedidoVisibles = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        this.colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        this.colVariedad.setCellValueFactory(new PropertyValueFactory<>("variedad"));
        this.colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));

        this.colTipo.setCellValueFactory(cellData -> {
            Pedido p = cellData.getValue();
            return new SimpleStringProperty(p.getTipo());
        });

        this.colCliente.setCellValueFactory(cellData -> {
            Cliente cliente = cellData.getValue().getCliente();
            return new SimpleStringProperty(cliente.getNombreCompleto() + " (" + cliente.getRut() + ")");
        });

        this.colPrecio.setCellValueFactory(cellData -> {
                Pedido p = cellData.getValue();
                return new SimpleStringProperty("$" + p.calcularPrecio());
        });

        this.tablaPedidos.setItems(this.pedidosVisibles);

        this.actualizarBotones(null);
        this.tablaPedidos.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionado) -> {
            this.actualizarBotones(seleccionado);
        });

        this.txtBuscar.requestFocus();
    }

    private void actualizarBotones(Pedido seleccionado) {
        boolean haySeleccion = (seleccionado != null);
        this.btnEditar.setDisable(!haySeleccion);
        this.btnEliminar.setDisable(!haySeleccion);
        this.btnEtiqueta.setDisable(!haySeleccion);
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