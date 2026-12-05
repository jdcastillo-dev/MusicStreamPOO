package cr.ac.ucenfotec.dl;

import java.sql.Connection;
import java.sql.SQLException;

public class PruebaConexion {

    public static void main(String[] args) {

        try (Connection conexion = ConexionBD.obtenerConexion()) {

            System.out.println("Conexion exitosa a MySQL");

        } catch (SQLException e) {

            System.out.println("Error de conexion: " + e.getMessage());
        }
    }
}