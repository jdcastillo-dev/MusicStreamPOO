package cr.ac.ucenfotec.bl.logic;

import cr.ac.ucenfotec.bl.entities.Artista;
import cr.ac.ucenfotec.bl.entities.Album;
import cr.ac.ucenfotec.bl.entities.Cancion;
import cr.ac.ucenfotec.dl.*;

import java.sql.SQLException;
import java.util.ArrayList;

public class GestorCatalogo {

    private final ArtistaDAO artistaDAO;
    private final AlbumDAO albumDAO;
    private final CancionDAO cancionDAO;
    private final CatalogoDAO catalogoDAO;

    // Constructor
    public GestorCatalogo() {

        this.artistaDAO = new ArtistaDAOImpl();
        this.albumDAO = new AlbumDAOImpl();
        this.cancionDAO = new CancionDAOImpl();
        this.catalogoDAO = new CatalogoDAOImpl();
    }

    // =========================
    // GESTION DE ARTISTAS
    // =========================

    public void registrarArtista(Artista artista)
            throws SQLException {

        if (artista == null) {
            throw new IllegalArgumentException(
                    "El artista no puede ser nulo.");
        }

        artistaDAO.registrar(artista);
    }

    public Artista buscarArtista(int idArtista)
            throws SQLException {

        Artista artista = artistaDAO.buscarPorId(idArtista);

        if (artista == null) {
            throw new IllegalArgumentException(
                    "Artista no encontrado.");
        }

        return artista;
    }

    public ArrayList<Artista> buscarArtistasPorNombre(String nombre)
            throws SQLException {

        return artistaDAO.buscarPorNombre(nombre);
    }

    public ArrayList<Artista> listarArtistas()
            throws SQLException {

        return artistaDAO.listarArtistas();
    }

    public void actualizarArtista(int idArtista, Artista artista)
            throws SQLException {

        buscarArtista(idArtista);

        artistaDAO.actualizar(idArtista, artista);
    }

    public void eliminarArtista(int idArtista)
            throws SQLException {

        buscarArtista(idArtista);

        artistaDAO.eliminar(idArtista);
    }

    // =========================
    // GESTION DE ALBUMES
    // =========================

    public void registrarAlbum(Album album)
            throws SQLException {

        if (album == null) {
            throw new IllegalArgumentException(
                    "El album no puede ser nulo.");
        }

        buscarArtista(album.getArtista().getIdArtista());

        albumDAO.registrar(album);
    }

    public Album buscarAlbum(int idAlbum)
            throws SQLException {

        Album album = albumDAO.buscarPorId(idAlbum);

        if (album == null) {
            throw new IllegalArgumentException(
                    "Album no encontrado.");
        }

        return album;
    }

    public ArrayList<Album> buscarAlbumesPorNombre(String nombre)
            throws SQLException {

        return albumDAO.buscarPorNombre(nombre);
    }

    public ArrayList<Album> listarAlbumes()
            throws SQLException {

        return albumDAO.listarAlbumes();
    }

    public void actualizarAlbum(int idAlbum, Album album)
            throws SQLException {

        buscarAlbum(idAlbum);
        buscarArtista(album.getArtista().getIdArtista());

        albumDAO.actualizar(idAlbum, album);
    }

    public void eliminarAlbum(int idAlbum)
            throws SQLException {

        buscarAlbum(idAlbum);

        albumDAO.eliminar(idAlbum);
    }

    // =========================
    // GESTION DE CANCIONES
    // =========================

    public void registrarCancion(Cancion cancion)
            throws SQLException {

        validarCancion(cancion);

        catalogoDAO.registrarCancion(cancion);
    }

    public Cancion buscarCancion(int idCancion)
            throws SQLException {

        Cancion cancion = cancionDAO.buscarPorId(idCancion);

        if (cancion == null) {
            throw new IllegalArgumentException(
                    "Cancion no encontrada.");
        }

        return cancion;
    }

    public ArrayList<Cancion> buscarCancionesPorNombre(String nombre)
            throws SQLException {

        return filtrarCatalogo(
                cancionDAO.buscarPorNombre(nombre));
    }

    public ArrayList<Cancion> buscarCancionesPorGenero(String genero)
            throws SQLException {

        return filtrarCatalogo(
                cancionDAO.buscarPorGenero(genero));
    }

    public ArrayList<Cancion> buscarCancionesPorArtista(int idArtista)
            throws SQLException {

        buscarArtista(idArtista);

        return filtrarCatalogo(
                cancionDAO.buscarPorArtista(idArtista));
    }

    public ArrayList<Cancion> listarCanciones()
            throws SQLException {

        return catalogoDAO.listarCanciones();
    }

    public void actualizarCancion(int idCancion, Cancion cancion)
            throws SQLException {

        Cancion existente = buscarCancion(idCancion);

        validarCancion(cancion);

        // Conservar la calificacion actual
        cancion.setCalificacion(existente.getCalificacion());

        cancionDAO.actualizar(idCancion, cancion);
    }

    public void retirarCancion(int idCancion)
            throws SQLException {

        buscarCancion(idCancion);

        catalogoDAO.eliminarCancion(idCancion);
    }

    public void reincorporarCancion(int idCancion)
            throws SQLException {

        buscarCancion(idCancion);

        catalogoDAO.agregarCancion(idCancion);
    }

    // =========================
    // VALIDACIONES
    // =========================

    private void validarCancion(Cancion cancion)
            throws SQLException {

        if (cancion == null) {
            throw new IllegalArgumentException(
                    "La cancion no puede ser nula.");
        }

        buscarArtista(cancion.getArtista().getIdArtista());

        buscarArtista(cancion.getCompositor().getIdArtista());

        if (cancion.getAlbum() != null) {

            Album album = buscarAlbum(
                    cancion.getAlbum().getIdAlbum());

            if (album.getArtista().getIdArtista()
                    != cancion.getArtista().getIdArtista()) {

                throw new IllegalArgumentException(
                        "El album no pertenece al artista seleccionado.");
            }

            cancion.setAlbum(album);
            cancion.setCaratula(album.getCaratula());
        }

        if (cancion.getRutaAudio() == null
                || cancion.getRutaAudio().isBlank()) {

            throw new IllegalArgumentException(
                    "La ruta del audio es obligatoria.");
        }
    }

    // Mostrar solamente canciones activas en el catalogo
    private ArrayList<Cancion> filtrarCatalogo(
            ArrayList<Cancion> canciones) throws SQLException {

        ArrayList<Cancion> resultado = new ArrayList<>();

        for (Cancion cancion : canciones) {

            if (catalogoDAO.existeCancion(cancion.getIdCancion())) {

                resultado.add(cancion);
            }
        }

        return resultado;
    }
}
