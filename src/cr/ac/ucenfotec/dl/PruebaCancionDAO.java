package cr.ac.ucenfotec.dl;

import cr.ac.ucenfotec.bl.entities.Artista;
import cr.ac.ucenfotec.bl.entities.Album;
import cr.ac.ucenfotec.bl.entities.Cancion;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

public class PruebaCancionDAO {

    public static void main(String[] args) {

        ArtistaDAO artistaDAO = new ArtistaDAOImpl();
        AlbumDAO albumDAO = new AlbumDAOImpl();
        CancionDAO cancionDAO = new CancionDAOImpl();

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

            // 2. Registrar album
            Album album = new Album(
                    "Un Verano Sin Ti",
                    artista,
                    LocalDate.of(2022, 5, 6),
                    "un_verano_sin_ti.jpg",
                    new ArrayList<>()
            );

            albumDAO.registrar(album);

            System.out.println("2. Album registrado correctamente.");

            // 3. Registrar cancion con album
            Cancion cancion = new Cancion(
                    "Titi Me Pregunto",
                    "Reggaeton",
                    artista,
                    artista,
                    LocalDate.of(2022, 5, 6),
                    album,
                    null,
                    0.0,
                    0.99,
                    "audio/titi_me_pregunto.wav"
            );

            cancionDAO.registrar(cancion);

            System.out.println("\n3. Cancion registrada correctamente.");
            System.out.println(cancion);

            // 4. Registrar cancion sin album
            Cancion sencillo = new Cancion(
                    "Cancion de prueba",
                    "Pop",
                    artista,
                    artista,
                    LocalDate.of(2026, 1, 1),
                    null,
                    null,
                    0.0,
                    1.49,
                    "audio/prueba.wav"
            );

            cancionDAO.registrar(sencillo);

            System.out.println("\n4. Cancion sin album registrada.");
            System.out.println(sencillo);

            // 5. Buscar por ID
            System.out.println("\n5. Buscar cancion por ID:");

            System.out.println(
                    cancionDAO.buscarPorId(cancion.getIdCancion()));

            // 6. Buscar por nombre
            System.out.println("\n6. Buscar por nombre:");

            for (Cancion encontrada :
                    cancionDAO.buscarPorNombre("Titi")) {

                System.out.println(encontrada);
            }

            // 7. Buscar por genero
            System.out.println("\n7. Buscar por genero:");

            for (Cancion encontrada :
                    cancionDAO.buscarPorGenero("Reggaeton")) {

                System.out.println(encontrada);
            }

            // 8. Buscar por artista
            System.out.println("\n8. Canciones del artista:");

            for (Cancion encontrada :
                    cancionDAO.buscarPorArtista(artista.getIdArtista())) {

                System.out.println(encontrada);
            }

            // 9. Buscar por album
            System.out.println("\n9. Canciones del album:");

            for (Cancion encontrada :
                    cancionDAO.buscarPorAlbum(album.getIdAlbum())) {

                System.out.println(encontrada);
            }

            // 10. Listar canciones
            System.out.println("\n10. Lista de canciones:");

            for (Cancion registrada : cancionDAO.listarCanciones()) {

                System.out.println(registrada);
            }

            // 11. Actualizar precio
            cancion.setPrecio(1.99);

            cancionDAO.actualizar(
                    cancion.getIdCancion(), cancion);

            System.out.println("\n11. Cancion actualizada correctamente.");

            System.out.println(
                    cancionDAO.buscarPorId(cancion.getIdCancion()));

            // 12. Eliminar canciones
            cancionDAO.eliminar(cancion.getIdCancion());
            cancionDAO.eliminar(sencillo.getIdCancion());

            System.out.println("\n12. Canciones eliminadas correctamente.");

            // 13. Verificar eliminacion
            if (cancionDAO.buscarPorId(cancion.getIdCancion()) == null
                    && cancionDAO.buscarPorId(sencillo.getIdCancion()) == null) {

                System.out.println("13. Eliminacion verificada correctamente.");
            }

            // 14. Eliminar album y artista de prueba
            albumDAO.eliminar(album.getIdAlbum());
            artistaDAO.eliminar(artista.getIdArtista());

            System.out.println("14. Datos de prueba eliminados.");

        } catch (SQLException | RuntimeException e) {

            System.out.println("Error: " + e.getMessage());
        }
    }
}
