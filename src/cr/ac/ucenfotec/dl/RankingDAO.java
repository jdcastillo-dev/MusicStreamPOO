package cr.ac.ucenfotec.dl;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class RankingDAO {

    public enum Criterio {
        CALIFICACION, COMPRAS, LISTAS
    }

    public record Posicion(int idCancion, String nombre, BigDecimal valor) {
    }

    public ArrayList<Posicion> consultar(Criterio criterio) throws SQLException {
        String sql = switch (criterio) {
            case CALIFICACION -> """
                    SELECT c.id_cancion, c.nombre, c.calificacion AS valor
                    FROM canciones c
                    JOIN catalogo_canciones cc ON cc.id_cancion = c.id_cancion
                    WHERE cc.id_catalogo = (SELECT MIN(id_catalogo) FROM catalogos)
                      AND EXISTS (SELECT 1 FROM calificaciones ca WHERE ca.id_cancion = c.id_cancion)
                    ORDER BY valor DESC, c.nombre, c.id_cancion LIMIT 3
                    """;
            case COMPRAS -> """
                    SELECT c.id_cancion, c.nombre, COUNT(*) AS valor
                    FROM canciones c JOIN compras co ON co.id_cancion = c.id_cancion
                    GROUP BY c.id_cancion, c.nombre
                    ORDER BY valor DESC, c.nombre, c.id_cancion LIMIT 3
                    """;
            case LISTAS -> """
                    SELECT c.id_cancion, c.nombre, COUNT(*) AS valor
                    FROM canciones c JOIN lista_canciones lc ON lc.id_cancion = c.id_cancion
                    GROUP BY c.id_cancion, c.nombre
                    ORDER BY valor DESC, c.nombre, c.id_cancion LIMIT 3
                    """;
        };

        ArrayList<Posicion> posiciones = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement consulta = conexion.prepareStatement(sql);
             ResultSet resultado = consulta.executeQuery()) {
            while (resultado.next()) {
                posiciones.add(new Posicion(resultado.getInt("id_cancion"),
                        resultado.getString("nombre"), resultado.getBigDecimal("valor")));
            }
        }
        return posiciones;
    }
}
