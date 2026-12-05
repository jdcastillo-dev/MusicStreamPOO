package cr.ac.ucenfotec.tl;

import cr.ac.ucenfotec.bl.entities.Artista;
import cr.ac.ucenfotec.bl.entities.Album;
import cr.ac.ucenfotec.bl.entities.Cancion;
import cr.ac.ucenfotec.bl.logic.GestorCatalogo;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

public class ControladorCatalogo {

    private final GestorCatalogo gestorCatalogo;

    // Constructor
    public ControladorCatalogo() {

        this.gestorCatalogo = new GestorCatalogo();
    }

    // GESTION DE ARTISTAS
    public void registrarArtista(String nombre,
                                 String nacionalidad,
                                 String tipoArtista)
            throws SQLException {

        Artista artista = new Artista(
                nombre,
                nacionalidad,
                tipoArtista,
                new ArrayList<>()
        );

        gestorCatalogo.registrarArtista(artista);
    }

    public Artista buscarArtista(int idArtista)
            throws SQLException {

        return gestorCatalogo.buscarArtista(idArtista);
    }

    public ArrayList<Artista> buscarArtistasPorNombre(String nombre)
            throws SQLException {

        return gestorCatalogo.buscarArtistasPorNombre(nombre);
    }

    public ArrayList<Artista> listarArtistas()
            throws SQLException {

        return gestorCatalogo.listarArtistas();
    }

    public void actualizarArtista(int idArtista,
                                  String nombre,
                                  String nacionalidad,
                                  String tipoArtista)
            throws SQLException {

        Artista artista = gestorCatalogo.buscarArtista(idArtista);

        artista.setNombre(nombre);
        artista.setNacionalidad(nacionalidad);
        artista.setTipoArtista(tipoArtista);

        gestorCatalogo.actualizarArtista(idArtista, artista);
    }

    public void eliminarArtista(int idArtista)
            throws SQLException {

        gestorCatalogo.eliminarArtista(idArtista);
    }

    // GESTION DE ALBUMES
    public void registrarAlbum(String nombre,
                               int idArtista,
                               LocalDate fechaLanzamiento,
                               String caratula)
            throws SQLException {

        Artista artista = gestorCatalogo.buscarArtista(idArtista);

        Album album = new Album(
                nombre,
                artista,
                fechaLanzamiento,
                caratula,
                new ArrayList<>()
        );

        gestorCatalogo.registrarAlbum(album);
    }

    public Album buscarAlbum(int idAlbum)
            throws SQLException {

        return gestorCatalogo.buscarAlbum(idAlbum);
    }

    public ArrayList<Album> buscarAlbumesPorNombre(String nombre)
            throws SQLException {

        return gestorCatalogo.buscarAlbumesPorNombre(nombre);
    }

    public ArrayList<Album> listarAlbumes()
            throws SQLException {

        return gestorCatalogo.listarAlbumes();
    }

    public void actualizarAlbum(int idAlbum,
                                String nombre,
                                int idArtista,
                                LocalDate fechaLanzamiento,
                                String caratula)
            throws SQLException {

        Album album = gestorCatalogo.buscarAlbum(idAlbum);

        Artista artista = gestorCatalogo.buscarArtista(idArtista);

        album.setNombre(nombre);
        album.setArtista(artista);
        album.setFechaLanzamiento(fechaLanzamiento);
        album.setCaratula(caratula);

        gestorCatalogo.actualizarAlbum(idAlbum, album);
    }

    public void eliminarAlbum(int idAlbum)
            throws SQLException {

        gestorCatalogo.eliminarAlbum(idAlbum);
    }

    // GESTION DE CANCIONES
    public void registrarCancion(String nombre,
                                 String genero,
                                 int idArtista,
                                 int idCompositor,
                                 LocalDate fechaLanzamiento,
                                 int idAlbum,
                                 double precio,
                                 String rutaAudio)
            throws SQLException {

        Artista artista = gestorCatalogo.buscarArtista(idArtista);

        Artista compositor = gestorCatalogo.buscarArtista(
                idCompositor);

        Album album = null;

        if (idAlbum != 0) {

            album = gestorCatalogo.buscarAlbum(idAlbum);
        }

        Cancion cancion = new Cancion(
                nombre,
                genero,
                artista,
                compositor,
                fechaLanzamiento,
                album,
                null,
                0.0,
                precio,
                rutaAudio
        );

        gestorCatalogo.registrarCancion(cancion);
    }

    public Cancion buscarCancion(int idCancion)
            throws SQLException {

        return gestorCatalogo.buscarCancion(idCancion);
    }

    public ArrayList<Cancion> buscarCancionesPorNombre(String nombre)
            throws SQLException {

        return gestorCatalogo.buscarCancionesPorNombre(nombre);
    }

    public ArrayList<Cancion> buscarCancionesPorGenero(String genero)
            throws SQLException {

        return gestorCatalogo.buscarCancionesPorGenero(genero);
    }

    public ArrayList<Cancion> buscarCancionesPorArtista(int idArtista)
            throws SQLException {

        return gestorCatalogo.buscarCancionesPorArtista(idArtista);
    }

    public ArrayList<Cancion> listarCanciones()
            throws SQLException {

        return gestorCatalogo.listarCanciones();
    }

    public void actualizarCancion(int idCancion,
                                  String nombre,
                                  String genero,
                                  int idArtista,
                                  int idCompositor,
                                  LocalDate fechaLanzamiento,
                                  int idAlbum,
                                  double precio,
                                  String rutaAudio)
            throws SQLException {

        Cancion cancion = gestorCatalogo.buscarCancion(idCancion);

        Artista artista = gestorCatalogo.buscarArtista(idArtista);

        Artista compositor = gestorCatalogo.buscarArtista(
                idCompositor);

        Album album = null;

        if (idAlbum != 0) {

            album = gestorCatalogo.buscarAlbum(idAlbum);
        }

        cancion.setNombre(nombre);
        cancion.setGenero(genero);
        cancion.setArtista(artista);
        cancion.setCompositor(compositor);
        cancion.setFechaLanzamiento(fechaLanzamiento);
        cancion.setAlbum(album);
        cancion.setCaratula(null);
        cancion.setPrecio(precio);
        cancion.setRutaAudio(rutaAudio);

        gestorCatalogo.actualizarCancion(idCancion, cancion);
    }

    public void retirarCancion(int idCancion)
            throws SQLException {

        gestorCatalogo.retirarCancion(idCancion);
    }

    public void reincorporarCancion(int idCancion)
            throws SQLException {

        gestorCatalogo.reincorporarCancion(idCancion);
    }
}
