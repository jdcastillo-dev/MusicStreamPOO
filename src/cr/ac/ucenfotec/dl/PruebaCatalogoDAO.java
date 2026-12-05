package cr.ac.ucenfotec.dl;

import cr.ac.ucenfotec.bl.entities.Artista;
import cr.ac.ucenfotec.bl.entities.Cancion;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

public class PruebaCatalogoDAO {

    public static void main(String[] args) {

        ArtistaDAO artistaDAO = new ArtistaDAOImpl();
        CancionDAO cancionDAO = new CancionDAOImpl();
        CatalogoDAO catalogoDAO = new CatalogoDAOImpl();

        try {

            // 1. Obtener catalogo general
            int idCatalogo = catalogoDAO.obtenerIdCatalogo();

            System.out.println("1. Catalogo obtenido correctamente.");
            System.out.println("ID del catalogo: " + idCatalogo);

            // 2. Registrar artista
            Artista artista = new Artista(
                    "Drake",
                    "Canada",
                    "Solista",
                    new ArrayList<>()
            );

            artistaDAO.registrar(artista);

            System.out.println("\n2. Artista registrado correctamente.");

            // 3. Registrar cancion
            Cancion cancion = new Cancion(
                    "God's Plan",
                    "Hip Hop",
                    artista,
                    artista,
                    LocalDate.of(2018, 1, 19),
                    null,
                    null,
                    0.0,
                    0.99,
                    "audio/gods_plan.wav"
            );

            catalogoDAO.registrarCancion(cancion);

            System.out.println("\n3. Cancion registrada correctamente.");
            System.out.println("4. Cancion agregada automaticamente al catalogo.");
            System.out.println("ID de la cancion: " + cancion.getIdCancion());

            // 5. Verificar existencia
            System.out.println("\n5. Existe en el catalogo: " +
                    catalogoDAO.existeCancion(cancion.getIdCancion()));

            // 6. Listar canciones
            System.out.println("\n6. Canciones del catalogo:");

            for (Cancion registrada : catalogoDAO.listarCanciones()) {

                System.out.println(registrada);
            }

            // 7. Intentar agregar una cancion duplicada
            try {

                catalogoDAO.agregarCancion(cancion.getIdCancion());

                System.out.println("\n7. ERROR: Se permitio un duplicado.");

            } catch (IllegalArgumentException e) {

                System.out.println("\n7. Duplicado rechazado correctamente.");
                System.out.println(e.getMessage());
            }

            // 8. Retirar cancion del catalogo
            catalogoDAO.eliminarCancion(cancion.getIdCancion());

            System.out.println("\n8. Cancion retirada del catalogo.");

            // 9. Verificar que ya no pertenece al catalogo
            System.out.println("\n9. Existe en el catalogo: " +
                    catalogoDAO.existeCancion(cancion.getIdCancion()));

            // 10. Verificar que sigue registrada en MySQL
            if (cancionDAO.buscarPorId(cancion.getIdCancion()) != null) {

                System.out.println("\n10. La cancion sigue registrada en MySQL.");

            } else {

                System.out.println("\n10. ERROR: La cancion fue eliminada.");
            }

            // 11. Limpiar datos de prueba
            cancionDAO.eliminar(cancion.getIdCancion());
            artistaDAO.eliminar(artista.getIdArtista());

            System.out.println("\n11. Datos de prueba eliminados.");

        } catch (SQLException | RuntimeException e) {

            System.out.println("Error: " + e.getMessage());
        }
    }
}
