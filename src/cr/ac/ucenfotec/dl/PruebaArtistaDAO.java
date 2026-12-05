package cr.ac.ucenfotec.dl;

import cr.ac.ucenfotec.bl.entities.Artista;

import java.sql.SQLException;
import java.util.ArrayList;

public class PruebaArtistaDAO {

    public static void main(String[] args) {

        ArtistaDAO artistaDAO = new ArtistaDAOImpl();

        try {

            // 1. Registrar artista
            Artista artista = new Artista(
                    "Bad Bunny",
                    "Puerto Rico",
                    "Solista",
                    new ArrayList<>()
            );

            artistaDAO.registrar(artista);

            System.out.println("1. Artista registrado correctamente.");
            System.out.println(artista);

            // 2. Buscar artista por ID
            System.out.println("\n2. Buscar artista por ID:");

            Artista artistaEncontrado =
                    artistaDAO.buscarPorId(artista.getIdArtista());

            System.out.println(artistaEncontrado);

            // 3. Buscar artista por nombre
            System.out.println("\n3. Buscar artista por nombre:");

            for (Artista encontrado :
                    artistaDAO.buscarPorNombre("Bad Bunny")) {

                System.out.println(encontrado);
            }

            // 4. Listar artistas
            System.out.println("\n4. Lista de artistas:");

            for (Artista registrado : artistaDAO.listarArtistas()) {

                System.out.println(registrado);
            }

            // 5. Actualizar artista
            artista.setNombre("Benito Martinez");

            artistaDAO.actualizar(
                    artista.getIdArtista(), artista);

            System.out.println("\n5. Artista actualizado correctamente.");

            System.out.println(
                    artistaDAO.buscarPorId(artista.getIdArtista()));

            // 6. Eliminar artista de prueba
            artistaDAO.eliminar(artista.getIdArtista());

            System.out.println("\n6. Artista eliminado correctamente.");

            // 7. Verificar eliminacion
            if (artistaDAO.buscarPorId(artista.getIdArtista()) == null) {

                System.out.println("\n7. Eliminacion verificada correctamente.");
            }

        } catch (SQLException | RuntimeException e) {

            System.out.println("Error: " + e.getMessage());
        }
    }
}