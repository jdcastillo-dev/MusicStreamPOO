package cr.ac.ucenfotec.dl;

import cr.ac.ucenfotec.bl.entities.Cancion;

import java.sql.SQLException;
import java.util.ArrayList;

public interface CancionDAO {

    void registrar(Cancion cancion) throws SQLException;

    Cancion buscarPorId(int idCancion) throws SQLException;

    ArrayList<Cancion> buscarPorNombre(String nombre)
            throws SQLException;

    ArrayList<Cancion> buscarPorGenero(String genero)
            throws SQLException;

    ArrayList<Cancion> buscarPorArtista(int idArtista)
            throws SQLException;

    ArrayList<Cancion> buscarPorAlbum(int idAlbum)
            throws SQLException;

    ArrayList<Cancion> listarCanciones() throws SQLException;

    void actualizar(int idCancion, Cancion cancion)
            throws SQLException;

    void eliminar(int idCancion) throws SQLException;
}