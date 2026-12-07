package cr.ac.ucenfotec.dl;

import cr.ac.ucenfotec.bl.entities.Usuario;
import cr.ac.ucenfotec.bl.entities.Administrador;
import cr.ac.ucenfotec.bl.entities.UsuarioFinal;
import cr.ac.ucenfotec.utils.SeguridadContrasenia;
import java.math.BigDecimal;

import java.sql.*;
import java.util.ArrayList;

public class UsuarioDAOImpl implements UsuarioDAO {

    // Registrar usuario
    @Override
    public void registrar(Usuario usuario) throws SQLException {

        String sql = "INSERT INTO usuarios " +
                "(correo_electronico, nombre_usuario, contrasenia, " +
                "tipo_usuario, nombre_completo, fecha_nacimiento, " +
                "nacionalidad, cedula, avatar, saldo) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        if (usuario.getContrasenia() == null) {
            throw new IllegalArgumentException(
                    "El usuario debe tener una contrasenia.");
        }

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, usuario.getCorreoElectronico());
            statement.setString(2, usuario.getNombreUsuario());

            statement.setString(3,
                    SeguridadContrasenia.generarHash(
                            usuario.getContrasenia()));

            if (usuario instanceof Administrador) {

                statement.setString(4, "ADMINISTRADOR");
                statement.setNull(5, Types.VARCHAR);
                statement.setNull(6, Types.DATE);
                statement.setNull(7, Types.VARCHAR);
                statement.setNull(8, Types.VARCHAR);
                statement.setString(9, "default.png");
                statement.setDouble(10, 0.00);

            } else if (usuario instanceof UsuarioFinal) {

                UsuarioFinal usuarioFinal = (UsuarioFinal) usuario;

                statement.setString(4, "USUARIO_FINAL");
                statement.setString(5, usuarioFinal.getNombreCompleto());
                statement.setDate(6,
                        Date.valueOf(usuarioFinal.getFechaNacimiento()));
                statement.setString(7, usuarioFinal.getNacionalidad());
                statement.setString(8, usuarioFinal.getCedula());
                statement.setString(9, usuarioFinal.getAvatar());
                statement.setDouble(10, usuarioFinal.getSaldo());

            } else {
                throw new IllegalArgumentException(
                        "Tipo de usuario no valido.");
            }

            statement.executeUpdate();

            // Recuperar el ID generado por la base de datos
            try (ResultSet resultado = statement.getGeneratedKeys()) {

                if (resultado.next()) {
                    usuario.setIdUsuario(resultado.getInt(1));
                } else {
                    throw new SQLException(
                            "No se pudo obtener el ID del usuario.");
                }
            }
        }
    }

    // Buscar por nombre de usuario
    @Override
    public Usuario buscarPorNombreUsuario(String nombreUsuario)
            throws SQLException {

        String sql = "SELECT * FROM usuarios WHERE nombre_usuario = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setString(1, nombreUsuario);

            try (ResultSet resultado = statement.executeQuery()) {

                if (resultado.next()) {
                    return construirUsuario(resultado);
                }
            }
        }

        return null;
    }

    // Buscar por correo electronico
    @Override
    public Usuario buscarPorCorreo(String correoElectronico)
            throws SQLException {

        String sql = "SELECT * FROM usuarios WHERE correo_electronico = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setString(1, correoElectronico);

            try (ResultSet resultado = statement.executeQuery()) {

                if (resultado.next()) {
                    return construirUsuario(resultado);
                }
            }
        }

        return null;
    }

    // Verificar si existe un administrador
    @Override
    public boolean existeAdministrador() throws SQLException {

        String sql = "SELECT COUNT(*) FROM usuarios " +
                "WHERE tipo_usuario = 'ADMINISTRADOR'";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(sql);
             ResultSet resultado = statement.executeQuery()) {

            return resultado.next() && resultado.getInt(1) > 0;
        }
    }

    // Autenticar usuario
    @Override
    public boolean autenticar(String nombreUsuario, String contrasenia)
            throws SQLException {

        String sql = "SELECT contrasenia FROM usuarios " +
                "WHERE nombre_usuario = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setString(1, nombreUsuario);

            try (ResultSet resultado = statement.executeQuery()) {

                if (resultado.next()) {

                    String hashGuardado =
                            resultado.getString("contrasenia");

                    return SeguridadContrasenia.verificarContrasenia(
                            contrasenia, hashGuardado);
                }
            }
        }

        return false;
    }

    // Actualizar contrasenia
    @Override
    public void actualizarContrasenia(String nombreUsuario,
                                      String nuevaContrasenia)
            throws SQLException {

        String sql = "UPDATE usuarios SET contrasenia = ? " +
                "WHERE nombre_usuario = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setString(1,
                    SeguridadContrasenia.generarHash(nuevaContrasenia));

            statement.setString(2, nombreUsuario);

            if (statement.executeUpdate() == 0) {
                throw new SQLException("Usuario no encontrado.");
            }
        }
    }

    // Listar usuarios registrados
    @Override
    public ArrayList<Usuario> listarUsuarios() throws SQLException {

        ArrayList<Usuario> usuarios = new ArrayList<>();

        String sql = "SELECT * FROM usuarios";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(sql);
             ResultSet resultado = statement.executeQuery()) {

            while (resultado.next()) {
                usuarios.add(construirUsuario(resultado));
            }
        }

        return usuarios;
    }

    // Construir un usuario a partir de la base de datos
    private Usuario construirUsuario(ResultSet resultado)
            throws SQLException {

        String tipoUsuario = resultado.getString("tipo_usuario");

        Usuario usuario;

        if ("ADMINISTRADOR".equals(tipoUsuario)) {

            usuario = new Administrador(
                    resultado.getString("correo_electronico"),
                    resultado.getString("nombre_usuario")
            );

        } else if ("USUARIO_FINAL".equals(tipoUsuario)) {

            usuario = new UsuarioFinal(
                    resultado.getString("correo_electronico"),
                    resultado.getString("nombre_usuario"),
                    resultado.getString("nombre_completo"),
                    resultado.getDate("fecha_nacimiento").toLocalDate(),
                    resultado.getString("nacionalidad"),
                    resultado.getString("cedula"),
                    resultado.getString("avatar"),
                    resultado.getDouble("saldo")
            );

        } else {

            throw new SQLException("Tipo de usuario desconocido.");
        }

        // Asignar el ID recuperado de la base de datos
        usuario.setIdUsuario(resultado.getInt("id_usuario"));

        return usuario;
    }

    // Verificar si existe una cedula registrada
    @Override
    public boolean existeCedula(String cedula) throws SQLException {

        String sql = "SELECT COUNT(*) FROM usuarios WHERE cedula = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setString(1, cedula);

            try (ResultSet resultado = statement.executeQuery()) {

                return resultado.next() && resultado.getInt(1) > 0;
            }
        }
    }
    // Sumar la recarga y devolver el saldo actualizado
    @Override
    public BigDecimal recargarSaldo(int idUsuario, BigDecimal monto)
            throws SQLException {
        String sqlActualizar = "UPDATE usuarios SET saldo = saldo + ? "
                + "WHERE id_usuario = ? AND tipo_usuario = 'USUARIO_FINAL' "
                + "AND saldo + ? <= 99999999.99";

        String sqlConsultar = "SELECT saldo FROM usuarios WHERE id_usuario = ?";

        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);

            try (PreparedStatement actualizar = conexion.prepareStatement(sqlActualizar);
                 PreparedStatement consultar = conexion.prepareStatement(sqlConsultar)) {

                actualizar.setBigDecimal(1, monto);
                actualizar.setInt(2, idUsuario);
                actualizar.setBigDecimal(3, monto);

                if (actualizar.executeUpdate() != 1) {
                    throw new IllegalArgumentException(
                            "No se pudo recargar. Verifica el usuario y el monto.");
                }

                consultar.setInt(1, idUsuario);
                BigDecimal nuevoSaldo;

                try (ResultSet resultado = consultar.executeQuery()) {
                    if (!resultado.next()) {
                        throw new SQLException("No se encontro el saldo actualizado.");
                    }
                    nuevoSaldo = resultado.getBigDecimal("saldo");
                }

                conexion.commit();
                return nuevoSaldo;
            } catch (SQLException | RuntimeException error) {
                try {
                    conexion.rollback();
                } catch (SQLException errorRollback) {
                    error.addSuppressed(errorRollback);
                }
                throw error;
            }
        }
    }
}