package cr.ac.ucenfotec.dl;

import cr.ac.ucenfotec.bl.entities.Album;
import cr.ac.ucenfotec.bl.entities.Artista;

import java.sql.*;
import java.util.ArrayList;

public class AlbumDAOImpl implements AlbumDAO {

    private final ArtistaDAO artistaDAO = new ArtistaDAOImpl();

    // Registrar album
    @Override
    public void registrar(Album album) throws SQLException {

        String sql = "INSERT INTO albumes " +
                "(nombre, id_artista, fecha_lanzamiento, caratula) " +
                "VALUES (?, ?, ?, ?)";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, album.getNombre());
            statement.setInt(2, album.getArtista().getIdArtista());
            statement.setDate(3, Date.valueOf(album.getFechaLanzamiento()));
            statement.setString(4, album.getCaratula());

            statement.executeUpdate();

            try (ResultSet resultado = statement.getGeneratedKeys()) {

                if (resultado.next()) {
                    album.setIdAlbum(resultado.getInt(1));
                }
            }
        }
    }

    // Buscar album por ID
    @Override
    public Album buscarPorId(int idAlbum) throws SQLException {

        String sql = "SELECT * FROM albumes WHERE id_album = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setInt(1, idAlbum);

            try (ResultSet resultado = statement.executeQuery()) {

                if (resultado.next()) {
                    return construirAlbum(resultado);
                }
            }
        }

        return null;
    }

    // Buscar albumes por nombre
    @Override
    public ArrayList<Album> buscarPorNombre(String nombre)
            throws SQLException {

        ArrayList<Album> albumes = new ArrayList<>();

        String sql = "SELECT * FROM albumes WHERE nombre LIKE ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setString(1, "%" + nombre + "%");

            try (ResultSet resultado = statement.executeQuery()) {

                while (resultado.next()) {
                    albumes.add(construirAlbum(resultado));
                }
            }
        }

        return albumes;
    }

    // Buscar albumes por artista
    @Override
    public ArrayList<Album> buscarPorArtista(int idArtista)
            throws SQLException {

        ArrayList<Album> albumes = new ArrayList<>();

        String sql = "SELECT * FROM albumes WHERE id_artista = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setInt(1, idArtista);

            try (ResultSet resultado = statement.executeQuery()) {

                while (resultado.next()) {
                    albumes.add(construirAlbum(resultado));
                }
            }
        }

        return albumes;
    }

    // Listar todos los albumes
    @Override
    public ArrayList<Album> listarAlbumes() throws SQLException {

        ArrayList<Album> albumes = new ArrayList<>();

        String sql = "SELECT * FROM albumes ORDER BY nombre";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(sql);
             ResultSet resultado = statement.executeQuery()) {

            while (resultado.next()) {
                albumes.add(construirAlbum(resultado));
            }
        }

        return albumes;
    }

    // Actualizar album
    @Override
    public void actualizar(int idAlbum, Album album)
            throws SQLException {

        String sql = "UPDATE albumes SET nombre = ?, " +
                "id_artista = ?, fecha_lanzamiento = ?, " +
                "caratula = ? WHERE id_album = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setString(1, album.getNombre());
            statement.setInt(2, album.getArtista().getIdArtista());
            statement.setDate(3, Date.valueOf(album.getFechaLanzamiento()));
            statement.setString(4, album.getCaratula());
            statement.setInt(5, idAlbum);

            int filas = statement.executeUpdate();

            if (filas == 0) {
                throw new SQLException("Album no encontrado.");
            }
        }
    }

    // Eliminar album
    @Override
    public void eliminar(int idAlbum) throws SQLException {

        String sql = "DELETE FROM albumes WHERE id_album = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setInt(1, idAlbum);

            int filas = statement.executeUpdate();

            if (filas == 0) {
                throw new SQLException("Album no encontrado.");
            }
        }
    }

    // Construir objeto Album desde MySQL
    private Album construirAlbum(ResultSet resultado)
            throws SQLException {

        Artista artista = artistaDAO.buscarPorId(
                resultado.getInt("id_artista"));

        if (artista == null) {
            throw new SQLException("Artista del album no encontrado.");
        }

        return new Album(
                resultado.getInt("id_album"),
                resultado.getString("nombre"),
                artista,
                resultado.getDate("fecha_lanzamiento").toLocalDate(),
                resultado.getString("caratula"),
                new ArrayList<>()
        );
    }
}