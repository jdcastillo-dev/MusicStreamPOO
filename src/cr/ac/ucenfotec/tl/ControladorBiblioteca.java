package cr.ac.ucenfotec.tl;

import cr.ac.ucenfotec.bl.entities.ListaReproduccion;
import cr.ac.ucenfotec.bl.entities.Usuario;
import cr.ac.ucenfotec.bl.entities.UsuarioFinal;
import cr.ac.ucenfotec.bl.logic.ColaReproduccion;
import cr.ac.ucenfotec.bl.logic.GestorBiblioteca;
import cr.ac.ucenfotec.bl.logic.ReproductorAudio;
import cr.ac.ucenfotec.dl.RankingDAO;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

public class ControladorBiblioteca {
    private final GestorBiblioteca gestor = new GestorBiblioteca();
    private final ReproductorAudio reproductor = new ReproductorAudio();

    public void crearLista(UsuarioFinal usuario, String nombre) throws SQLException {
        gestor.crearLista(usuario, nombre);
    }

    public ArrayList<ListaReproduccion> buscarListas(Usuario usuario, String nombre)
            throws SQLException {
        return gestor.buscarListas(usuario, nombre);
    }

    public ListaReproduccion buscarLista(Usuario usuario, int idLista) throws SQLException {
        return gestor.buscarLista(usuario, idLista);
    }

    public void agregarCancion(UsuarioFinal usuario, int idLista, int idCancion)
            throws SQLException {
        gestor.agregarCancion(usuario, idLista, idCancion);
    }

    public void quitarCancion(UsuarioFinal usuario, int idLista, int idCancion)
            throws SQLException {
        gestor.quitarCancion(usuario, idLista, idCancion);
    }

    public void calificar(UsuarioFinal usuario, int idCancion, BigDecimal nota)
            throws SQLException {
        gestor.calificar(usuario, idCancion, nota);
    }

    public ArrayList<RankingDAO.Posicion> consultarTop(RankingDAO.Criterio criterio)
            throws SQLException {
        return gestor.consultarTop(criterio);
    }

    public ReproductorAudio.Pista seleccionarCancion(Usuario usuario, int idCancion,
                                                     ReproductorAudio.Modo modo)
            throws SQLException {
        return gestor.seleccionarCancion(usuario, idCancion, modo);
    }

    public ArrayList<ReproductorAudio.Pista> seleccionarLista(Usuario usuario, int idLista)
            throws SQLException {
        return gestor.seleccionarLista(usuario, idLista);
    }

    public void reproducir(ReproductorAudio.Pista pista)
            throws IOException, UnsupportedAudioFileException, LineUnavailableException {
        reproductor.reproducir(pista);
    }

    public ColaReproduccion crearCola(java.util.function.Consumer<String> mostrarMensaje) {
        return new ColaReproduccion(reproductor, mostrarMensaje);
    }
}
