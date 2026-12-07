package cr.ac.ucenfotec.dl;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import cr.ac.ucenfotec.bl.entities.Cancion;
import java.util.ArrayList;

public class CompraDAO {

    // Consultar si el usuario ya compro la cancion
    public boolean existeCompra(int idUsuario, int idCancion)
            throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            return existeCompra(conexion, idUsuario, idCancion);
        }
    }

    private boolean existeCompra(Connection conexion, int idUsuario, int idCancion)
            throws SQLException {
        String sql = "SELECT 1 FROM compras "
                + "WHERE id_usuario = ? AND id_cancion = ?";

        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setInt(1, idUsuario);
            consulta.setInt(2, idCancion);

            try (ResultSet resultado = consulta.executeQuery()) {
                return resultado.next();
            }
        }
    }

    // Registrar la compra y devolver el nuevo saldo
    public BigDecimal comprar(int idUsuario, int idCancion) throws SQLException {
        String sqlSaldo = "SELECT saldo FROM usuarios "
                + "WHERE id_usuario = ? AND tipo_usuario = 'USUARIO_FINAL' FOR UPDATE";

        String sqlPrecio = "SELECT c.precio FROM canciones c "
                + "JOIN catalogo_canciones cc ON cc.id_cancion = c.id_cancion "
                + "WHERE c.id_cancion = ? "
                + "AND cc.id_catalogo = (SELECT MIN(id_catalogo) FROM catalogos) "
                + "FOR SHARE";

        String sqlCompra = "INSERT INTO compras (id_usuario, id_cancion, precio_compra) "
                + "VALUES (?, ?, ?)";

        String sqlActualizarSaldo = "UPDATE usuarios SET saldo = ? WHERE id_usuario = ?";

        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);

            try {
                BigDecimal saldo = consultarImporte(conexion, sqlSaldo, idUsuario);
                if (saldo == null) {
                    throw new IllegalArgumentException("Usuario final no encontrado.");
                }

                if (existeCompra(conexion, idUsuario, idCancion)) {
                    throw new IllegalArgumentException("Ya compraste esta cancion.");
                }

                BigDecimal precio = consultarImporte(conexion, sqlPrecio, idCancion);
                if (precio == null) {
                    throw new IllegalArgumentException("La cancion no esta en el catalogo.");
                }

                if (saldo.compareTo(precio) < 0) {
                    throw new IllegalArgumentException("Saldo insuficiente.");
                }

                BigDecimal nuevoSaldo = saldo.subtract(precio);

                try (PreparedStatement compra = conexion.prepareStatement(sqlCompra);
                     PreparedStatement actualizarSaldo =
                             conexion.prepareStatement(sqlActualizarSaldo)) {

                    compra.setInt(1, idUsuario);
                    compra.setInt(2, idCancion);
                    compra.setBigDecimal(3, precio);
                    compra.executeUpdate();

                    actualizarSaldo.setBigDecimal(1, nuevoSaldo);
                    actualizarSaldo.setInt(2, idUsuario);
                    actualizarSaldo.executeUpdate();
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

    // Consultar las canciones compradas por un usuario
    public ArrayList<Cancion> listarCompras(int idUsuario) throws SQLException {
        String sql = "SELECT c.* FROM canciones c "
                + "JOIN compras co ON co.id_cancion = c.id_cancion "
                + "WHERE co.id_usuario = ? "
                + "ORDER BY c.nombre, c.id_cancion";

        CancionDAOImpl cancionDAO = new CancionDAOImpl();
        return cancionDAO.consultarCanciones(sql, idUsuario);
    }

    // Leer un saldo o un precio de la base de datos
    private BigDecimal consultarImporte(Connection conexion, String sql, int id)
            throws SQLException {
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setInt(1, id);

            try (ResultSet resultado = consulta.executeQuery()) {
                if (resultado.next()) {
                    return resultado.getBigDecimal(1);
                }
                return null;
            }
        }
    }
}