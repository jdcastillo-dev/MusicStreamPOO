package cr.ac.ucenfotec.bl.logic;

import cr.ac.ucenfotec.bl.entities.Usuario;
import cr.ac.ucenfotec.bl.entities.UsuarioFinal;
import cr.ac.ucenfotec.bl.exceptions.UsuarioDuplicadoException;

import java.time.LocalDate;
import java.sql.SQLException;

public class PruebaGestorUsuarios {

    public static void main(String[] args) {

        GestorUsuarios gestor = new GestorUsuarios();

        try {

            // Crear usuario final de prueba
            UsuarioFinal usuario = new UsuarioFinal(
                    "prueba@musicstream.com",
                    "usuarioPrueba",
                    "Musica123*",
                    "Usuario de Prueba",
                    LocalDate.of(2000, 5, 15),
                    "Costa Rica",
                    "999999999",
                    null
            );

            // Registrar usuario
            gestor.registrarUsuarioFinal(usuario, "Musica123*");

            System.out.println("Usuario registrado correctamente.");

            // Iniciar sesion
            Usuario usuarioAutenticado = gestor.iniciarSesion(
                    "usuarioPrueba", "Musica123*");

            System.out.println("Inicio de sesion exitoso.");
            System.out.println(usuarioAutenticado);

            // Cambiar contrasenia
            gestor.cambiarContrasenia(
                    "usuarioPrueba",
                    "Musica123*",
                    "Nueva123*",
                    "Nueva123*"
            );

            System.out.println("Contrasenia actualizada correctamente.");

            // Iniciar sesion con la nueva contrasenia
            gestor.iniciarSesion("usuarioPrueba", "Nueva123*");

            System.out.println("Inicio de sesion con nueva contrasenia exitoso.");

            // Probar registro duplicado
            try {

                gestor.registrarUsuarioFinal(usuario, "Musica123*");

            } catch (UsuarioDuplicadoException e) {

                System.out.println("Duplicado rechazado: " + e.getMessage());
            }

        } catch (SQLException | RuntimeException e) {

            System.out.println("Error: " + e.getMessage());
        }
    }
}
