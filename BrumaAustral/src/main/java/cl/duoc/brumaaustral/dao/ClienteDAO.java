package cl.duoc.brumaaustral.dao;

import cl.duoc.brumaaustral.config.Conexion;
import cl.duoc.brumaaustral.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class ClienteDAO implements ICrudable<Cliente> {
    private static final String SQL_INSERT =
            "INSERT INTO cliente(rut, nombre_completo, telefono, correo) VALUES(?, ?, ?, ?)";
    private static final String SQL_SELECT =
            "SELECT rut, nombre_completo, telefono, correo FROM cliente ORDER BY nombre_completo";
    private static final String SQL_UPDATE =
            "UPDATE cliente SET nombre_completo = ?, telefono = ?, correo = ? WHERE rut = ?";
    private static final String SQL_DELETE =
            "DELETE FROM cliente WHERE rut = ?";

    @Override
    public boolean create(Cliente cliente) throws SQLException {
        Connection c = Conexion.conectar();
        try (PreparedStatement ps = c.prepareStatement(SQL_INSERT)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getTelefono());
            ps.setString(4, cliente.getCorreo());
            int filas = ps.executeUpdate();
            return filas == 1;
        } finally {
            Conexion.cerrar(c);
        }
    }

    @Override
    public ArrayList<Cliente> read() throws SQLException {
        ArrayList<Cliente> clientes = new ArrayList<>();
        Connection c = Conexion.conectar();
        try (PreparedStatement ps = c.prepareStatement(SQL_SELECT);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono"),
                        rs.getString("correo"));
                clientes.add(cliente);
            }
        } finally {
            Conexion.cerrar(c);
        }
        return clientes;
    }

    @Override
    public boolean update(Cliente cliente) throws SQLException {
        Connection c = Conexion.conectar();
        try (PreparedStatement ps = c.prepareStatement(SQL_UPDATE)) {
            ps.setString(1, cliente.getNombreCompleto());
            ps.setString(2, cliente.getTelefono());
            ps.setString(3, cliente.getCorreo());
            ps.setString(4, cliente.getRut());
            int filas = ps.executeUpdate();
            return filas == 1;
        } finally {
            Conexion.cerrar(c);
        }
    }

    @Override
    public boolean delete(Cliente cliente) throws SQLException {
        Connection c = Conexion.conectar();
        try (PreparedStatement ps = c.prepareStatement(SQL_DELETE)) {
            ps.setString(1, cliente.getRut());
            int filas = ps.executeUpdate();
            return filas == 1;
        } finally {
            Conexion.cerrar(c);
        }
    }
}
