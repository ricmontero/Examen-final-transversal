package cl.duoc.brumaaustral.controller;

import cl.duoc.brumaaustral.model.Cliente;
import cl.duoc.brumaaustral.model.Pedido;
import cl.duoc.brumaaustral.model.PedidoCapsulas;
import cl.duoc.brumaaustral.model.PedidoGrano;
import cl.duoc.brumaaustral.model.PedidoMolido;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class PedidoFormController {
    @FXML
    private Label lblTitulo;

    @FXML
    private ComboBox<String> cmbTipo;

    @FXML
    private TextField txtCodigo;

    @FXML
    private TextField txtVariedad;

    @FXML
    private ComboBox<String> cmbOrigen;

    @FXML
    private TextField txtIntensidad;

    @FXML
    private ComboBox<String> cmbEstado;

    @FXML
    private TextField txtGramos;

    @FXML
    private ComboBox<String> cmbTueste;

    @FXML
    private TextField txtBolsas;

    @FXML
    private ComboBox<String> cmbMolienda;

    @FXML
    private TextField txtCajas;

    @FXML
    private ComboBox<String> cmbCompatibilidad;

    @FXML
    private CheckBox chkClienteNuevo;

    @FXML
    private ComboBox<Cliente> cmbCliente;

    @FXML
    private TextField txtRut;

    @FXML
    private TextField txtNombre;

    @FXML
    private TextField txtTelefono;

    @FXML
    private TextField txtCorreo;

    @FXML
    private Button btnGuardar;

    @FXML
    private Button btnCancelar;

    private Pedido pedidoGuardado;

    @FXML
    public void initialize() {
        this.cmbTipo.getItems().addAll("Grano", "Molido", "Cápsulas");
        this.cmbOrigen.getItems().addAll(Pedido.ORIGENES);
        this.cmbEstado.getItems().addAll(Pedido.ESTADOS);
        this.cmbTueste.getItems().addAll(PedidoGrano.TUESTES);
        this.cmbMolienda.getItems().addAll(PedidoMolido.MOLIENDAS);
        this.cmbCompatibilidad.getItems().addAll(PedidoCapsulas.COMPATIBILIDADES);

        this.cmbTipo.getSelectionModel().selectFirst();

        this.cmbEstado.getSelectionModel().selectFirst();
        this.cmbEstado.setDisable(true);

        this.handleCambioTipo();
        this.handleClienteNuevo();
    }

    public Pedido getPedidoGuardado() {
        return this.pedidoGuardado;
    }

    @FXML
    void handleCambioTipo() {
        String tipo = this.cmbTipo.getValue();
        boolean esGrano = "Grano".equals(tipo);
        boolean esMolido = "Molido".equals(tipo);
        boolean esCapsulas = "Cápsulas".equals(tipo);

        this.txtGramos.setDisable(!esGrano);
        this.cmbTueste.setDisable(!esGrano);

        this.txtBolsas.setDisable(!esMolido);
        this.cmbMolienda.setDisable(!esMolido);

        this.txtCajas.setDisable(!esCapsulas);
        this.cmbCompatibilidad.setDisable(!esCapsulas);
    }

    @FXML
    void handleClienteNuevo() {
        boolean esNuevo = this.chkClienteNuevo.isSelected();
        this.cmbCliente.setDisable(esNuevo);
        this.txtRut.setDisable(!esNuevo);
        this.txtNombre.setDisable(!esNuevo);
        this.txtTelefono.setDisable(!esNuevo);
        this.txtCorreo.setDisable(!esNuevo);
    }

    @FXML
    void handleGuardar(ActionEvent event) {
    }

    @FXML
    void handleCancelar(ActionEvent event) {
        this.pedidoGuardado = null;
        this.cerrarVentana();
    }

    private void cerrarVentana() {
        Stage ventana = (Stage) this.btnGuardar.getScene().getWindow();
        ventana.close();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}





