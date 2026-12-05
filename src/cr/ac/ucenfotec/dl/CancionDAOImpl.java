package cr.ac.ucenfotec.dl;

import cr.ac.ucenfotec.bl.entities.Cancion;
import cr.ac.ucenfotec.bl.entities.Artista;
import cr.ac.ucenfotec.bl.entities.Album;

import java.sql.*;
import java.util.ArrayList;

public class CancionDAOImpl implements CancionDAO {

    private final ArtistaDAO artistaDAO = new ArtistaDAOImpl();
    private final AlbumDAO albumDAO = new AlbumDAOImpl();

    // Registrar cancion
    @Override
    public void registrar(Cancion cancion) throws SQLException {

        String sql = "INSERT INTO canciones " +
                "(nombre, genero, id_artista, id_compositor, " +
                "fecha_lanzamiento, id_album, caratula, " +
                "calificacion, precio, ruta_audio) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            asignarParametros(statement, cancion);

            statement.executeUpdate();

            try (ResultSet resultado = statement.getGeneratedKeys()) {

                if (resultado.next()) {
                    cancion.setIdCancion(resultado.getInt(1));
                }
            }
        }
    }

    // Buscar cancion por ID
    @Override
    public Cancion buscarPorId(int idCancion) throws SQLException {

        String sql = "SELECT * FROM canciones WHERE id_cancion = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setInt(1, idCancion);

            try (ResultSet resultado = statement.executeQuery()) {

                if (resultado.next()) {
                    return construirCancion(resultado);
                }
            }
        }

        return null;
    }

    // Buscar canciones por nombre
    @Override
    public ArrayList<Cancion> buscarPorNombre(String nombre)
            throws SQLException {

        String sql = "SELECT * FROM canciones WHERE nombre LIKE ?";

        return consultarCanciones(sql, "%" + nombre + "%");
    }

    // Buscar canciones por genero
    @Override
    public ArrayList<Cancion> buscarPorGenero(String genero)
            throws SQLException {

        String sql = "SELECT * FROM canciones WHERE genero LIKE ?";

        return consultarCanciones(sql, "%" + genero + "%");
    }

    // Buscar canciones por artista
    @Override
    public ArrayList<Cancion> buscarPorArtista(int idArtista)
            throws SQLException {

        String sql = "SELECT * FROM canciones WHERE id_artista = ?";

        return consultarCanciones(sql, idArtista);
    }

    // Buscar canciones por album
    @Override
    public ArrayList<Cancion> buscarPorAlbum(int idAlbum)
            throws SQLException {

        String sql = "SELECT * FROM canciones WHERE id_album = ?";

        return consultarCanciones(sql, idAlbum);
    }

    // Listar todas las canciones
    @Override
    public ArrayList<Cancion> listarCanciones() throws SQLException {

        ArrayList<Cancion> canciones = new ArrayList<>();

        String sql = "SELECT * FROM canciones ORDER BY nombre";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(sql);
             ResultSet resultado = statement.executeQuery()) {

            while (resultado.next()) {
                canciones.add(construirCancion(resultado));
            }
        }

        return canciones;
    }

    // Actualizar cancion
    @Override
    public void actualizar(int idCancion, Cancion cancion)
            throws SQLException {

        String sql = "UPDATE canciones SET nombre = ?, genero = ?, " +
                "id_artista = ?, id_compositor = ?, " +
                "fecha_lanzamiento = ?, id_album = ?, " +
                "caratula = ?, calificacion = ?, precio = ?, " +
                "ruta_audio = ? WHERE id_cancion = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(sql)) {

            asignarParametros(statement, cancion);

            statement.setInt(11, idCancion);

            int filas = statement.executeUpdate();

            if (filas == 0) {
                throw new SQLException("Cancion no encontrada.");
            }
        }
    }

    // Eliminar cancion
    @Override
    public void eliminar(int idCancion) throws SQLException {

        String sql = "DELETE FROM canciones WHERE id_cancion = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setInt(1, idCancion);

            int filas = statement.executeUpdate();

            if (filas == 0) {
                throw new SQLException("Cancion no encontrada.");
            }
        }
    }

    // Metodo auxiliar para realizar consultas
    private ArrayList<Cancion> consultarCanciones(
            String sql, Object parametro) throws SQLException {

        ArrayList<Cancion> canciones = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setObject(1, parametro);

            try (ResultSet resultado = statement.executeQuery()) {

                while (resultado.next()) {
                    canciones.add(construirCancion(resultado));
                }
            }
        }

        return canciones;
    }

    // Asignar parametros para registrar y actualizar
    private void asignarParametros(
            PreparedStatement statement, Cancion cancion)
            throws SQLException {

        if (cancion.getRutaAudio() == null
                || cancion.getRutaAudio().isBlank()) {

            throw new IllegalArgumentException(
                    "La ruta del audio es obligatoria.");
        }

        statement.setString(1, cancion.getNombre());
        statement.setString(2, cancion.getGenero());
        statement.setInt(3, cancion.getArtista().getIdArtista());
        statement.setInt(4, cancion.getCompositor().getIdArtista());

        statement.setDate(5,
                Date.valueOf(cancion.getFechaLanzamiento()));

        if (cancion.getAlbum() != null) {

            statement.setInt(6,
                    cancion.getAlbum().getIdAlbum());

        } else {

            statement.setNull(6, Types.INTEGER);
        }

        statement.setString(7, cancion.getCaratula());
        statement.setDouble(8, cancion.getCalificacion());
        statement.setDouble(9, cancion.getPrecio());
        statement.setString(10, cancion.getRutaAudio());
    }

    // Construir objeto Cancion desde MySQL
    private Cancion construirCancion(ResultSet resultado)
            throws SQLException {

        int idArtista = resultado.getInt("id_artista");
        int idCompositor = resultado.getInt("id_compositor");

        Artista artista = artistaDAO.buscarPorId(idArtista);

        Artista compositor;

        if (idArtista == idCompositor) {

            compositor = artista;

        } else {

            compositor = artistaDAO.buscarPorId(idCompositor);
        }

        if (artista == null || compositor == null) {

            throw new SQLException(
                    "Artista o compositor no encontrado.");
        }

        Album album = null;

        int idAlbum = resultado.getInt("id_album");

        if (!resultado.wasNull()) {

            album = albumDAO.buscarPorId(idAlbum);

            if (album == null) {
                throw new SQLException("Album no encontrado.");
            }
        }

        return new Cancion(
                resultado.getInt("id_cancion"),
                resultado.getString("nombre"),
                resultado.getString("genero"),
                artista,
                compositor,
                resultado.getDate("fecha_lanzamiento").toLocalDate(),
                album,
                resultado.getString("caratula"),
                resultado.getDouble("calificacion"),
                resultado.getDouble("precio"),
                resultado.getString("ruta_audio")
        );
    }
}