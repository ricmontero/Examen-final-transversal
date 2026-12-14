package cl.duoc.brumaaustral.controller;

import cl.duoc.brumaaustral.model.Cliente;
import cl.duoc.brumaaustral.model.Pedido;
import cl.duoc.brumaaustral.model.PedidoCapsulas;
import cl.duoc.brumaaustral.model.PedidoGrano;
import cl.duoc.brumaaustral.model.PedidoMolido;
import cl.duoc.brumaaustral.repository.PedidoRepository;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.SQLException;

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

    private PedidoRepository repository;
    private Pedido pedidoEditado;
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

    public void inicializarDatos(PedidoRepository repository, Pedido pedido) {
        this.repository = repository;
        this.pedidoEditado = pedido;
        this.cmbCliente.getItems().setAll(repository.listarClientes());

        if (pedido == null) {
            this.lblTitulo.setText("Nuevo pedido");
        } else {
            this.lblTitulo.setText("Editar pedido" + pedido.getCodigo());
            this.cargarPedido(pedido);
        }
    }

    public Pedido getPedidoGuardado() {
        return this.pedidoGuardado;
    }

    private void cargarPedido(Pedido pedido) {
        this.txtCodigo.setText(pedido.getCodigo());
        this.txtCodigo.setEditable(false);
        this.cmbTipo.setValue(pedido.getTipo());
        this.cmbTipo.setDisable(true);
        this.txtVariedad.setText(pedido.getVariedad());
        this.cmbOrigen.setValue(pedido.getOrigen());
        this.txtIntensidad.setText(String.valueOf(pedido.getIntensidad()));
        this.cmbEstado.setValue(pedido.getEstado());
        this.cmbEstado.setDisable(false);

        if (pedido instanceof PedidoGrano) {
            PedidoGrano grano = (PedidoGrano) pedido;
            this.txtGramos.setText(String.valueOf(grano.getGramos()));
            this.cmbTueste.setValue(grano.getTueste());
        } else if (pedido instanceof PedidoMolido) {
            PedidoMolido molido = (PedidoMolido) pedido;
            this.txtBolsas.setText(String.valueOf(molido.getBolsas()));
            this.cmbMolienda.setValue(molido.getMolienda());
        } else if (pedido instanceof PedidoCapsulas) {
            PedidoCapsulas capsulas = (PedidoCapsulas) pedido;
            this.txtCajas.setText(String.valueOf(capsulas.getCajas()));
            this.cmbCompatibilidad.setValue(capsulas.getCompatibilidad());
        }

        for (Cliente cliente : this.cmbCliente.getItems()) {
            if (cliente.getRut().equals(pedido.getCliente().getRut())) {
                this.cmbCliente.setValue(cliente);
            }
        }
        this.chkClienteNuevo.setSelected(false);
        this.chkClienteNuevo.setDisable(true);

        this.handleCambioTipo();
        this.handleClienteNuevo();
        this.btnGuardar.setText("Guardar cambios");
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
        try {
            boolean clienteNuevo = this.chkClienteNuevo.isSelected();
            Cliente cliente = this.obtenerCliente();
            Pedido pedido = this.construirPedido(cliente);

            if (this.pedidoEditado == null) {
                this.repository.registrarPedido(pedido, clienteNuevo);
            } else {
                pedido.setEstado(this.cmbEstado.getValue());
                this.repository.actualizarPedido(pedido);
            }
            this.pedidoGuardado = pedido;
            this.cerrarVentana();
        } catch (IllegalArgumentException e) {
            this.mostrarAlerta(Alert.AlertType.WARNING, "Datos invalidos", e.getMessage());
        } catch (SQLException e) {
            this.mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos",
                    "No se pudo guardar el pedidod..\nDetalle: " + e.getMessage());
        }
    }

    @FXML
    void handleCancelar(ActionEvent event) {
        this.pedidoGuardado = null;
        this.cerrarVentana();
    }

    private Cliente obtenerCliente() {
        if (this.chkClienteNuevo.isSelected()) {
            return new Cliente(this.txtRut.getText(), this.txtNombre.getText(),
                    this.txtTelefono.getText(), this.txtCorreo.getText());
        }
        Cliente seleccionado = this.cmbCliente.getValue();
        if (seleccionado == null) {
            throw new IllegalArgumentException("Seleccione un cliente registrado o marque \"Registrar cliente nuevo\".");
        }
        return seleccionado;
    }

    private Pedido construirPedido(Cliente cliente) {
        String tipo = this.cmbTipo.getValue();
        String codigo = this.txtCodigo.getText();
        String variedad = this  .txtVariedad.getText();
        String origen = this.cmbOrigen.getValue();
        int intensidad = this.leerEntero(this.txtIntensidad, "Intensidad");

        if ("Grano".equals(tipo)) {
            int gramos = this.leerEntero(this.txtGramos, "Gramos");
            return new PedidoGrano(codigo, variedad, origen, intensidad, cliente, gramos, this.cmbTueste.getValue());
            } else if ("Molido".equals(tipo)) {
                int bolsas = this.leerEntero(this.txtBolsas, "Bolsas");
                return new PedidoMolido(codigo, variedad, origen, intensidad, cliente, bolsas, this.cmbMolienda.getValue());
        } else if ("Cápsulas".equals(tipo)) {
            int cajas = this.leerEntero(this.txtCajas, "Cajas");
            return new PedidoCapsulas(codigo, variedad, origen, intensidad, cliente, cajas, this.cmbCompatibilidad.getValue());
        } else {
            throw new IllegalArgumentException("Seleccione el tipo de pedido.");
        }
    }

    private int leerEntero(TextField campo, String nombreCampo) {
        String texto = campo.getText().trim();
        if (texto.isEmpty()) {
            throw new IllegalArgumentException("El campo" + nombreCampo + "es obligatorio.");
        }
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(" El campo " + nombreCampo + " debe ser un numero entero (sin puntos ni letras). ");
        }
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





