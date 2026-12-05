package cr.ac.ucenfotec.dl;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.io.FileInputStream;
import java.io.IOException;

public class ConexionBD {

    public static Connection obtenerConexion() throws SQLException {

        Properties propiedades = new Properties();

        try (FileInputStream archivo =
                     new FileInputStream("db.properties")) {

            propiedades.load(archivo);

        } catch (IOException e) {
            throw new SQLException(
                    "Error al cargar la configuracion de la base de datos", e);
        }

        String url = propiedades.getProperty("db.url");
        String usuario = propiedades.getProperty("db.usuario");
        String contrasenia = propiedades.getProperty("db.contrasenia");

        return DriverManager.getConnection(url, usuario, contrasenia);
    }
}
