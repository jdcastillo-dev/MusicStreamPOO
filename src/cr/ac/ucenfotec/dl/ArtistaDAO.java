package cr.ac.ucenfotec.dl;

import cr.ac.ucenfotec.bl.entities.Artista;

import java.sql.SQLException;
import java.util.ArrayList;

public interface ArtistaDAO {

    void registrar(Artista artista) throws SQLException;

    Artista buscarPorId(int idArtista) throws SQLException;

    ArrayList<Artista> buscarPorNombre(String nombre)
            throws SQLException;

    ArrayList<Artista> listarArtistas() throws SQLException;

    void actualizar(int idArtista, Artista artista)
            throws SQLException;

    void eliminar(int idArtista) throws SQLException;
}