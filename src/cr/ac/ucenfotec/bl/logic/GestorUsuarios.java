package cr.ac.ucenfotec.bl.logic;

import cr.ac.ucenfotec.bl.entities.Administrador;
import cr.ac.ucenfotec.bl.entities.Usuario;
import cr.ac.ucenfotec.bl.entities.UsuarioFinal;
import cr.ac.ucenfotec.bl.exceptions.*;
import cr.ac.ucenfotec.dl.UsuarioDAO;
import cr.ac.ucenfotec.dl.UsuarioDAOImpl;
import cr.ac.ucenfotec.dl.CompraDAO;
import cr.ac.ucenfotec.bl.entities.Cancion;
import java.math.BigDecimal;

import java.sql.SQLException;
import java.util.ArrayList;

public class GestorUsuarios {

    private final UsuarioDAO usuarioDAO;
    private final CompraDAO compraDAO = new CompraDAO();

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

    // Registrar la compra y actualizar el saldo de la sesion
    public void comprarCancion(UsuarioFinal usuario, int idCancion)
            throws SQLException {
        usuario.setSaldo(
                compraDAO.comprar(usuario.getIdUsuario(), idCancion).doubleValue()
        );
    }

    public ArrayList<Cancion> listarCompras(UsuarioFinal usuario)
            throws SQLException {
        return compraDAO.listarCompras(usuario.getIdUsuario());
    }

    // Validar el monto y actualizar el saldo de la sesion
    public void recargarSaldo(UsuarioFinal usuario, BigDecimal monto)
            throws SQLException {
        if (monto.signum() <= 0 || monto.scale() > 2) {
            throw new IllegalArgumentException(
                    "La recarga debe ser mayor que cero y tener hasta dos decimales.");
        }

        BigDecimal nuevoSaldo = usuarioDAO.recargarSaldo(usuario.getIdUsuario(), monto);
        usuario.setSaldo(nuevoSaldo.doubleValue());
    }

    // Listar usuarios registrados
    public ArrayList<Usuario> listarUsuarios()
            throws SQLException {

        return usuarioDAO.listarUsuarios();
    }
}
