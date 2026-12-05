package cr.ac.ucenfotec.dl;

import cr.ac.ucenfotec.bl.entities.Cancion;

import java.sql.*;
import java.util.ArrayList;

public class CatalogoDAOImpl implements CatalogoDAO {

    private final CancionDAO cancionDAO = new CancionDAOImpl();

    // Obtener el catalogo general
    @Override
    public int obtenerIdCatalogo() throws SQLException {

        String sql = "SELECT id_catalogo FROM catalogos " +
                "ORDER BY id_catalogo LIMIT 1";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(sql);
             ResultSet resultado = statement.executeQuery()) {

            if (resultado.next()) {
                return resultado.getInt("id_catalogo");
            }
        }

        return crearCatalogo();
    }

    // Crear el catalogo si no existe
    private int crearCatalogo() throws SQLException {

        String sql = "INSERT INTO catalogos (nombre) VALUES (?)";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, "Catalogo Musical General");

            statement.executeUpdate();

            try (ResultSet resultado = statement.getGeneratedKeys()) {

                if (resultado.next()) {
                    return resultado.getInt(1);
                }
            }
        }

        throw new SQLException("No se pudo crear el catalogo.");
    }

    // Registrar cancion mediante una transaccion
    @Override
    public void registrarCancion(Cancion cancion) throws SQLException {

        int idCatalogo = obtenerIdCatalogo();

        if (cancion.getRutaAudio() == null
                || cancion.getRutaAudio().isBlank()) {

            throw new IllegalArgumentException(
                    "La ruta del audio es obligatoria.");
        }

        String sqlCancion = "INSERT INTO canciones " +
                "(nombre, genero, id_artista, id_compositor, " +
                "fecha_lanzamiento, id_album, caratula, " +
                "calificacion, precio, ruta_audio) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        String sqlCatalogo = "INSERT INTO catalogo_canciones " +
                "(id_catalogo, id_cancion) VALUES (?, ?)";

        try (Connection conexion = ConexionBD.obtenerConexion()) {

            conexion.setAutoCommit(false);

            int idCancion;

            try (PreparedStatement statementCancion =
                         conexion.prepareStatement(
                                 sqlCancion,
                                 Statement.RETURN_GENERATED_KEYS);

                 PreparedStatement statementCatalogo =
                         conexion.prepareStatement(sqlCatalogo)) {

                statementCancion.setString(1, cancion.getNombre());
                statementCancion.setString(2, cancion.getGenero());

                statementCancion.setInt(3,
                        cancion.getArtista().getIdArtista());

                statementCancion.setInt(4,
                        cancion.getCompositor().getIdArtista());

                statementCancion.setDate(5,
                        Date.valueOf(cancion.getFechaLanzamiento()));

                if (cancion.getAlbum() != null) {

                    statementCancion.setInt(6,
                            cancion.getAlbum().getIdAlbum());

                } else {

                    statementCancion.setNull(6, Types.INTEGER);
                }

                statementCancion.setString(7, cancion.getCaratula());
                statementCancion.setDouble(8, 0.0);
                statementCancion.setDouble(9, cancion.getPrecio());
                statementCancion.setString(10, cancion.getRutaAudio());

                statementCancion.executeUpdate();

                try (ResultSet resultado =
                             statementCancion.getGeneratedKeys()) {

                    if (!resultado.next()) {

                        throw new SQLException(
                                "No se pudo obtener el ID de la cancion.");
                    }

                    idCancion = resultado.getInt(1);
                }

                statementCatalogo.setInt(1, idCatalogo);
                statementCatalogo.setInt(2, idCancion);

                statementCatalogo.executeUpdate();

                conexion.commit();

            } catch (SQLException | RuntimeException e) {

                try {
                    conexion.rollback();
                } catch (SQLException errorRollback) {
                    e.addSuppressed(errorRollback);
                }

                throw e;
            }

            cancion.setIdCancion(idCancion);
            cancion.setCalificacion(0.0);
        }
    }

    // Agregar cancion existente al catalogo
    @Override
    public void agregarCancion(int idCancion) throws SQLException {

        int idCatalogo = obtenerIdCatalogo();

        if (cancionDAO.buscarPorId(idCancion) == null) {

            throw new IllegalArgumentException(
                    "La cancion no existe.");
        }

        if (existeCancion(idCancion)) {

            throw new IllegalArgumentException(
                    "La cancion ya pertenece al catalogo.");
        }

        String sql = "INSERT INTO catalogo_canciones " +
                "(id_catalogo, id_cancion) VALUES (?, ?)";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setInt(1, idCatalogo);
            statement.setInt(2, idCancion);

            statement.executeUpdate();
        }
    }

    // Retirar cancion del catalogo
    @Override
    public void eliminarCancion(int idCancion) throws SQLException {

        int idCatalogo = obtenerIdCatalogo();

        String sql = "DELETE FROM catalogo_canciones " +
                "WHERE id_catalogo = ? AND id_cancion = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setInt(1, idCatalogo);
            statement.setInt(2, idCancion);

            int filas = statement.executeUpdate();

            if (filas == 0) {

                throw new SQLException(
                        "La cancion no pertenece al catalogo.");
            }
        }
    }

    // Verificar si una cancion pertenece al catalogo
    @Override
    public boolean existeCancion(int idCancion) throws SQLException {

        int idCatalogo = obtenerIdCatalogo();

        String sql = "SELECT COUNT(*) FROM catalogo_canciones " +
                "WHERE id_catalogo = ? AND id_cancion = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setInt(1, idCatalogo);
            statement.setInt(2, idCancion);

            try (ResultSet resultado = statement.executeQuery()) {

                return resultado.next()
                        && resultado.getInt(1) > 0;
            }
        }
    }

    // Listar canciones del catalogo
    @Override
    public ArrayList<Cancion> listarCanciones() throws SQLException {

        ArrayList<Cancion> canciones = new ArrayList<>();

        int idCatalogo = obtenerIdCatalogo();

        String sql = "SELECT cc.id_cancion " +
                "FROM catalogo_canciones cc " +
                "INNER JOIN canciones c " +
                "ON cc.id_cancion = c.id_cancion " +
                "WHERE cc.id_catalogo = ? " +
                "ORDER BY c.nombre";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setInt(1, idCatalogo);

            try (ResultSet resultado = statement.executeQuery()) {

                while (resultado.next()) {

                    Cancion cancion = cancionDAO.buscarPorId(
                            resultado.getInt("id_cancion"));

                    if (cancion != null) {
                        canciones.add(cancion);
                    }
                }
            }
        }

        return canciones;
    }
}