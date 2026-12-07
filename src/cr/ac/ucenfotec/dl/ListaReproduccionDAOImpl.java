package cr.ac.ucenfotec.dl;

import cr.ac.ucenfotec.bl.entities.Cancion;
import cr.ac.ucenfotec.bl.entities.ListaReproduccion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class ListaReproduccionDAOImpl implements ListaReproduccionDAO {
    private final CancionDAOImpl cancionDAO = new CancionDAOImpl();

    @Override
    public void crear(int idUsuario, String nombre) throws SQLException {
        String sql = """
                INSERT INTO listas_reproduccion (id_usuario, nombre, fecha_creacion)
                SELECT id_usuario, ?, CURRENT_DATE FROM usuarios
                WHERE id_usuario = ? AND tipo_usuario = 'USUARIO_FINAL'
                """;

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setString(1, nombre);
            consulta.setInt(2, idUsuario);
            if (consulta.executeUpdate() != 1) {
                throw new IllegalArgumentException("Usuario final no encontrado.");
            }
        }
    }

    @Override
    public ArrayList<ListaReproduccion> buscar(Integer idUsuario, String nombre)
            throws SQLException {
        return consultar(idUsuario, "LOCATE(?, nombre) > 0 OR ? = ''", nombre, nombre);
    }

    @Override
    public ListaReproduccion buscarPorId(Integer idUsuario, int idLista) throws SQLException {
        ArrayList<ListaReproduccion> listas = consultar(idUsuario, "id_lista = ?", idLista);
        if (listas.isEmpty()) {
            throw new IllegalArgumentException("La lista no esta disponible para este usuario.");
        }
        return listas.get(0);
    }

    private ArrayList<ListaReproduccion> consultar(Integer idUsuario, String filtro,
                                                 Object... parametros) throws SQLException {
        String sql = "SELECT id_lista, nombre, fecha_creacion FROM listas_reproduccion "
                + "WHERE (" + filtro + ")"
                + (idUsuario == null ? "" : " AND id_usuario = ?")
                + " ORDER BY nombre, id_lista";

        ArrayList<ListaReproduccion> listas = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) {
                consulta.setObject(i + 1, parametros[i]);
            }
            if (idUsuario != null) {
                consulta.setInt(parametros.length + 1, idUsuario);
            }
            try (ResultSet resultado = consulta.executeQuery()) {
                while (resultado.next()) {
                    int idLista = resultado.getInt("id_lista");
                    listas.add(new ListaReproduccion(
                            idLista,
                            resultado.getString("nombre"),
                            resultado.getDate("fecha_creacion").toLocalDate(),
                            listarCanciones(idLista)));
                }
            }
        }
        return listas;
    }

    private ArrayList<Cancion> listarCanciones(int idLista) throws SQLException {
        return cancionDAO.consultarCanciones("""
                SELECT c.* FROM canciones c
                JOIN lista_canciones lc ON lc.id_cancion = c.id_cancion
                WHERE lc.id_lista = ?
                ORDER BY c.id_cancion
                """, idLista);
    }

    @Override
    public void agregarCancion(int idUsuario, int idLista, int idCancion)
            throws SQLException {
        String sql = """
                INSERT INTO lista_canciones (id_lista, id_cancion)
                SELECT l.id_lista, co.id_cancion
                FROM listas_reproduccion l
                JOIN compras co ON co.id_usuario = l.id_usuario
                WHERE l.id_usuario = ? AND l.id_lista = ? AND co.id_cancion = ?
                """;

        try {
            if (cambiarCancion(sql, idUsuario, idLista, idCancion) == 0) {
                throw new IllegalArgumentException(
                        "Selecciona una lista propia y una cancion comprada.");
            }
        } catch (SQLException error) {
            if (error.getErrorCode() == 1062) {
                throw new IllegalArgumentException("La cancion ya esta en la lista.", error);
            }
            throw error;
        }
    }

    @Override
    public void quitarCancion(int idUsuario, int idLista, int idCancion)
            throws SQLException {
        String sql = """
                DELETE lc FROM lista_canciones lc
                JOIN listas_reproduccion l ON l.id_lista = lc.id_lista
                WHERE l.id_usuario = ? AND l.id_lista = ? AND lc.id_cancion = ?
                """;

        if (cambiarCancion(sql, idUsuario, idLista, idCancion) == 0) {
            throw new IllegalArgumentException("La cancion no esta en una lista propia con ese ID.");
        }
    }

    private int cambiarCancion(String sql, int idUsuario, int idLista, int idCancion)
            throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, idUsuario);
            sentencia.setInt(2, idLista);
            sentencia.setInt(3, idCancion);
            return sentencia.executeUpdate();
        }
    }
}
