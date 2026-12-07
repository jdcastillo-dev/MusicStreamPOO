package cr.ac.ucenfotec.tl;

import cr.ac.ucenfotec.bl.entities.Administrador;
import cr.ac.ucenfotec.bl.entities.Usuario;
import cr.ac.ucenfotec.bl.entities.UsuarioFinal;
import cr.ac.ucenfotec.bl.logic.GestorUsuarios;
import cr.ac.ucenfotec.bl.entities.Cancion;
import java.math.BigDecimal;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

public class ControladorUsuarios {

    private final GestorUsuarios gestorUsuarios;

    // Constructor
    public ControladorUsuarios() {
        this.gestorUsuarios = new GestorUsuarios();
    }

    // Verificar si existe un administrador
    public boolean existeAdministrador() throws SQLException {

        return gestorUsuarios.existeAdministrador();
    }

    // Registrar administrador
    public void registrarAdministrador(
            String correoElectronico,
            String nombreUsuario,
            String contrasenia,
            String confirmacion) throws SQLException {

        Administrador administrador = new Administrador(
                correoElectronico,
                nombreUsuario,
                contrasenia
        );

        gestorUsuarios.registrarAdministrador(
                administrador, confirmacion);
    }

    // Registrar usuario final
    public void registrarUsuarioFinal(
            String correoElectronico,
            String nombreUsuario,
            String contrasenia,
            String confirmacion,
            String nombreCompleto,
            LocalDate fechaNacimiento,
            String nacionalidad,
            String cedula,
            String avatar) throws SQLException {

        UsuarioFinal usuario = new UsuarioFinal(
                correoElectronico,
                nombreUsuario,
                contrasenia,
                nombreCompleto,
                fechaNacimiento,
                nacionalidad,
                cedula,
                avatar
        );

        gestorUsuarios.registrarUsuarioFinal(
                usuario, confirmacion);
    }

    // Iniciar sesion
    public Usuario iniciarSesion(
            String nombreUsuario,
            String contrasenia) throws SQLException {

        return gestorUsuarios.iniciarSesion(
                nombreUsuario, contrasenia);
    }

    // Cambiar contrasenia
    public void cambiarContrasenia(
            String nombreUsuario,
            String contraseniaActual,
            String nuevaContrasenia,
            String confirmacion) throws SQLException {

        gestorUsuarios.cambiarContrasenia(
                nombreUsuario,
                contraseniaActual,
                nuevaContrasenia,
                confirmacion
        );
    }

    // Enviar la solicitud de compra al gestor
    public void comprarCancion(UsuarioFinal usuario, int idCancion)
            throws SQLException {
        gestorUsuarios.comprarCancion(usuario, idCancion);
    }

    public ArrayList<Cancion> listarCompras(UsuarioFinal usuario)
            throws SQLException {
        return gestorUsuarios.listarCompras(usuario);
    }

    public void recargarSaldo(UsuarioFinal usuario, BigDecimal monto)
            throws SQLException {
        gestorUsuarios.recargarSaldo(usuario, monto);
    }

    // Listar usuarios
    public ArrayList<Usuario> listarUsuarios()
            throws SQLException {

        return gestorUsuarios.listarUsuarios();
    }
}