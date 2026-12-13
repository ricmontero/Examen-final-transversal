package cl.duoc.brumaaustral.config;

import java.sql.Connection;
import java.sql.SQLException;

public class TestConexion {
    public static void main(String[] args) {
        Connection conexion = null;
        try {
            conexion = Conexion.conectar();
            System.out.println("Conexion exitosa a MySQL");
            System.out.println("Base de datos: " + conexion.getCatalog());
        } catch (SQLException e) {
            System.err.println("No se pudo conectar a MySql: " + e.getMessage());
        } finally {
            Conexion.cerrar(conexion);
        }
    }
}
