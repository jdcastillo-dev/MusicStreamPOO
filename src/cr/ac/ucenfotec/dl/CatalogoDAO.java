package cr.ac.ucenfotec.dl;

import cr.ac.ucenfotec.bl.entities.Cancion;

import java.sql.SQLException;
import java.util.ArrayList;

public interface CatalogoDAO {

    int obtenerIdCatalogo() throws SQLException;

    void registrarCancion(Cancion cancion) throws SQLException;

    void agregarCancion(int idCancion) throws SQLException;

    void eliminarCancion(int idCancion) throws SQLException;

    boolean existeCancion(int idCancion) throws SQLException;

    ArrayList<Cancion> listarCanciones() throws SQLException;
}
