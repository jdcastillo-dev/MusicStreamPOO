package cr.ac.ucenfotec.bl.logic;

import java.io.IOException;
import java.nio.file.Path;
import java.util.concurrent.ThreadLocalRandom;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;
import javax.sound.sampled.UnsupportedAudioFileException;

public class ReproductorAudio {

    public enum Modo {
        MUESTRA, COMPLETA, SEGUN_PERMISOS
    }

    public record Pista(String nombre, String ruta, boolean muestra) {
    }

    public void reproducir(Pista pista)
            throws IOException, UnsupportedAudioFileException, LineUnavailableException {
        Path archivo = Path.of(pista.ruta());

        try (AudioInputStream original = AudioSystem.getAudioInputStream(archivo.toFile())) {
            AudioFormat entrada = original.getFormat();
            AudioFormat salida = new AudioFormat(
                    entrada.getSampleRate(), 16, entrada.getChannels(), true, false);

            try (AudioInputStream audio = AudioSystem.getAudioInputStream(salida, original)) {
                reproducirPCM(audio, pista.muestra());
            }
        }
    }

    private void reproducirPCM(AudioInputStream audio, boolean muestra)
            throws IOException, LineUnavailableException {
        AudioFormat formato = audio.getFormat();
        int bytesPorMarco = formato.getFrameSize();
        long marcosMuestra = Math.round(formato.getFrameRate() * 30.0);
        long marcosTotales = audio.getFrameLength();
        long maximoInicio = Math.max(0, marcosTotales - marcosMuestra);

        if (muestra && maximoInicio > 0) {
            long inicio = ThreadLocalRandom.current().nextLong(maximoInicio + 1);
            saltar(audio, inicio * bytesPorMarco, bytesPorMarco);
        }

        long restantes = muestra ? marcosMuestra * bytesPorMarco : Long.MAX_VALUE;
        int tamanoBloque = Math.max(1, 4096 / bytesPorMarco) * bytesPorMarco;
        byte[] datos = new byte[tamanoBloque];

        try (SourceDataLine linea = AudioSystem.getSourceDataLine(formato)) {
            int buffer = Math.max(tamanoBloque, Math.round(formato.getFrameRate() / 5) * bytesPorMarco);
            linea.open(formato, buffer);
            linea.start();

            while (restantes > 0 && !Thread.currentThread().isInterrupted()) {
                int leidos = audio.read(datos, 0, (int) Math.min(restantes, datos.length));
                if (leidos < 0) {
                    break;
                }

                linea.write(datos, 0, leidos);
                restantes -= leidos;
            }

            if (Thread.currentThread().isInterrupted()) {
                linea.flush();
            } else {
                linea.drain();
            }
        }
    }

    private void saltar(AudioInputStream audio, long bytes, int bytesPorMarco) throws IOException {
        byte[] marco = new byte[bytesPorMarco];
        while (bytes > 0 && !Thread.currentThread().isInterrupted()) {
            long omitidos = audio.skip(bytes);
            if (omitidos == 0) {
                omitidos = audio.read(marco, 0, marco.length);
                if (omitidos < 0) {
                    throw new IOException("No se encontro el inicio de la muestra.");
                }
            }
            bytes -= omitidos;
        }
    }
}
