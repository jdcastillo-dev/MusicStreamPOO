package cr.ac.ucenfotec.dl;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CalificacionDAOImpl implements CalificacionDAO {

    @Override
    public void guardar(int idUsuario, int idCancion, BigDecimal puntuacion)
            throws SQLException {
        String bloquearCancion = "SELECT id_cancion FROM canciones WHERE id_cancion = ? FOR UPDATE";
        String comprobarCompra = "SELECT 1 FROM compras WHERE id_usuario = ? AND id_cancion = ?";
        String guardarPuntuacion = """
                INSERT INTO calificaciones (id_usuario, id_cancion, puntuacion, fecha_calificacion)
                VALUES (?, ?, ?, CURRENT_DATE)
                ON DUPLICATE KEY UPDATE puntuacion = ?, fecha_calificacion = CURRENT_DATE
                """;
        String actualizarPromedio = """
                UPDATE canciones
                SET calificacion = (
                    SELECT ROUND(AVG(puntuacion), 1) FROM calificaciones WHERE id_cancion = ?
                )
                WHERE id_cancion = ?
                """;

        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try {
                try (PreparedStatement consulta = conexion.prepareStatement(bloquearCancion)) {
                    consulta.setInt(1, idCancion);
                    try (ResultSet resultado = consulta.executeQuery()) {
                        if (!resultado.next()) {
                            throw new IllegalArgumentException("Cancion no encontrada.");
                        }
                    }
                }
                try (PreparedStatement consulta = conexion.prepareStatement(comprobarCompra)) {
                    consulta.setInt(1, idUsuario);
                    consulta.setInt(2, idCancion);
                    try (ResultSet resultado = consulta.executeQuery()) {
                        if (!resultado.next()) {
                            throw new IllegalArgumentException("Primero debes comprar la cancion.");
                        }
                    }
                }
                try (PreparedStatement guardar = conexion.prepareStatement(guardarPuntuacion);
                     PreparedStatement actualizar = conexion.prepareStatement(actualizarPromedio)) {
                    guardar.setInt(1, idUsuario);
                    guardar.setInt(2, idCancion);
                    guardar.setBigDecimal(3, puntuacion);
                    guardar.setBigDecimal(4, puntuacion);
                    guardar.executeUpdate();

                    actualizar.setInt(1, idCancion);
                    actualizar.setInt(2, idCancion);
                    actualizar.executeUpdate();
                }
                conexion.commit();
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
