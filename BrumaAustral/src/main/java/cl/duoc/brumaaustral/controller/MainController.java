package cl.duoc.brumaaustral.controller;

import cl.duoc.brumaaustral.BrumaApplication;
import cl.duoc.brumaaustral.model.Cliente;
import cl.duoc.brumaaustral.model.Pedido;
import cl.duoc.brumaaustral.repository.PedidoRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;

public class MainController {
    @FXML
    private TextField txtBuscar;

    @FXML
    private TableView<Pedido> tablaPedidos;

    @FXML
    private TableColumn<Pedido, String> colCodigo;

    @FXML
    private TableColumn<Pedido, String> colTipo;

    @FXML
    private TableColumn<Pedido, String> colVariedad;

    @FXML
    private TableColumn<Pedido, String> colCliente;

    @FXML
    private TableColumn<Pedido, String> colEstado;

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

    private final ObservableList<Pedido> pedidosVisibles = FXCollections.observableArrayList();

    private PedidoRepository repository;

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

        this.txtBuscar.textProperty().addListener((obs, textoAnterior, textoNuevo) -> {
            this.filtrarTabla();
        });

        this.txtBuscar.requestFocus();
    }

    public void setRepository(PedidoRepository repository) {
        this.repository = repository;
        try {
            this.repository.cargarDatos();
        } catch (SQLException e) {
            this.mostrarAlerta(Alert.AlertType.ERROR, "Conexion a la base de datos",
                    "No se pudieron cargar los pedidos. Revise que MySQL este encendido y que exista "
                    + "la base de datos bruma_austral_db.\nDetalle: " + e.getMessage());
        }
        this.filtrarTabla();
    }
    private void filtrarTabla() {
        if (this.repository != null) {

            this.pedidosVisibles.setAll(this.repository.buscarPedidos(this.txtBuscar.getText()));
        }
    }

    private void actualizarBotones(Pedido seleccionado) {
        boolean haySeleccion = (seleccionado != null);
        this.btnEditar.setDisable(!haySeleccion);
        this.btnEliminar.setDisable(!haySeleccion);
        this.btnEtiqueta.setDisable(!haySeleccion);
    }

    @FXML
    void handleNuevo(ActionEvent event) {
        Pedido guardado = this.abrirFormulario(null);
        if (guardado != null) {
            this.filtrarTabla();
            this.tablaPedidos.getSelectionModel().select(guardado);
            this.mostrarAlerta(Alert.AlertType.INFORMATION,"Registro de pedido ",
                    "Pedido " + guardado.getCodigo() + " registrado correctamente.");
        }
    }

    @FXML
    void handleEditar(ActionEvent event) {
        Pedido seleccionado = this.tablaPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            this.mostrarAlerta(Alert.AlertType.WARNING, "Editar pedido", "Seleccione un pedido de la tabla para editarlo.");
            return;
        }
        Pedido guardado = this.abrirFormulario(seleccionado);
        if (guardado !=null) {
            this.filtrarTabla();
            this.tablaPedidos.getSelectionModel().select(guardado);
            this.mostrarAlerta(Alert.AlertType.INFORMATION, "Editar pedido",
                    "Pedido " + guardado.getCodigo() + " actualizado correctamente.");
        }
    }

    @FXML
    void handleEliminar(ActionEvent event) {
        Pedido seleccionado = this.tablaPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            this.mostrarAlerta(Alert.AlertType.WARNING, "Eliminar pedido", "Seleccione un pedido de la tabla para eliminarlo.");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Eliminar pedido");
        confirmacion.setHeaderText("¿Desea eliminar el pedido " + seleccionado.getCodigo() + "?");
        confirmacion.setContentText("Cliente: " + seleccionado.getCliente().getNombreCompleto()
                + "\nEsta acción no se puede deshacer.");
        confirmacion.showAndWait();

        if (confirmacion.getResult() == ButtonType.OK) {
            try {
                this.repository.eliminarPedido(seleccionado);
                this.filtrarTabla();
                this.mostrarAlerta(Alert.AlertType.INFORMATION, "Eliminar pedido",
                        "Pedido " + seleccionado.getCodigo() + " eliminado.");
            } catch (SQLException e) {
                this.mostrarAlerta(Alert.AlertType.ERROR, "Eliminar pedido",
                        "No se pudo eliminar el pedido.\nDetalle: " + e.getMessage());
            }
        }
     }

    @FXML
    void handleVerEtiqueta(ActionEvent event) {
        Pedido seleccionado = this.tablaPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            this.mostrarAlerta(Alert.AlertType.WARNING, "Etiqueta", "Seleccione un pedido de la tabla");
            return;
        }
        String etiqueta = seleccionado.generarEtiqueta().replace(" | ", "\n");
        this.mostrarAlerta(Alert.AlertType.INFORMATION, "Etiqueta de empaque",
                etiqueta + "\nPrecio total: $" + seleccionado.calcularPrecio());
    }

    private Pedido abrirFormulario(Pedido pedidoAEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(BrumaApplication.class.getResource("pedido-form-view.fxml"));
            Parent raiz = loader.load();

            PedidoFormController formulario = loader.getController();
            formulario.inicializarDatos(this.repository, pedidoAEditar);

            Stage ventana = new Stage();
            ventana.setTitle(pedidoAEditar == null ? "Nuevo pedido" : "Editar pedido");
            ventana.setScene(new Scene(raiz));
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.setResizable(false);
            ventana.showAndWait();

            return formulario.getPedidoGuardado();
        } catch (IOException e) {
            this.mostrarAlerta(Alert.AlertType.ERROR, "Formulario de pedido",
                    "No se pudo abrir el formulario.\nDetalle: " + e.getMessage());
            return null;
        }
    }

            private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}