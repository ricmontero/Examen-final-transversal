package cl.duoc.brumaaustral.dao;

import cl.duoc.brumaaustral.config.Conexion;
import cl.duoc.brumaaustral.model.Cliente;
import cl.duoc.brumaaustral.model.Pedido;
import cl.duoc.brumaaustral.model.PedidoCapsulas;
import cl.duoc.brumaaustral.model.PedidoGrano;
import cl.duoc.brumaaustral.model.PedidoMolido;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class PedidoDAO implements ICrudable<Pedido> {
    private static final String SQL_INSERT_PEDIDO =
            "INSERT INTO pedido(codigo, tipo, variedad, origen, intensidad, estado, rut_cliente) "
            + "VALUES(?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_INSERT_GRANO =
            "INSERT INTO pedido_grano(codigo, gramos, tueste) VALUES(?, ?, ?)";
    private static final String SQL_INSERT_MOLIDO =
            "INSERT INTO pedido_molido(codigo, bolsas, molienda) VALUES(?, ?, ?)";
    private static final String SQL_INSERT_CAPSULAS=
            "INSERT INTO pedido_capsulas(codigo, cajas, compatibilidad) VALUES(?, ?, ?)";

    private static final String SQL_SELECT=
            "SELECT p.codigo, p.tipo, p.variedad, p.origen, p.intensidad, p.estado, "
            + "c.rut, c.nombre_completo, c.telefono, c.correo, "
            + "g.gramos, g.tueste, m.bolsas, m.molienda, k.cajas, k.compatibilidad "
            + "FROM pedido p "
            + "JOIN cliente c ON p.rut_cliente = c.rut "
            + "LEFT JOIN pedido_grano g ON p.codigo = g.codigo "
            + "LEFT JOIN pedido_molido m ON p.codigo = m.codigo "
            + "LEFT JOIN pedido_capsulas k ON p.codigo = k.codigo "
            + "ORDER BY p.codigo";

    private static final String SQL_UPDATE_PEDIDO=
            "UPDATE pedido SET variedad = ?, origen = ?, intensidad=?, estado=?, rut_cliente = ? "
            + "WHERE codigo = ?";
    private static final String SQL_UPDATE_GRANO =
            "UPDATE pedido_grano SET gramos = ?, tueste = ? WHERE codigo = ?";
    private static final String SQL_UPDATE_MOLIDO =
            "UPDATE pedido_molido SET bolsas = ?, molienda = ? WHERE codigo = ?";
    private static final String SQL_UPDATE_CAPSULAS =
            "UPDATE pedido_capsulas SET cajas = ?, compatibilidad = ? WHERE codigo = ?";

    private static final String SQL_DELETE =
            "DELETE FROM pedido WHERE codigo = ?";

    @Override
    public boolean create(Pedido pedido) throws SQLException {
        Connection c = Conexion.conectar();
        try (PreparedStatement ps = c.prepareStatement(SQL_INSERT_PEDIDO)) {
            ps.setString(1, pedido.getCodigo());
            ps.setString(2, pedido.getTipo());
            ps.setString(3, pedido.getVariedad());
            ps.setString(4, pedido.getOrigen());
            ps.setInt(5, pedido.getIntensidad());
            ps.setString(6, pedido.getEstado());
            ps.setString(7, pedido.getCliente().getRut());
            int filasPedido = ps.executeUpdate();
            int filasDetalle = this.insertarDetalle(c, pedido);
            return filasPedido == 1 && filasDetalle == 1;
        } finally {
            Conexion.cerrar(c);
        }
    }

    private int insertarDetalle(Connection c, Pedido pedido) throws SQLException {
        if (pedido instanceof PedidoGrano) {
            PedidoGrano grano = (PedidoGrano) pedido;
            try (PreparedStatement ps = c.prepareStatement(SQL_INSERT_GRANO)) {
                ps.setString(1, grano.getCodigo());
                ps.setInt(2, grano.getGramos());
                ps.setString(3, grano.getTueste());
                return ps.executeUpdate();
            }
        } else if (pedido instanceof PedidoMolido) {
            PedidoMolido molido = (PedidoMolido) pedido;
            try (PreparedStatement ps = c.prepareStatement(SQL_INSERT_MOLIDO)) {
                ps.setString(1, molido.getCodigo());
                ps.setInt(2, molido.getBolsas());
                ps.setString(3, molido.getMolienda());
                return ps.executeUpdate();
            }
        } else {
            PedidoCapsulas capsulas = (PedidoCapsulas) pedido;
            try (PreparedStatement ps = c.prepareStatement(SQL_INSERT_CAPSULAS)) {
                ps.setString(1, capsulas.getCodigo());
                ps.setInt(2, capsulas.getCajas());
                ps.setString(3, capsulas.getCompatibilidad());
                return ps.executeUpdate();
            }
        }
    }

    @Override
    public ArrayList<Pedido> read() throws SQLException {
        ArrayList<Pedido> pedidos = new ArrayList<>();
        Connection c = Conexion.conectar();
        try (PreparedStatement ps = c.prepareStatement(SQL_SELECT);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono"),
                        rs.getString("correo"));

                String codigo = rs.getString("codigo");
                String tipo= rs.getString("tipo");
                String variedad = rs.getString("variedad");
                String origen = rs.getString("origen");
                int intensidad = rs.getInt("intensidad");
                String estado = rs.getString("estado");

                Pedido pedido;
                if (tipo.equals("Grano")) {
                    pedido = new PedidoGrano(codigo, variedad, origen, intensidad, estado, cliente,
                            rs.getInt("gramos"), rs.getString("tueste"));
                } else if (tipo.equals("Molido")) {
                    pedido = new PedidoMolido(codigo, variedad, origen, intensidad, estado, cliente,
                            rs.getInt("bolsas"), rs.getString("molienda"));
                } else {
                    pedido = new PedidoCapsulas(codigo, variedad, origen, intensidad, estado, cliente,
                            rs.getInt("cajas"), rs.getString("compatibilidad"));
                }
                pedidos.add(pedido);
            }
        } finally {
            Conexion.cerrar(c);
        }
        return pedidos;
    }

    @Override
    public boolean update(Pedido pedido) throws SQLException {
        Connection c = Conexion.conectar();
        try (PreparedStatement ps = c.prepareStatement(SQL_UPDATE_PEDIDO)) {
            ps.setString(1, pedido.getVariedad());
            ps.setString(2, pedido.getOrigen());
            ps.setInt(3, pedido.getIntensidad());
            ps.setString(4, pedido.getEstado());
            ps.setString(5, pedido.getCliente().getRut());
            ps.setString(6, pedido.getCodigo());
            int filasPedido = ps.executeUpdate();
            int filasDetalle = this.actualiarDetalle(c, pedido);
            return filasPedido == 1 && filasDetalle ==1;
        } finally {
            Conexion.cerrar(c);
        }
    }

    private int actualiarDetalle(Connection c, Pedido pedido) throws SQLException {
        if (pedido instanceof PedidoGrano) {
            PedidoGrano grano = (PedidoGrano) pedido;
            try (PreparedStatement ps = c.prepareStatement(SQL_UPDATE_GRANO)) {
                ps.setInt(1, grano.getGramos());
                ps.setString(2, grano.getTueste());
                ps.setString(3, grano.getCodigo());
                return ps.executeUpdate();
            }
        } else if (pedido instanceof PedidoMolido) {
            PedidoMolido molido = (PedidoMolido) pedido;
            try (PreparedStatement ps = c.prepareStatement(SQL_UPDATE_MOLIDO)) {
                ps.setInt(1, molido.getBolsas());
                ps.setString(2, molido.getMolienda());
                ps.setString(3, molido.getCodigo());
                return ps.executeUpdate();
            }
        } else {
            PedidoCapsulas capsulas = (PedidoCapsulas) pedido;
            try (PreparedStatement ps = c.prepareStatement(SQL_UPDATE_CAPSULAS)) {
                ps.setInt(1, capsulas.getCajas());
                ps.setString(2, capsulas.getCompatibilidad());
                ps.setString(3, capsulas.getCodigo());
                return ps.executeUpdate();
            }
        }
    }

    @Override
    public boolean delete(Pedido pedido) throws SQLException {
        Connection c = Conexion.conectar();
        try (PreparedStatement ps = c.prepareStatement(SQL_DELETE)) {
            ps.setString(1, pedido.getCodigo());
            int filas = ps.executeUpdate();
            return filas == 1;
        } finally {
            Conexion.cerrar(c);
        }
    }
}
