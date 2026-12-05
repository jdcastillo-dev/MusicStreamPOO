package cr.ac.ucenfotec.bl.logic;

import cr.ac.ucenfotec.bl.entities.Administrador;
import cr.ac.ucenfotec.bl.entities.Usuario;
import cr.ac.ucenfotec.bl.entities.UsuarioFinal;
import cr.ac.ucenfotec.bl.exceptions.*;
import cr.ac.ucenfotec.dl.UsuarioDAO;
import cr.ac.ucenfotec.dl.UsuarioDAOImpl;

import java.sql.SQLException;
import java.util.ArrayList;

public class GestorUsuarios {

    private final UsuarioDAO usuarioDAO;

    // Constructor
    public GestorUsuarios() {
        this.usuarioDAO = new UsuarioDAOImpl();
    }

    // Verificar si existe un administrador
    public boolean existeAdministrador() throws SQLException {
        return usuarioDAO.existeAdministrador();
    }

    // Registrar administrador
    public void registrarAdministrador(
            Administrador administrador,
            String confirmacion) throws SQLException {

        if (usuarioDAO.existeAdministrador()) {
            throw new UsuarioDuplicadoException(
                    "Ya existe un administrador registrado.");
        }

        validarDatosRegistro(administrador, confirmacion);

        usuarioDAO.registrar(administrador);
    }

    // Registrar usuario final
    public void registrarUsuarioFinal(
            UsuarioFinal usuario,
            String confirmacion) throws SQLException {

        if (!usuarioDAO.existeAdministrador()) {
            throw new IllegalStateException(
                    "Primero debe registrarse un administrador.");
        }

        validarDatosRegistro(usuario, confirmacion);

        if (usuarioDAO.existeCedula(usuario.getCedula())) {
            throw new UsuarioDuplicadoException(
                    "La cedula ya esta registrada.");
        }

        usuarioDAO.registrar(usuario);
    }

    // Validar datos del registro
    private void validarDatosRegistro(
            Usuario usuario,
            String confirmacion) throws SQLException {

        if (usuario.getContrasenia() == null ||
                !usuario.getContrasenia().equals(confirmacion)) {

            throw new ContraseniaInvalidaException(
                    "Las contrasenias no coinciden.");
        }

        if (usuarioDAO.buscarPorNombreUsuario(
                usuario.getNombreUsuario()) != null) {

            throw new UsuarioDuplicadoException(
                    "El nombre de usuario ya esta registrado.");
        }

        if (usuarioDAO.buscarPorCorreo(
                usuario.getCorreoElectronico()) != null) {

            throw new UsuarioDuplicadoException(
                    "El correo electronico ya esta registrado.");
        }
    }

    // Iniciar sesion
    public Usuario iniciarSesion(
            String nombreUsuario,
            String contrasenia) throws SQLException {

        if (!usuarioDAO.existeAdministrador()) {
            throw new IllegalStateException(
                    "Primero debe registrarse un administrador.");
        }

        if (!usuarioDAO.autenticar(nombreUsuario, contrasenia)) {
            throw new CredencialesInvalidasException(
                    "Usuario o contrasenia incorrectos.");
        }

        Usuario usuario =
                usuarioDAO.buscarPorNombreUsuario(nombreUsuario);

        if (usuario == null) {
            throw new UsuarioNoEncontradoException(
                    "Usuario no encontrado.");
        }

        return usuario;
    }

    // Cambiar contrasenia
    public void cambiarContrasenia(
            String nombreUsuario,
            String contraseniaActual,
            String nuevaContrasenia,
            String confirmacion) throws SQLException {

        Usuario usuario =
                usuarioDAO.buscarPorNombreUsuario(nombreUsuario);

        if (usuario == null) {
            throw new UsuarioNoEncontradoException(
                    "Usuario no encontrado.");
        }

        if (!usuarioDAO.autenticar(
                nombreUsuario, contraseniaActual)) {

            throw new CredencialesInvalidasException(
                    "La contrasenia actual es incorrecta.");
        }

        if (nuevaContrasenia == null ||
                !nuevaContrasenia.equals(confirmacion)) {

            throw new ContraseniaInvalidaException(
                    "Las nuevas contrasenias no coinciden.");
        }

        if (nuevaContrasenia.equals(contraseniaActual)) {

            throw new ContraseniaInvalidaException(
                    "La nueva contrasenia debe ser diferente.");
        }

        try {
            usuario.setContrasenia(nuevaContrasenia);

        } catch (IllegalArgumentException e) {
            throw new ContraseniaInvalidaException(
                    e.getMessage());
        }

        usuarioDAO.actualizarContrasenia(
                nombreUsuario, nuevaContrasenia);
    }

    // Listar usuarios registrados
    public ArrayList<Usuario> listarUsuarios()
            throws SQLException {

        return usuarioDAO.listarUsuarios();
    }
}
