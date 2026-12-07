package cr.ac.ucenfotec.dl;

import java.math.BigDecimal;
import java.sql.SQLException;

public interface CalificacionDAO {

    void guardar(int idUsuario, int idCancion, BigDecimal puntuacion) throws SQLException;
}
