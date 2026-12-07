package cr.ac.ucenfotec.ui;

import cr.ac.ucenfotec.bl.entities.Administrador;
import cr.ac.ucenfotec.bl.entities.Usuario;
import cr.ac.ucenfotec.bl.entities.UsuarioFinal;
import cr.ac.ucenfotec.bl.logic.ColaReproduccion;
import cr.ac.ucenfotec.tl.ControladorUsuarios;
import cr.ac.ucenfotec.tl.ControladorCatalogo;
import cr.ac.ucenfotec.bl.entities.Artista;
import cr.ac.ucenfotec.bl.entities.Album;
import cr.ac.ucenfotec.bl.entities.Cancion;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Scanner;
import java.math.BigDecimal;

public class MenuPrincipal {

    private final Scanner scanner;
    private final ControladorUsuarios controlador;
    private final ControladorCatalogo controladorCatalogo;
    private final MenuBiblioteca menuBiblioteca;

    // Constructor
    public MenuPrincipal() {
        this.scanner = new Scanner(System.in);
        this.controlador = new ControladorUsuarios();
        this.controladorCatalogo = new ControladorCatalogo();
        this.menuBiblioteca = new MenuBiblioteca(scanner, controladorCatalogo, controlador);
    }

    // Iniciar aplicacion
    public void iniciar() {

        try {

            while (!controlador.existeAdministrador()) {

                System.out.println("\nNo existe un administrador registrado.");
                System.out.println("Debe registrar un administrador.");

                try {
                    registrarAdministrador();

                } catch (SQLException | RuntimeException e) {
                    System.out.println("Error: " + e.getMessage());
                }
            }

            String opcion;

            do {

                mostrarMenuPrincipal();
                opcion = scanner.nextLine();

                try {

                    switch (opcion) {

                        case "1":
                            iniciarSesion();
                            break;

                        case "2":
                            registrarUsuarioFinal();
                            break;

                        case "3":
                            System.out.println("Gracias por utilizar MusicStreamPOO.");
                            break;

                        default:
                            System.out.println("Opcion invalida.");
                    }

                } catch (SQLException | RuntimeException e) {
                    System.out.println("Error: " + e.getMessage());
                }

            } while (!opcion.equals("3"));

        } catch (SQLException e) {
            System.out.println("Error de base de datos: " + e.getMessage());
        }
    }

    // Mostrar menu principal
    private void mostrarMenuPrincipal() {

        System.out.println("\n================================");
        System.out.println("         MUSICSTREAMPOO");
        System.out.println("================================");
        System.out.println("1. Iniciar sesion");
        System.out.println("2. Registrar usuario final");
        System.out.println("3. Salir");
        System.out.println("================================");
        System.out.print("Seleccione una opcion: ");
    }

    // Registrar administrador
    private void registrarAdministrador() throws SQLException {

        System.out.println("\n--- REGISTRO DE ADMINISTRADOR ---");

        System.out.print("Correo electronico: ");
        String correo = scanner.nextLine();

        System.out.print("Nombre de usuario: ");
        String nombreUsuario = scanner.nextLine();

        System.out.print("Contrasenia: ");
        String contrasenia = scanner.nextLine();

        System.out.print("Confirmar contrasenia: ");
        String confirmacion = scanner.nextLine();

        controlador.registrarAdministrador(
                correo,
                nombreUsuario,
                contrasenia,
                confirmacion
        );

        System.out.println("Administrador registrado correctamente.");
    }

    // Registrar usuario final
    private void registrarUsuarioFinal() throws SQLException {

        System.out.println("\n--- REGISTRO DE USUARIO FINAL ---");

        System.out.print("Nombre completo: ");
        String nombreCompleto = scanner.nextLine();

        System.out.print("Fecha de nacimiento (AAAA-MM-DD): ");
        LocalDate fechaNacimiento =
                LocalDate.parse(scanner.nextLine());

        String nacionalidad = seleccionarNacionalidad();

        System.out.print("Cedula: ");
        String cedula = scanner.nextLine();

        System.out.print("Avatar (Enter para usar el predeterminado): ");
        String avatar = scanner.nextLine();

        System.out.print("Correo electronico: ");
        String correo = scanner.nextLine();

        System.out.print("Nombre de usuario: ");
        String nombreUsuario = scanner.nextLine();

        System.out.print("Contrasenia: ");
        String contrasenia = scanner.nextLine();

        System.out.print("Confirmar contrasenia: ");
        String confirmacion = scanner.nextLine();

        controlador.registrarUsuarioFinal(
                correo,
                nombreUsuario,
                contrasenia,
                confirmacion,
                nombreCompleto,
                fechaNacimiento,
                nacionalidad,
                cedula,
                avatar
        );

        System.out.println("Usuario registrado correctamente.");
        System.out.println("Saldo inicial: $4.99");
    }

    // Seleccionar nacionalidad
    private String seleccionarNacionalidad() {

        String[] paises = {
                "Costa Rica",
                "Panama",
                "Guatemala",
                "Honduras",
                "El Salvador",
                "Nicaragua"
        };

        System.out.println("\n--- NACIONALIDADES DISPONIBLES ---");

        for (int i = 0; i < paises.length; i++) {
            System.out.println((i + 1) + ". " + paises[i]);
        }

        System.out.print("Seleccione una nacionalidad: ");
        int opcion = Integer.parseInt(scanner.nextLine().trim());

        if (opcion < 1 || opcion > paises.length) {
            throw new IllegalArgumentException(
                    "Nacionalidad invalida.");
        }

        return paises[opcion - 1];
    }

    // Iniciar sesion
    private void iniciarSesion() throws SQLException {

        System.out.println("\n--- INICIO DE SESION ---");

        System.out.print("Nombre de usuario: ");
        String nombreUsuario = scanner.nextLine();

        System.out.print("Contrasenia: ");
        String contrasenia = scanner.nextLine();

        Usuario usuario = controlador.iniciarSesion(
                nombreUsuario, contrasenia);

        System.out.println("Bienvenido, " + usuario.getNombreUsuario());

        try (ColaReproduccion cola = menuBiblioteca.crearCola()) {
            if (usuario instanceof Administrador administrador) {
                menuAdministrador(administrador, cola);
            } else if (usuario instanceof UsuarioFinal usuarioFinal) {
                menuBiblioteca.mostrarListasPersonales(usuarioFinal);
                menuUsuarioFinal(usuarioFinal, cola);
            }
        }
    }

    // Menu del administrador
    private void menuAdministrador(Administrador administrador, ColaReproduccion cola) {

        String opcion;

        do {

            System.out.println("\n================================");
            System.out.println("       MENU ADMINISTRADOR");
            System.out.println("================================");
            System.out.println("1. Gestionar artistas");
            System.out.println("2. Gestionar albumes");
            System.out.println("3. Gestionar canciones");
            System.out.println("4. Consultar usuarios registrados");
            System.out.println("5. Cambiar contrasenia");
            System.out.println("6. Cerrar sesion");
            System.out.println("7. Buscar canciones");
            System.out.println("8. Reproduccion y cola");
            System.out.println("================================");
            System.out.print("Seleccione una opcion: ");

            opcion = scanner.nextLine();

            try {

                switch (opcion) {

                    case "1":
                        menuArtistas();
                        break;

                    case "2":
                        menuAlbumes();
                        break;

                    case "3":
                        menuCanciones();
                        break;

                    case "4":
                        for (Usuario usuario : controlador.listarUsuarios()) {
                            System.out.println(usuario);
                        }
                        break;

                    case "5":
                        cambiarContrasenia(administrador);
                        break;

                    case "6":
                        System.out.println("Sesion cerrada correctamente.");
                        break;

                    case "7":
                        buscarCancion();
                        break;

                    case "8":
                        menuBiblioteca.gestionarReproduccion(administrador, cola);
                        break;

                    default:
                        System.out.println("Opcion invalida.");
                }

            } catch (SQLException | RuntimeException e) {
                System.out.println("Error: " + e.getMessage());
            }

        } while (!opcion.equals("6"));
    }

    // Menu del usuario final
    private void menuUsuarioFinal(UsuarioFinal usuario, ColaReproduccion cola) {

        String opcion;

        do {

            System.out.println("\n================================");
            System.out.println("       MENU USUARIO FINAL");
            System.out.println("================================");
            System.out.println("Bienvenido: " + usuario.getNombreCompleto());
            System.out.printf("Saldo disponible: $%.2f%n", usuario.getSaldo());
            System.out.println("--------------------------------");
            System.out.println("1. Consultar catalogo musical");
            System.out.println("2. Comprar canciones");
            System.out.println("3. Mis canciones compradas");
            System.out.println("4. Mis listas de reproduccion");
            System.out.println("5. Buscar canciones");
            System.out.println("6. Calificar canciones");
            System.out.println("7. Consultar Top 3");
            System.out.println("8. Recargar saldo");
            System.out.println("9. Reproduccion y cola");
            System.out.println("10. Cambiar contrasenia");
            System.out.println("11. Cerrar sesion");
            System.out.println("================================");
            System.out.print("Seleccione una opcion: ");

            opcion = scanner.nextLine();

            try {

                switch (opcion) {

                    case "1":
                        listarCanciones();
                        break;

                    case "2":
                        seleccionarCancionParaCompra(usuario);
                        break;

                    case "3":
                        mostrarCancionesCompradas(usuario);
                        break;

                    case "4":
                        menuBiblioteca.gestionarListas(usuario);
                        break;

                    case "5":
                        buscarCancion();
                        break;

                    case "6":
                        menuBiblioteca.calificar(usuario);
                        break;

                    case "7":
                        menuBiblioteca.mostrarTop();
                        break;

                    case "8":
                        recargarSaldo(usuario);
                        break;

                    case "9":
                        menuBiblioteca.gestionarReproduccion(usuario, cola);
                        break;

                    case "10":
                        cambiarContrasenia(usuario);
                        break;

                    case "11":
                        System.out.println("Sesion cerrada correctamente.");
                        break;

                    default:
                        System.out.println("Opcion invalida.");
                }

            } catch (SQLException | RuntimeException e) {
                System.out.println("Error: " + e.getMessage());
            }

        } while (!opcion.equals("11"));
    }

    // Cambiar contrasenia del usuario
    private void cambiarContrasenia(Usuario usuario)
            throws SQLException {

        System.out.println("\n--- CAMBIO DE CONTRASENIA ---");

        System.out.print("Contrasenia actual: ");
        String contraseniaActual = scanner.nextLine();

        System.out.print("Nueva contrasenia: ");
        String nuevaContrasenia = scanner.nextLine();

        System.out.print("Confirmar nueva contrasenia: ");
        String confirmacion = scanner.nextLine();

        controlador.cambiarContrasenia(
                usuario.getNombreUsuario(),
                contraseniaActual,
                nuevaContrasenia,
                confirmacion
        );

        System.out.println("Contrasenia actualizada correctamente.");
    }

    // Menu para gestionar los artistas
    private void menuArtistas() throws SQLException {

        String opcion;

        do {

            System.out.println("\n===== GESTION DE ARTISTAS =====");
            System.out.println("1. Registrar artista");
            System.out.println("2. Listar artistas");
            System.out.println("3. Buscar artista");
            System.out.println("4. Actualizar artista");
            System.out.println("5. Eliminar artista");
            System.out.println("6. Regresar");
            System.out.print("Seleccione una opcion: ");

            opcion = scanner.nextLine();

            try {

                switch (opcion) {

                    case "1":
                        registrarArtista();
                        break;

                    case "2":
                        listarArtistas();
                        break;

                    case "3":
                        buscarArtista();
                        break;

                    case "4":
                        actualizarArtista();
                        break;

                    case "5":
                        eliminarArtista();
                        break;

                    case "6":
                        break;

                    default:
                        System.out.println("Opcion invalida.");
                }

            } catch (SQLException | RuntimeException e) {

                System.out.println("Error: " + e.getMessage());
            }

        } while (!opcion.equals("6"));
    }

    // Registrar un nuevo artista
    private void registrarArtista() throws SQLException {

        System.out.println("\n===== REGISTRAR ARTISTA =====");

        System.out.print("Nombre: ");
        String nombre = scanner.nextLine();

        System.out.print("Nacionalidad: ");
        String nacionalidad = scanner.nextLine();

        System.out.print("Tipo de artista (Solista/Banda): ");
        String tipoArtista = scanner.nextLine();

        controladorCatalogo.registrarArtista(
                nombre,
                nacionalidad,
                tipoArtista
        );

        System.out.println("Artista registrado correctamente.");
    }

    // Listar los artistas registrados
    private void listarArtistas() throws SQLException {

        System.out.println("\n===== LISTA DE ARTISTAS =====");

        ArrayList<Artista> artistas =
                controladorCatalogo.listarArtistas();

        if (artistas.isEmpty()) {

            System.out.println("No hay artistas registrados.");
            return;
        }

        for (Artista artista : artistas) {

            System.out.println(artista);
        }
    }

    // Buscar artistas por nombre
    private void buscarArtista() throws SQLException {

        System.out.println("\n===== BUSCAR ARTISTA =====");

        System.out.print("Nombre del artista: ");
        String nombre = scanner.nextLine();

        ArrayList<Artista> artistas =
                controladorCatalogo.buscarArtistasPorNombre(nombre);

        if (artistas.isEmpty()) {

            System.out.println("No se encontraron artistas.");
            return;
        }

        for (Artista artista : artistas) {

            System.out.println(artista);
        }
    }

    // Actualizar los datos de un artista
    private void actualizarArtista() throws SQLException {

        System.out.println("\n===== ACTUALIZAR ARTISTA =====");

        listarArtistas();

        System.out.print("ID del artista: ");
        int idArtista = Integer.parseInt(scanner.nextLine().trim());

        Artista artista = controladorCatalogo.buscarArtista(idArtista);

        System.out.println("Datos actuales: " + artista);

        System.out.print("Nuevo nombre: ");
        String nombre = scanner.nextLine();

        System.out.print("Nueva nacionalidad: ");
        String nacionalidad = scanner.nextLine();

        System.out.print("Nuevo tipo de artista (Solista/Banda): ");
        String tipoArtista = scanner.nextLine();

        controladorCatalogo.actualizarArtista(
                idArtista,
                nombre,
                nacionalidad,
                tipoArtista
        );

        System.out.println("Artista actualizado correctamente.");
    }

    // Eliminar un artista registrado
    private void eliminarArtista() throws SQLException {

        System.out.println("\n===== ELIMINAR ARTISTA =====");

        listarArtistas();

        System.out.print("ID del artista: ");
        int idArtista = Integer.parseInt(scanner.nextLine().trim());

        Artista artista = controladorCatalogo.buscarArtista(idArtista);

        System.out.println(artista);

        System.out.print("Confirma la eliminacion (S/N): ");
        String confirmacion = scanner.nextLine();

        if (confirmacion.equalsIgnoreCase("S")) {

            controladorCatalogo.eliminarArtista(idArtista);

            System.out.println("Artista eliminado correctamente.");

        } else {

            System.out.println("Operacion cancelada.");
        }
    }

    // Menu para gestionar los albumes
    private void menuAlbumes() throws SQLException {

        String opcion;

        do {

            System.out.println("\n===== GESTION DE ALBUMES =====");
            System.out.println("1. Registrar album");
            System.out.println("2. Listar albumes");
            System.out.println("3. Buscar album");
            System.out.println("4. Actualizar album");
            System.out.println("5. Eliminar album");
            System.out.println("6. Regresar");
            System.out.print("Seleccione una opcion: ");

            opcion = scanner.nextLine();

            try {

                switch (opcion) {

                    case "1":
                        registrarAlbum();
                        break;

                    case "2":
                        listarAlbumes();
                        break;

                    case "3":
                        buscarAlbum();
                        break;

                    case "4":
                        actualizarAlbum();
                        break;

                    case "5":
                        eliminarAlbum();
                        break;

                    case "6":
                        break;

                    default:
                        System.out.println("Opcion invalida.");
                }

            } catch (SQLException | RuntimeException e) {

                System.out.println("Error: " + e.getMessage());
            }

        } while (!opcion.equals("6"));
    }

    // Registrar un nuevo album
    private void registrarAlbum() throws SQLException {

        System.out.println("\n===== REGISTRAR ALBUM =====");

        if (controladorCatalogo.listarArtistas().isEmpty()) {

            System.out.println("Primero debe registrar un artista.");
            return;
        }

        System.out.print("Nombre del album: ");
        String nombre = scanner.nextLine();

        listarArtistas();

        System.out.print("ID del artista: ");
        int idArtista = Integer.parseInt(scanner.nextLine().trim());

        System.out.print("Fecha de lanzamiento (AAAA-MM-DD): ");
        LocalDate fechaLanzamiento = LocalDate.parse(scanner.nextLine());

        System.out.print("Ruta de la caratula: ");
        String caratula = scanner.nextLine();

        controladorCatalogo.registrarAlbum(
                nombre,
                idArtista,
                fechaLanzamiento,
                caratula
        );

        System.out.println("Album registrado correctamente.");
    }

    // Listar los albumes registrados
    private void listarAlbumes() throws SQLException {

        System.out.println("\n===== LISTA DE ALBUMES =====");

        ArrayList<Album> albumes =
                controladorCatalogo.listarAlbumes();

        if (albumes.isEmpty()) {

            System.out.println("No hay albumes registrados.");
            return;
        }

        for (Album album : albumes) {

            System.out.println(album);
        }
    }

    // Buscar albumes por nombre
    private void buscarAlbum() throws SQLException {

        System.out.println("\n===== BUSCAR ALBUM =====");

        System.out.print("Nombre del album: ");
        String nombre = scanner.nextLine();

        ArrayList<Album> albumes =
                controladorCatalogo.buscarAlbumesPorNombre(nombre);

        if (albumes.isEmpty()) {

            System.out.println("No se encontraron albumes.");
            return;
        }

        for (Album album : albumes) {

            System.out.println(album);
        }
    }

    // Actualizar los datos de un album
    private void actualizarAlbum() throws SQLException {

        System.out.println("\n===== ACTUALIZAR ALBUM =====");

        listarAlbumes();

        System.out.print("ID del album: ");
        int idAlbum = Integer.parseInt(scanner.nextLine().trim());

        Album album = controladorCatalogo.buscarAlbum(idAlbum);

        System.out.println("Datos actuales: " + album);

        System.out.print("Nuevo nombre: ");
        String nombre = scanner.nextLine();

        listarArtistas();

        System.out.print("ID del artista: ");
        int idArtista = Integer.parseInt(scanner.nextLine().trim());

        System.out.print("Nueva fecha de lanzamiento (AAAA-MM-DD): ");
        LocalDate fechaLanzamiento = LocalDate.parse(scanner.nextLine());

        System.out.print("Nueva ruta de la caratula: ");
        String caratula = scanner.nextLine();

        controladorCatalogo.actualizarAlbum(
                idAlbum,
                nombre,
                idArtista,
                fechaLanzamiento,
                caratula
        );

        System.out.println("Album actualizado correctamente.");
    }

    // Eliminar un album registrado
    private void eliminarAlbum() throws SQLException {

        System.out.println("\n===== ELIMINAR ALBUM =====");

        listarAlbumes();

        System.out.print("ID del album: ");
        int idAlbum = Integer.parseInt(scanner.nextLine().trim());

        Album album = controladorCatalogo.buscarAlbum(idAlbum);

        System.out.println(album);

        System.out.print("Confirma la eliminacion (S/N): ");
        String confirmacion = scanner.nextLine();

        if (confirmacion.equalsIgnoreCase("S")) {

            controladorCatalogo.eliminarAlbum(idAlbum);

            System.out.println("Album eliminado correctamente.");

        } else {

            System.out.println("Operacion cancelada.");
        }
    }

    // Menu para gestionar las canciones
    private void menuCanciones() throws SQLException {

        String opcion;

        do {

            System.out.println("\n===== GESTION DE CANCIONES =====");
            System.out.println("1. Registrar cancion");
            System.out.println("2. Listar canciones");
            System.out.println("3. Buscar cancion");
            System.out.println("4. Actualizar cancion");
            System.out.println("5. Retirar cancion del catalogo");
            System.out.println("6. Reincorporar cancion al catalogo");
            System.out.println("7. Regresar");
            System.out.print("Seleccione una opcion: ");

            opcion = scanner.nextLine();

            try {

                switch (opcion) {

                    case "1":
                        registrarCancion();
                        break;

                    case "2":
                        listarCanciones();
                        break;

                    case "3":
                        buscarCancion();
                        break;

                    case "4":
                        actualizarCancion();
                        break;

                    case "5":
                        retirarCancion();
                        break;

                    case "6":
                        reincorporarCancion();
                        break;

                    case "7":
                        break;

                    default:
                        System.out.println("Opcion invalida.");
                }

            } catch (SQLException | RuntimeException e) {

                System.out.println("Error: " + e.getMessage());
            }

        } while (!opcion.equals("7"));
    }

    // Registrar una nueva cancion
    private void registrarCancion() throws SQLException {

        System.out.println("\n===== REGISTRAR CANCION =====");

        if (controladorCatalogo.listarArtistas().isEmpty()) {

            System.out.println("Primero debe registrar un artista.");
            return;
        }

        System.out.print("Nombre de la cancion: ");
        String nombre = scanner.nextLine();

        System.out.print("Genero musical: ");
        String genero = scanner.nextLine();

        listarArtistas();

        System.out.print("ID del artista: ");
        int idArtista = Integer.parseInt(scanner.nextLine().trim());

        System.out.print("ID del compositor: ");
        int idCompositor = Integer.parseInt(scanner.nextLine().trim());

        System.out.print("Fecha de lanzamiento (AAAA-MM-DD): ");
        LocalDate fechaLanzamiento = LocalDate.parse(scanner.nextLine());

        listarAlbumes();

        System.out.print("ID del album (0 si no tiene): ");
        int idAlbum = Integer.parseInt(scanner.nextLine().trim());

        System.out.print("Precio en dolares: ");
        double precio = Double.parseDouble(scanner.nextLine().trim());

        System.out.print("Ruta del archivo de audio: ");
        String rutaAudio = scanner.nextLine();

        controladorCatalogo.registrarCancion(
                nombre,
                genero,
                idArtista,
                idCompositor,
                fechaLanzamiento,
                idAlbum,
                precio,
                rutaAudio
        );

        System.out.println("Cancion registrada correctamente.");
        System.out.println("Cancion agregada al catalogo musical.");
    }

    // Solicitar el monto de la recarga
    private void recargarSaldo(UsuarioFinal usuario) throws SQLException {
        System.out.print("Monto a recargar en dolares: ");
        String entrada = scanner.nextLine().trim().replace(',', '.');

        BigDecimal monto;
        try {
            monto = new BigDecimal(entrada);
        } catch (NumberFormatException error) {
            System.out.println("Ingresa un monto valido, por ejemplo 2.50.");
            return;
        }

        controlador.recargarSaldo(usuario, monto);
        System.out.printf("Recarga registrada. Saldo disponible: $%.2f%n",
                usuario.getSaldo());
    }

    // Mostrar la coleccion de canciones del usuario actual
    private void mostrarCancionesCompradas(UsuarioFinal usuario)
            throws SQLException {
        ArrayList<Cancion> canciones = controlador.listarCompras(usuario);

        System.out.println("\n===== MIS CANCIONES COMPRADAS =====");

        if (canciones.isEmpty()) {
            System.out.println("Todavia no has comprado canciones.");
            return;
        }

        for (Cancion cancion : canciones) {
            System.out.printf("%d. %s - %s%n",
                    cancion.getIdCancion(),
                    cancion.getNombre(),
                    cancion.getArtista().getNombre());
        }
    }

    // Mostrar las canciones del catalogo y validar la seleccion para la compra
    private void seleccionarCancionParaCompra(UsuarioFinal usuario)
            throws SQLException {
        ArrayList<Cancion> canciones = controladorCatalogo.listarCanciones();

        if (canciones.isEmpty()) {
            System.out.println("No hay canciones en el catalogo.");
            return;
        }

        for (Cancion cancion : canciones) {
            System.out.printf("%d. %s ($%.2f)%n",
                    cancion.getIdCancion(),
                    cancion.getNombre(),
                    cancion.getPrecio());
        }

        System.out.print("ID de la cancion (0 para regresar): ");
        int idCancion = Integer.parseInt(scanner.nextLine().trim());

        if (idCancion == 0) {
            return;
        }

        for (Cancion cancion : canciones) {
            if (cancion.getIdCancion() == idCancion) {
                controlador.comprarCancion(usuario, idCancion);
                System.out.printf("Compra registrada. Saldo disponible: $%.2f%n",
                        usuario.getSaldo());
                return;
            }
        }

        System.out.println("Ese ID no aparece en el catalogo.");
    }

    // Listar las canciones del catalogo
    private void listarCanciones() throws SQLException {

        System.out.println("\n===== CATALOGO MUSICAL =====");

        ArrayList<Cancion> canciones =
                controladorCatalogo.listarCanciones();

        if (canciones.isEmpty()) {

            System.out.println("No hay canciones en el catalogo.");
            return;
        }

        for (Cancion cancion : canciones) {

            System.out.println(cancion);
        }
    }

    // Buscar canciones por nombre, genero o artista
    private void buscarCancion() throws SQLException {

        System.out.println("\n===== BUSCAR CANCION =====");
        System.out.println("1. Buscar por nombre");
        System.out.println("2. Buscar por genero");
        System.out.println("3. Buscar por artista");
        System.out.print("Seleccione una opcion: ");

        String opcion = scanner.nextLine();

        ArrayList<Cancion> canciones;

        switch (opcion) {

            case "1":

                System.out.print("Nombre de la cancion: ");
                String nombre = scanner.nextLine();

                canciones = controladorCatalogo
                        .buscarCancionesPorNombre(nombre);

                break;

            case "2":

                System.out.print("Genero musical: ");
                String genero = scanner.nextLine();

                canciones = controladorCatalogo
                        .buscarCancionesPorGenero(genero);

                break;

            case "3":

                listarArtistas();

                System.out.print("ID del artista: ");
                int idArtista = Integer.parseInt(scanner.nextLine().trim());

                canciones = controladorCatalogo
                        .buscarCancionesPorArtista(idArtista);

                break;

            default:

                System.out.println("Opcion invalida.");
                return;
        }

        if (canciones.isEmpty()) {

            System.out.println("No se encontraron canciones.");
            return;
        }

        for (Cancion cancion : canciones) {

            System.out.println(cancion);
        }
    }

    // Actualizar los datos de una cancion
    private void actualizarCancion() throws SQLException {

        System.out.println("\n===== ACTUALIZAR CANCION =====");

        listarCanciones();

        System.out.print("ID de la cancion: ");
        int idCancion = Integer.parseInt(scanner.nextLine().trim());

        Cancion cancion = controladorCatalogo.buscarCancion(idCancion);

        System.out.println("Datos actuales: " + cancion);

        System.out.print("Nuevo nombre: ");
        String nombre = scanner.nextLine();

        System.out.print("Nuevo genero musical: ");
        String genero = scanner.nextLine();

        listarArtistas();

        System.out.print("ID del artista: ");
        int idArtista = Integer.parseInt(scanner.nextLine().trim());

        System.out.print("ID del compositor: ");
        int idCompositor = Integer.parseInt(scanner.nextLine().trim());

        System.out.print("Fecha de lanzamiento (AAAA-MM-DD): ");
        LocalDate fechaLanzamiento = LocalDate.parse(scanner.nextLine());

        listarAlbumes();

        System.out.print("ID del album (0 si no tiene): ");
        int idAlbum = Integer.parseInt(scanner.nextLine().trim());

        System.out.print("Nuevo precio en dolares: ");
        double precio = Double.parseDouble(scanner.nextLine().trim());

        System.out.print("Nueva ruta del archivo de audio: ");
        String rutaAudio = scanner.nextLine();

        controladorCatalogo.actualizarCancion(
                idCancion,
                nombre,
                genero,
                idArtista,
                idCompositor,
                fechaLanzamiento,
                idAlbum,
                precio,
                rutaAudio
        );

        System.out.println("Cancion actualizada correctamente.");
    }

    // Retirar una cancion del catalogo
    private void retirarCancion() throws SQLException {

        System.out.println("\n===== RETIRAR CANCION =====");

        listarCanciones();

        System.out.print("ID de la cancion: ");
        int idCancion = Integer.parseInt(scanner.nextLine().trim());

        Cancion cancion = controladorCatalogo.buscarCancion(idCancion);

        System.out.println(cancion);

        System.out.print("Confirma retirar la cancion (S/N): ");
        String confirmacion = scanner.nextLine();

        if (confirmacion.equalsIgnoreCase("S")) {

            controladorCatalogo.retirarCancion(idCancion);

            System.out.println("Cancion retirada correctamente.");

        } else {

            System.out.println("Operacion cancelada.");
        }
    }

    // Reincorporar una cancion al catalogo
    private void reincorporarCancion() throws SQLException {

        System.out.println("\n===== REINCORPORAR CANCION =====");

        System.out.print("ID de la cancion retirada: ");
        int idCancion = Integer.parseInt(scanner.nextLine().trim());

        Cancion cancion = controladorCatalogo.buscarCancion(idCancion);

        System.out.println(cancion);

        System.out.print("Confirma reincorporar la cancion (S/N): ");
        String confirmacion = scanner.nextLine();

        if (confirmacion.equalsIgnoreCase("S")) {

            controladorCatalogo.reincorporarCancion(idCancion);

            System.out.println("Cancion reincorporada correctamente.");

        } else {

            System.out.println("Operacion cancelada.");
        }
    }
}
