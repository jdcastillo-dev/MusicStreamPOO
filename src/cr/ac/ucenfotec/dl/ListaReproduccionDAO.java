package cr.ac.ucenfotec.dl;

import cr.ac.ucenfotec.bl.entities.ListaReproduccion;
import java.sql.SQLException;
import java.util.ArrayList;

public interface ListaReproduccionDAO {

    void crear(int idUsuario, String nombre) throws SQLException;

    ArrayList<ListaReproduccion> buscar(Integer idUsuario, String nombre) throws SQLException;

    ListaReproduccion buscarPorId(Integer idUsuario, int idLista) throws SQLException;

    void agregarCancion(int idUsuario, int idLista, int idCancion) throws SQLException;

    void quitarCancion(int idUsuario, int idLista, int idCancion) throws SQLException;
}
