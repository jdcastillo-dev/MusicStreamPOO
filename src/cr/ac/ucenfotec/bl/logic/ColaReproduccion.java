package cr.ac.ucenfotec.bl.logic;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

public class ColaReproduccion implements AutoCloseable {

    private record Elemento(String nombre, List<ReproductorAudio.Pista> pistas) {
    }

    private final ArrayDeque<Elemento> pendientes = new ArrayDeque<>();
    private final ReproductorAudio reproductor;
    private final Consumer<String> mostrarMensaje;
    private Thread trabajador;
    private boolean cerrada;

    public ColaReproduccion(ReproductorAudio reproductor, Consumer<String> mostrarMensaje) {
        this.reproductor = reproductor;
        this.mostrarMensaje = mostrarMensaje;
    }

    public synchronized void agregar(String nombre, List<ReproductorAudio.Pista> pistas) {
        if (cerrada) {
            throw new IllegalStateException("La cola ya se cerro.");
        }
        pendientes.addLast(new Elemento(nombre, List.copyOf(pistas)));
    }

    public synchronized ArrayList<String> listarPendientes() {
        ArrayList<String> nombres = new ArrayList<>();
        for (Elemento elemento : pendientes) {
            nombres.add(elemento.nombre());
        }
        return nombres;
    }

    public synchronized void vaciar() {
        pendientes.clear();
    }

    public synchronized boolean estaReproduciendo() {
        return trabajador != null;
    }

    public synchronized void iniciar() {
        if (cerrada || trabajador != null || pendientes.isEmpty()) {
            throw new IllegalStateException("Para iniciar, agrega elementos a una cola detenida.");
        }

        trabajador = new Thread(this::reproducirPendientes, "reproduccion-musical");
        trabajador.setDaemon(true);
        trabajador.start();
    }

    private void reproducirPendientes() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                Elemento elemento;
                synchronized (this) {
                    elemento = pendientes.pollFirst();
                    if (elemento == null) {
                        trabajador = null;
                        return;
                    }
                }

                for (ReproductorAudio.Pista pista : elemento.pistas()) {
                    if (Thread.currentThread().isInterrupted()) {
                        return;
                    }

                    mostrarMensaje.accept("Reproduciendo: " + pista.nombre()
                            + (pista.muestra() ? " (muestra)" : ""));
                    try {
                        reproductor.reproducir(pista);
                    } catch (IOException | UnsupportedAudioFileException
                             | LineUnavailableException | RuntimeException error) {
                        mostrarMensaje.accept("Error de audio: " + error.getMessage());
                    }
                }
            }
        } finally {
            synchronized (this) {
                if (trabajador == Thread.currentThread()) {
                    trabajador = null;
                }
            }
        }
    }

    @Override
    public synchronized void close() {
        cerrada = true;
        pendientes.clear();
        if (trabajador != null) {
            trabajador.interrupt();
        }
    }
}
