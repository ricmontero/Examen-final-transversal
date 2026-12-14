package cl.duoc.brumaaustral.repository;

import cl.duoc.brumaaustral.dao.ICrudable;
import cl.duoc.brumaaustral.model.Cliente;
import cl.duoc.brumaaustral.model.Pedido;

import java.sql.SQLException;
import java.util.ArrayList;

public class PedidoRepository {
    public static final int MAX_PEDIDOS_POR_CLIENTE = 3;

    private final ICrudable<Pedido> pedidoDAO;
    private final ICrudable<Cliente> clienteDAO;
    private final ArrayList<Pedido> pedidos;
    private final ArrayList<Cliente> clientes;

    public PedidoRepository(ICrudable<Pedido> pedidoDAO, ICrudable<Cliente> clienteDAO) {
        this.pedidoDAO = pedidoDAO;
        this.clienteDAO= clienteDAO;
        this.pedidos = new ArrayList<>();
        this.clientes= new ArrayList<>();
    }

    public void cargarDatos() throws SQLException {
        this.clientes.clear();
        this.clientes.addAll(this.clienteDAO.read());
        this.pedidos.clear();
        this.pedidos.addAll(this.pedidoDAO.read());
    }

    public ArrayList<Pedido> listarPedidos() {
        return new ArrayList<>(this.pedidos);
    }

    public ArrayList<Cliente> listarClientes() {
        return new ArrayList<>(this.clientes);
    }

    public ArrayList<Pedido> buscarPedidos(String texto) {
        ArrayList<Pedido> resultado = new ArrayList<>();
        String criterio = (texto == null ? "" : texto.trim().toLowerCase());
        for (Pedido pedido : this.pedidos) {
            boolean coincideCodigo = pedido.getCodigo().toLowerCase().contains(criterio);
            boolean coincideRut= pedido.getCliente().getRut().toLowerCase().contains(criterio);
            boolean coincideNombre = pedido.getCliente().getNombreCompleto().toLowerCase().contains(criterio);
            if (criterio.isEmpty() || coincideCodigo || coincideRut || coincideNombre) {
                resultado.add(pedido);
            }
        }
        return resultado;
    }

    public int contarPedidosDeCliente(String rut) {
        int cantidad = 0;
        for (Pedido pedido : this.pedidos) {
            if (pedido.getCliente().getRut().equals(rut)) {
                cantidad++;
            }
        }
        return cantidad;
    }

    public int contarPedidosDeCliente(Cliente cliente) {
        return this.contarPedidosDeCliente(cliente.getRut());
    }

    public boolean existeCodigo(String codigo) {
        for (Pedido pedido : this.pedidos) {
            if (pedido.getCodigo().equalsIgnoreCase(codigo)) {
                return true;
            }
        }
        return false;
    }

    public boolean existeRut(String rut) {
        for (Cliente cliente : this.clientes) {
            if (cliente.getRut().equalsIgnoreCase(rut)) {
                return true;
            }
        }
        return false;
    }

    private void validarLimiteCliente(Cliente cliente) {
        int cantidad = this.contarPedidosDeCliente(cliente);
        if (cantidad >= MAX_PEDIDOS_POR_CLIENTE) {
            throw new IllegalArgumentException("El cliente " + cliente.getNombreCompleto() + " ya tiene "
            + cantidad + " pedidos registrados. El maximo permitido por cliente es "
            + MAX_PEDIDOS_POR_CLIENTE + ".");
        }
    }

    public void registrarPedido(Pedido pedido) throws SQLException {
        this.registrarPedido(pedido, false);
    }

    public void registrarPedido(Pedido pedido, boolean clienteNuevo) throws SQLException {
        if (this.existeCodigo(pedido.getCodigo())) {
            throw new IllegalArgumentException("Ya existe un pedido con el codigo " + pedido.getCodigo()
            + ". Ingrese un codigo distinto.");
        }
        Cliente cliente = pedido.getCliente();
        if (clienteNuevo) {
            if (this.existeRut(cliente.getRut())) {
                throw new IllegalArgumentException("Ya existe un cliente con el rut " + cliente.getRut()
                + ". Seleccionelo de la lista de clientes registrados. ");
            }
            if (!this.clienteDAO.create(cliente)) {
                throw new SQLException("No se pudo registrar el cliente en la base de datos.");
            }
            this.clientes.add(cliente);
        } else {
            this.validarLimiteCliente(cliente);
        }
        if (!this.pedidoDAO.create(pedido)) {
            throw new SQLException("No se pudo registrar el pedido en la base de datos.");
        }
        this.pedidos.add(pedido);
    }

    public void actualizarPedido(Pedido pedidoEditado) throws SQLException {
        int indice = this.pedidos.indexOf(pedidoEditado);
        if (indice == -1) {
            throw new IllegalArgumentException("El pedido " + pedidoEditado.getCodigo() + " no existe. ");
        }
        Pedido original = this.pedidos.get(indice);
        Cliente nuevoCliente = pedidoEditado.getCliente();
        if (!original.getCliente().equals(nuevoCliente)) {
            this.validarLimiteCliente(nuevoCliente);
        }
        if (!this.pedidoDAO.update(pedidoEditado)) {
            throw new SQLException("No se encontro el pedido " + pedidoEditado.getCodigo() + " en la base de datos.");
        }
        this.pedidos.set(indice, pedidoEditado);
    }

    public void eliminarPedido(Pedido pedido) throws SQLException {
        if (!this.pedidoDAO.delete(pedido)) {
            throw new SQLException("No se encontro el pedido " + pedido.getCodigo() + " en la base de datos.");
        }
        this.pedidos.remove(pedido);
    }
}
