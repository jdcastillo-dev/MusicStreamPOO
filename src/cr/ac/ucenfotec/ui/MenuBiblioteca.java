package cr.ac.ucenfotec.ui;

import cr.ac.ucenfotec.bl.entities.Administrador;
import cr.ac.ucenfotec.bl.entities.Cancion;
import cr.ac.ucenfotec.bl.entities.ListaReproduccion;
import cr.ac.ucenfotec.bl.entities.Usuario;
import cr.ac.ucenfotec.bl.entities.UsuarioFinal;
import cr.ac.ucenfotec.bl.logic.ColaReproduccion;
import cr.ac.ucenfotec.bl.logic.ReproductorAudio;
import cr.ac.ucenfotec.dl.RankingDAO;
import cr.ac.ucenfotec.tl.ControladorBiblioteca;
import cr.ac.ucenfotec.tl.ControladorCatalogo;
import cr.ac.ucenfotec.tl.ControladorUsuarios;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

public class MenuBiblioteca {
    private final Scanner scanner;
    private final ControladorCatalogo catalogo;
    private final ControladorUsuarios usuarios;
    private final ControladorBiblioteca biblioteca = new ControladorBiblioteca();

    public MenuBiblioteca(Scanner scanner, ControladorCatalogo catalogo,
                          ControladorUsuarios usuarios) {
        this.scanner = scanner;
        this.catalogo = catalogo;
        this.usuarios = usuarios;
    }

    public ColaReproduccion crearCola() {
        return biblioteca.crearCola(System.out::println);
    }

    public void mostrarListasPersonales(UsuarioFinal usuario) throws SQLException {
        System.out.println("\n===== MIS LISTAS DE REPRODUCCION =====");
        mostrarListas(usuario, "");
    }

    public void gestionarListas(UsuarioFinal usuario) {
        String opcion;
        do {
            System.out.println("\n===== GESTIONAR MIS LISTAS =====");
            System.out.println("1. Mostrar mis listas");
            System.out.println("2. Crear lista");
            System.out.println("3. Buscar listas por nombre");
            System.out.println("4. Ver canciones de una lista");
            System.out.println("5. Agregar una cancion comprada");
            System.out.println("6. Quitar una cancion");
            System.out.println("0. Regresar");
            opcion = pedir("Seleccione una opcion: ");

            try {
                switch (opcion) {
                    case "1" -> mostrarListasPersonales(usuario);
                    case "2" -> {
                        biblioteca.crearLista(usuario, pedir("Nombre de la lista: "));
                        System.out.println("Lista creada.");
                    }
                    case "3" -> mostrarListas(usuario, pedir("Nombre de la lista: "));
                    case "4" -> mostrarCanciones(seleccionarLista(usuario).getCanciones());
                    case "5" -> {
                        ListaReproduccion lista = seleccionarLista(usuario);
                        mostrarCanciones(usuarios.listarCompras(usuario));
                        int idCancion = pedirId("ID de la cancion comprada: ");
                        biblioteca.agregarCancion(usuario, lista.getIdLista(), idCancion);
                        System.out.println("Cancion agregada a la lista.");
                    }
                    case "6" -> {
                        ListaReproduccion lista = seleccionarLista(usuario);
                        mostrarCanciones(lista.getCanciones());
                        int idCancion = pedirId("ID de la cancion a quitar: ");
                        biblioteca.quitarCancion(usuario, lista.getIdLista(), idCancion);
                        System.out.println("Cancion retirada de la lista.");
                    }
                    case "0" -> { }
                    default -> System.out.println("Opcion invalida.");
                }
            } catch (SQLException | RuntimeException error) {
                System.out.println("Error: " + error.getMessage());
            }
        } while (!opcion.equals("0"));
    }

    public void calificar(UsuarioFinal usuario) throws SQLException {
        List<Cancion> compradas = usuarios.listarCompras(usuario);
        mostrarCanciones(compradas);
        if (compradas.isEmpty()) {
            return;
        }

        int idCancion = pedirId("ID de la cancion comprada: ");
        String entrada = pedir("Calificacion de 0.0 a 5.0: ");
        BigDecimal puntuacion;
        try {
            puntuacion = new BigDecimal(entrada.replace(',', '.'));
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException("Escribe una nota numerica, por ejemplo 4.5.");
        }
        biblioteca.calificar(usuario, idCancion, puntuacion);
        System.out.println("Calificacion guardada.");
    }

    public void mostrarTop() throws SQLException {
        mostrarRanking("Mejores calificadas", RankingDAO.Criterio.CALIFICACION);
        mostrarRanking("Mas compradas", RankingDAO.Criterio.COMPRAS);
        mostrarRanking("Mas incluidas en listas", RankingDAO.Criterio.LISTAS);
    }

    private void mostrarRanking(String titulo, RankingDAO.Criterio criterio) throws SQLException {
        System.out.println("\n===== TOP 3: " + titulo + " =====");
        List<RankingDAO.Posicion> posiciones = biblioteca.consultarTop(criterio);
        if (posiciones.isEmpty()) {
            System.out.println("Todavia no hay resultados.");
        }
        int numero = 1;
        for (RankingDAO.Posicion posicion : posiciones) {
            System.out.printf("%d. %s (ID %d) - %s%n", numero++, posicion.nombre(),
                    posicion.idCancion(), posicion.valor().toPlainString());
        }
    }

    public void gestionarReproduccion(Usuario usuario, ColaReproduccion cola) {
        String opcion;
        do {
            System.out.println("\n===== REPRODUCCION Y COLA =====");
            System.out.println("1. Escuchar muestra de 30 segundos");
            System.out.println("2. Escuchar cancion completa");
            System.out.println("3. Reproducir lista");
            System.out.println("4. Agregar cancion a la cola");
            System.out.println("5. Agregar lista a la cola");
            System.out.println("6. Ver elementos pendientes");
            System.out.println("7. Iniciar cola");
            System.out.println("8. Vaciar elementos pendientes");
            System.out.println("0. Regresar");
            opcion = pedir("Seleccione una opcion: ");

            try {
                switch (opcion) {
                    case "1" -> reproducir(cola, List.of(
                            seleccionarPista(usuario, ReproductorAudio.Modo.MUESTRA)));
                    case "2" -> reproducir(cola, List.of(
                            seleccionarPista(usuario, ReproductorAudio.Modo.COMPLETA)));
                    case "3" -> {
                        ListaReproduccion lista = seleccionarLista(usuario);
                        reproducir(cola, biblioteca.seleccionarLista(usuario, lista.getIdLista()));
                    }
                    case "4" -> {
                        ReproductorAudio.Pista pista =
                                seleccionarPista(usuario, ReproductorAudio.Modo.SEGUN_PERMISOS);
                        cola.agregar(pista.nombre(), List.of(pista));
                        System.out.println("Cancion agregada a la cola.");
                    }
                    case "5" -> {
                        ListaReproduccion lista = seleccionarLista(usuario);
                        cola.agregar(lista.getNombre(),
                                biblioteca.seleccionarLista(usuario, lista.getIdLista()));
                        System.out.println("Lista agregada a la cola.");
                    }
                    case "6" -> {
                        List<String> pendientes = cola.listarPendientes();
                        if (pendientes.isEmpty()) {
                            System.out.println("No hay elementos pendientes.");
                        } else {
                            pendientes.forEach(System.out::println);
                        }
                    }
                    case "7" -> cola.iniciar();
                    case "8" -> {
                        cola.vaciar();
                        System.out.println("Elementos pendientes eliminados.");
                    }
                    case "0" -> { }
                    default -> System.out.println("Opcion invalida.");
                }
            } catch (IOException | UnsupportedAudioFileException | LineUnavailableException
                     | SQLException | RuntimeException error) {
                System.out.println("Error: " + error.getMessage());
            }
        } while (!opcion.equals("0"));
    }

    private void reproducir(ColaReproduccion cola, List<ReproductorAudio.Pista> pistas)
            throws IOException, UnsupportedAudioFileException, LineUnavailableException {
        if (cola.estaReproduciendo()) {
            throw new IllegalStateException("La cola esta reproduciendo audio.");
        }
        for (ReproductorAudio.Pista pista : pistas) {
            System.out.println("Reproduciendo: " + pista.nombre()
                    + (pista.muestra() ? " (muestra)" : ""));
            biblioteca.reproducir(pista);
        }
    }

    private ReproductorAudio.Pista seleccionarPista(Usuario usuario, ReproductorAudio.Modo modo)
            throws SQLException {
        if (modo == ReproductorAudio.Modo.COMPLETA && usuario instanceof UsuarioFinal usuarioFinal) {
            mostrarCanciones(usuarios.listarCompras(usuarioFinal));
        } else {
            mostrarCanciones(catalogo.listarCanciones());
        }
        int idCancion = pedirId("ID de la cancion: ");
        return biblioteca.seleccionarCancion(usuario, idCancion, modo);
    }

    private ListaReproduccion seleccionarLista(Usuario usuario) throws SQLException {
        String nombre = usuario instanceof Administrador
                ? pedir("Nombre de la lista (Enter para ver todas): ") : "";
        mostrarListas(usuario, nombre);
        return biblioteca.buscarLista(usuario, pedirId("ID de la lista: "));
    }

    private void mostrarListas(Usuario usuario, String nombre) throws SQLException {
        List<ListaReproduccion> listas = biblioteca.buscarListas(usuario, nombre);
        if (listas.isEmpty()) {
            System.out.println("No se encontraron listas.");
            return;
        }
        for (ListaReproduccion lista : listas) {
            System.out.printf("%d. %s | %s | %d canciones | nota %.1f%n",
                    lista.getIdLista(), lista.getNombre(), lista.getFechaCreacion(),
                    lista.getCanciones().size(), lista.getCalificacion());
        }
    }

    private void mostrarCanciones(List<Cancion> canciones) {
        if (canciones.isEmpty()) {
            System.out.println("No hay canciones para mostrar.");
        }
        for (Cancion cancion : canciones) {
            System.out.printf("%d. %s - %s | nota %.1f%n", cancion.getIdCancion(),
                    cancion.getNombre(), cancion.getArtista().getNombre(), cancion.getCalificacion());
        }
    }

    private String pedir(String mensaje) {
        System.out.print(mensaje);
        return scanner.nextLine().trim();
    }

    private int pedirId(String mensaje) {
        try {
            int id = Integer.parseInt(pedir(mensaje));
            if (id > 0) {
                return id;
            }
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException("El ID debe ser un numero entero positivo.");
        }
        throw new IllegalArgumentException("El ID debe ser un numero entero positivo.");
    }
}
