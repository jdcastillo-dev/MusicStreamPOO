package cr.ac.ucenfotec.dl;

import cr.ac.ucenfotec.bl.entities.Administrador;
import cr.ac.ucenfotec.bl.entities.Usuario;

import java.sql.SQLException;

public class PruebaUsuarioDAO {

    public static void main(String[] args) {

        UsuarioDAO usuarioDAO = new UsuarioDAOImpl();

        try {

            // Registrar administrador de prueba
            if (!usuarioDAO.existeAdministrador()) {

                Administrador administrador = new Administrador(
                        "admin@musicstream.com",
                        "admin",
                        "Admin123*"
                );

                usuarioDAO.registrar(administrador);

                System.out.println("Administrador registrado correctamente.");

            } else {
                System.out.println("Ya existe un administrador.");
            }

            // Buscar administrador
            Usuario usuario =
                    usuarioDAO.buscarPorNombreUsuario("admin");

            System.out.println("Usuario encontrado: " + usuario);

            // Probar credenciales correctas
            System.out.println("Contrasenia correcta: " +
                    usuarioDAO.autenticar("admin", "Admin123*"));

            // Probar credenciales incorrectas
            System.out.println("Contrasenia incorrecta: " +
                    usuarioDAO.autenticar("admin", "Incorrecta123*"));

        } catch (SQLException e) {

            System.out.println("Error: " + e.getMessage());
        }
    }
}