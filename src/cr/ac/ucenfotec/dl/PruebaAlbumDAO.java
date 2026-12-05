package cr.ac.ucenfotec.dl;

import cr.ac.ucenfotec.bl.entities.Album;
import cr.ac.ucenfotec.bl.entities.Artista;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

public class PruebaAlbumDAO {

    public static void main(String[] args) {

        ArtistaDAO artistaDAO = new ArtistaDAOImpl();
        AlbumDAO albumDAO = new AlbumDAOImpl();

        try {

            // 1. Registrar artista de prueba
            Artista artista = new Artista(
                    "Bad Bunny",
                    "Puerto Rico",
                    "Solista",
                    new ArrayList<>()
            );

            artistaDAO.registrar(artista);

            System.out.println("1. Artista registrado correctamente.");
            System.out.println(artista);

            // 2. Registrar album
            Album album = new Album(
                    "Un Verano Sin Ti",
                    artista,
                    LocalDate.of(2022, 5, 6),
                    "un_verano_sin_ti.jpg",
                    new ArrayList<>()
            );

            albumDAO.registrar(album);

            System.out.println("\n2. Album registrado correctamente.");
            System.out.println(album);

            // 3. Buscar album por ID
            System.out.println("\n3. Buscar album por ID:");

            System.out.println(
                    albumDAO.buscarPorId(album.getIdAlbum()));

            // 4. Buscar album por nombre
            System.out.println("\n4. Buscar album por nombre:");

            for (Album encontrado :
                    albumDAO.buscarPorNombre("Un Verano")) {

                System.out.println(encontrado);
            }

            // 5. Buscar albumes por artista
            System.out.println("\n5. Albumes del artista:");

            for (Album encontrado :
                    albumDAO.buscarPorArtista(artista.getIdArtista())) {

                System.out.println(encontrado);
            }

            // 6. Listar albumes
            System.out.println("\n6. Lista de albumes:");

            for (Album registrado : albumDAO.listarAlbumes()) {

                System.out.println(registrado);
            }

            // 7. Actualizar album
            album.setCaratula("nueva_caratula.jpg");

            albumDAO.actualizar(album.getIdAlbum(), album);

            System.out.println("\n7. Album actualizado correctamente.");

            System.out.println(
                    albumDAO.buscarPorId(album.getIdAlbum()));

            // 8. Eliminar album
            albumDAO.eliminar(album.getIdAlbum());

            System.out.println("\n8. Album eliminado correctamente.");

            // 9. Verificar eliminacion
            if (albumDAO.buscarPorId(album.getIdAlbum()) == null) {

                System.out.println("Eliminacion verificada correctamente.");
            }

            // 10. Eliminar artista de prueba
            artistaDAO.eliminar(artista.getIdArtista());

            System.out.println("\n9. Artista de prueba eliminado.");

        } catch (SQLException | RuntimeException e) {

            System.out.println("Error: " + e.getMessage());
        }
    }
}