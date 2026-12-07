package cr.ac.ucenfotec.bl.logic;

import cr.ac.ucenfotec.bl.entities.Administrador;
import cr.ac.ucenfotec.bl.entities.Cancion;
import cr.ac.ucenfotec.bl.entities.ListaReproduccion;
import cr.ac.ucenfotec.bl.entities.Usuario;
import cr.ac.ucenfotec.bl.entities.UsuarioFinal;
import cr.ac.ucenfotec.dl.CalificacionDAO;
import cr.ac.ucenfotec.dl.CalificacionDAOImpl;
import cr.ac.ucenfotec.dl.CancionDAO;
import cr.ac.ucenfotec.dl.CancionDAOImpl;
import cr.ac.ucenfotec.dl.CatalogoDAO;
import cr.ac.ucenfotec.dl.CatalogoDAOImpl;
import cr.ac.ucenfotec.dl.CompraDAO;
import cr.ac.ucenfotec.dl.ListaReproduccionDAO;
import cr.ac.ucenfotec.dl.ListaReproduccionDAOImpl;
import cr.ac.ucenfotec.dl.RankingDAO;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;

public class GestorBiblioteca {
    private final ListaReproduccionDAO listas = new ListaReproduccionDAOImpl();
    private final CalificacionDAO calificaciones = new CalificacionDAOImpl();
    private final RankingDAO ranking = new RankingDAO();
    private final CompraDAO compras = new CompraDAO();
    private final CatalogoDAO catalogo = new CatalogoDAOImpl();
    private final CancionDAO canciones = new CancionDAOImpl();

    public void crearLista(UsuarioFinal usuario, String nombre) throws SQLException {
        String nombreLista = nombre.trim();
        if (nombreLista.isEmpty() || nombreLista.length() > 100) {
            throw new IllegalArgumentException("El nombre debe tener entre 1 y 100 caracteres.");
        }
        listas.crear(usuario.getIdUsuario(), nombreLista);
    }

    public ArrayList<ListaReproduccion> buscarListas(Usuario usuario, String nombre)
            throws SQLException {
        return listas.buscar(filtroUsuario(usuario), nombre.trim());
    }

    public ListaReproduccion buscarLista(Usuario usuario, int idLista) throws SQLException {
        return listas.buscarPorId(filtroUsuario(usuario), idLista);
    }

    private Integer filtroUsuario(Usuario usuario) {
        if (usuario instanceof Administrador) {
            return null;
        }
        return usuario.getIdUsuario();
    }

    public void agregarCancion(UsuarioFinal usuario, int idLista, int idCancion)
            throws SQLException {
        listas.agregarCancion(usuario.getIdUsuario(), idLista, idCancion);
    }

    public void quitarCancion(UsuarioFinal usuario, int idLista, int idCancion)
            throws SQLException {
        listas.quitarCancion(usuario.getIdUsuario(), idLista, idCancion);
    }

    public void calificar(UsuarioFinal usuario, int idCancion, BigDecimal nota)
            throws SQLException {
        if (nota.scale() > 1 || nota.signum() < 0 || nota.compareTo(BigDecimal.valueOf(5)) > 0) {
            throw new IllegalArgumentException("La nota debe estar entre 0.0 y 5.0, con un decimal.");
        }
        calificaciones.guardar(usuario.getIdUsuario(), idCancion, nota);
    }

    public ArrayList<RankingDAO.Posicion> consultarTop(RankingDAO.Criterio criterio)
            throws SQLException {
        return ranking.consultar(criterio);
    }

    public ReproductorAudio.Pista seleccionarCancion(Usuario usuario, int idCancion,
                                                     ReproductorAudio.Modo modo)
            throws SQLException {
        Cancion cancion = canciones.buscarPorId(idCancion);
        if (cancion == null) {
            throw new IllegalArgumentException("Cancion no encontrada.");
        }

        boolean permisoCompleto = usuario instanceof Administrador
                || compras.existeCompra(usuario.getIdUsuario(), idCancion);

        boolean muestra = modo == ReproductorAudio.Modo.MUESTRA
                || (modo == ReproductorAudio.Modo.SEGUN_PERMISOS && !permisoCompleto);
        if (muestra && !catalogo.existeCancion(idCancion)) {
            throw new IllegalArgumentException("La muestra solo esta disponible en el catalogo.");
        }
        if (!muestra && !permisoCompleto) {
            throw new IllegalArgumentException("Primero debes comprar la cancion.");
        }

        return new ReproductorAudio.Pista(cancion.getNombre(), cancion.getRutaAudio(), muestra);
    }

    public ArrayList<ReproductorAudio.Pista> seleccionarLista(Usuario usuario, int idLista)
            throws SQLException {
        ListaReproduccion lista = buscarLista(usuario, idLista);
        ArrayList<ReproductorAudio.Pista> pistas = new ArrayList<>();
        for (Cancion cancion : lista.getCanciones()) {
            pistas.add(seleccionarCancion(usuario, cancion.getIdCancion(),
                    ReproductorAudio.Modo.COMPLETA));
        }
        if (pistas.isEmpty()) {
            throw new IllegalArgumentException("La lista esta vacia.");
        }
        return pistas;
    }
}
