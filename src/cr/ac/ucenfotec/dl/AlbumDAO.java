package cr.ac.ucenfotec.dl;

import cr.ac.ucenfotec.bl.entities.Album;

import java.sql.SQLException;
import java.util.ArrayList;

public interface AlbumDAO {

    void registrar(Album album) throws SQLException;

    Album buscarPorId(int idAlbum) throws SQLException;

    ArrayList<Album> buscarPorNombre(String nombre)
            throws SQLException;

    ArrayList<Album> buscarPorArtista(int idArtista)
            throws SQLException;

    ArrayList<Album> listarAlbumes() throws SQLException;

    void actualizar(int idAlbum, Album album)
            throws SQLException;

    void eliminar(int idAlbum) throws SQLException;
}
