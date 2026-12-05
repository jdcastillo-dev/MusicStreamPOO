package cr.ac.ucenfotec.dl;

import cr.ac.ucenfotec.bl.entities.Artista;

import java.sql.*;
import java.util.ArrayList;

public class ArtistaDAOImpl implements ArtistaDAO {

    // Registrar artista
    @Override
    public void registrar(Artista artista) throws SQLException {

        String sql = "INSERT INTO artistas " +
                "(nombre, nacionalidad, tipo_artista) " +
                "VALUES (?, ?, ?)";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, artista.getNombre());
            statement.setString(2, artista.getNacionalidad());
            statement.setString(3, artista.getTipoArtista());

            statement.executeUpdate();

            try (ResultSet resultado = statement.getGeneratedKeys()) {

                if (resultado.next()) {
                    artista.setIdArtista(resultado.getInt(1));
                }
            }
        }
    }

    // Buscar artista por ID
    @Override
    public Artista buscarPorId(int idArtista) throws SQLException {

        String sql = "SELECT * FROM artistas WHERE id_artista = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setInt(1, idArtista);

            try (ResultSet resultado = statement.executeQuery()) {

                if (resultado.next()) {
                    return construirArtista(resultado);
                }
            }
        }

        return null;
    }

    // Buscar artistas por nombre
    @Override
    public ArrayList<Artista> buscarPorNombre(String nombre)
            throws SQLException {

        ArrayList<Artista> artistas = new ArrayList<>();

        String sql = "SELECT * FROM artistas WHERE nombre LIKE ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setString(1, "%" + nombre + "%");

            try (ResultSet resultado = statement.executeQuery()) {

                while (resultado.next()) {
                    artistas.add(construirArtista(resultado));
                }
            }
        }

        return artistas;
    }

    // Listar todos los artistas
    @Override
    public ArrayList<Artista> listarArtistas() throws SQLException {

        ArrayList<Artista> artistas = new ArrayList<>();

        String sql = "SELECT * FROM artistas ORDER BY nombre";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(sql);
             ResultSet resultado = statement.executeQuery()) {

            while (resultado.next()) {
                artistas.add(construirArtista(resultado));
            }
        }

        return artistas;
    }

    // Actualizar artista
    @Override
    public void actualizar(int idArtista, Artista artista)
            throws SQLException {

        String sql = "UPDATE artistas SET nombre = ?, " +
                "nacionalidad = ?, tipo_artista = ? " +
                "WHERE id_artista = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setString(1, artista.getNombre());
            statement.setString(2, artista.getNacionalidad());
            statement.setString(3, artista.getTipoArtista());
            statement.setInt(4, idArtista);

            int filas = statement.executeUpdate();

            if (filas == 0) {
                throw new SQLException("Artista no encontrado.");
            }
        }
    }

    // Eliminar artista
    @Override
    public void eliminar(int idArtista) throws SQLException {

        String sql = "DELETE FROM artistas WHERE id_artista = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setInt(1, idArtista);

            int filas = statement.executeUpdate();

            if (filas == 0) {
                throw new SQLException("Artista no encontrado.");
            }
        }
    }

    // Construir objeto Artista desde MySQL
    private Artista construirArtista(ResultSet resultado)
            throws SQLException {

        return new Artista(
                resultado.getInt("id_artista"),
                resultado.getString("nombre"),
                resultado.getString("nacionalidad"),
                resultado.getString("tipo_artista"),
                new ArrayList<>()
        );
    }
}
