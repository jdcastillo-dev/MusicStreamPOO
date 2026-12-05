package cr.ac.ucenfotec.bl.entities;

import java.time.LocalDate;
import java.util.ArrayList;

public class UsuarioFinal extends Usuario {

    // Atributos
    private String nombreCompleto;
    private LocalDate fechaNacimiento;
    private String nacionalidad;
    private String cedula;
    private String avatar;
    private double saldo;
    private ArrayList<Cancion> cancionesCompradas;
    private ArrayList<ListaReproduccion> listasReproduccion;

    // Metodos
    // Constructor
    public UsuarioFinal(String correoElectronico,
                        String nombreUsuario,
                        String contrasenia,
                        String nombreCompleto,
                        LocalDate fechaNacimiento,
                        String nacionalidad,
                        String cedula,
                        String avatar) {

        super(correoElectronico, nombreUsuario, contrasenia);

        setNombreCompleto(nombreCompleto);
        setFechaNacimiento(fechaNacimiento);
        setNacionalidad(nacionalidad);
        setCedula(cedula);
        setAvatar(avatar);
        this.saldo = 4.99;
        this.cancionesCompradas = new ArrayList<>();
        this.listasReproduccion = new ArrayList<>();
    }

    // Constructor super
    public UsuarioFinal(String correoElectronico,
                        String nombreUsuario,
                        String contrasenia,
                        String nombreCompleto,
                        LocalDate fechaNacimiento,
                        String nacionalidad,
                        String cedula,
                        String avatar,
                        double saldo,
                        ArrayList<Cancion> cancionesCompradas,
                        ArrayList<ListaReproduccion> listasReproduccion) {

        super(correoElectronico, nombreUsuario, contrasenia);

        setNombreCompleto(nombreCompleto);
        setFechaNacimiento(fechaNacimiento);
        setNacionalidad(nacionalidad);
        setCedula(cedula);
        setAvatar(avatar);

        setSaldo(saldo);
        setCancionesCompradas(cancionesCompradas);
        setListasReproduccion(listasReproduccion);
    }

    // Constructor para recuperar usuarios desde la base de datos
    public UsuarioFinal(String correoElectronico,
                        String nombreUsuario,
                        String nombreCompleto,
                        LocalDate fechaNacimiento,
                        String nacionalidad,
                        String cedula,
                        String avatar,
                        double saldo) {

        super(correoElectronico, nombreUsuario);

        setNombreCompleto(nombreCompleto);
        setFechaNacimiento(fechaNacimiento);
        setNacionalidad(nacionalidad);
        setCedula(cedula);
        setAvatar(avatar);
        setSaldo(saldo);

        this.cancionesCompradas = new ArrayList<>();
        this.listasReproduccion = new ArrayList<>();
    }

    // Getters
    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public String getNacionalidad() {
        return nacionalidad;
    }

    public String getCedula() {
        return cedula;
    }

    public String getAvatar() {
        return avatar;
    }

    public double getSaldo() {
        return saldo;
    }

    public ArrayList<Cancion> getCancionesCompradas() {
        return new ArrayList<>(cancionesCompradas);
    }

    public ArrayList<ListaReproduccion> getListasReproduccion() {
        return new ArrayList<>(listasReproduccion);
    }

    // Setters
    public void setNombreCompleto(String nombreCompleto) {

        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre completo no puede estar vacío.");
        }

        this.nombreCompleto = nombreCompleto;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {

        if (fechaNacimiento == null ||
                fechaNacimiento.isAfter(LocalDate.now().minusYears(18))) {

            throw new IllegalArgumentException(
                    "El usuario debe ser mayor de edad.");
        }

        this.fechaNacimiento = fechaNacimiento;
    }

    public void setNacionalidad(String nacionalidad) {

        if (nacionalidad == null || nacionalidad.isBlank()) {
            throw new IllegalArgumentException(
                    "La nacionalidad no puede estar vacia.");
        }

        String[] nacionalidadesPermitidas = {
                "Costa Rica",
                "Panama",
                "Guatemala",
                "Honduras",
                "El Salvador",
                "Nicaragua"
        };

        for (String pais : nacionalidadesPermitidas) {

            if (pais.equalsIgnoreCase(nacionalidad.trim())) {
                this.nacionalidad = pais;
                return;
            }
        }

        throw new IllegalArgumentException(
                "La nacionalidad no esta permitida.");
    }

    public void setCedula(String cedula) {

        if (cedula == null || cedula.isBlank()) {
            throw new IllegalArgumentException(
                    "La cédula no puede estar vacía.");
        }

        this.cedula = cedula;
    }

    public void setAvatar(String avatar) {

        if (avatar == null || avatar.isBlank()) {
            this.avatar = "default.png";
        } else {
            this.avatar = avatar;
        }
    }

    public void setSaldo(double saldo) {

        if (!Double.isFinite(saldo) || saldo < 0) {
            throw new IllegalArgumentException(
                    "El saldo debe ser un número válido y no negativo.");
        }

        this.saldo = saldo;
    }

    // Recargar saldo del usuario
    public void recargarSaldo(double monto) {

        if (!Double.isFinite(monto) || monto <= 0) {
            throw new IllegalArgumentException(
                    "El monto de recarga debe ser mayor a cero.");
        }

        if (Math.abs(monto * 100 -
                Math.rint(monto * 100)) > 0.000001) {
            throw new IllegalArgumentException(
                    "El monto debe tener máximo dos decimales.");
        }

        double nuevoSaldo = Math.round(
                (saldo + monto) * 100.0) / 100.0;

        setSaldo(nuevoSaldo);
    }

    public void setCancionesCompradas(
            ArrayList<Cancion> cancionesCompradas) {

        if (cancionesCompradas == null) {
            throw new IllegalArgumentException(
                    "La lista de canciones no puede ser nula.");
        }

        this.cancionesCompradas =
                new ArrayList<>(cancionesCompradas);
    }

    public void setListasReproduccion(
            ArrayList<ListaReproduccion> listasReproduccion) {

        if (listasReproduccion == null) {
            throw new IllegalArgumentException(
                    "La lista de reproducción no puede ser nula.");
        }

        this.listasReproduccion =
                new ArrayList<>(listasReproduccion);
    }

    // Agregar una canción comprada
    public void agregarCancionComprada(Cancion cancion) {

        if (cancion == null) {
            throw new IllegalArgumentException(
                    "La canción no puede ser nula.");
        }

        if (cancionesCompradas.contains(cancion)) {
            throw new IllegalArgumentException(
                    "El usuario ya compró esta canción.");
        }

        double precio = cancion.getPrecio();

        if (saldo < precio) {
            throw new IllegalArgumentException(
                    "Saldo insuficiente para comprar la canción.");
        }

        // Descontar el precio
        setSaldo(Math.round((saldo - precio) * 100.0) / 100.0);

        // Registrar la canción comprada
        cancionesCompradas.add(cancion);
    }

    // Agregar una lista de reproducción
    public void agregarListaReproduccion(
            ListaReproduccion lista) {

        if (lista == null) {
            throw new IllegalArgumentException(
                    "La lista de reproducción no puede ser nula.");
        }

        if (listasReproduccion.contains(lista)) {
            throw new IllegalArgumentException(
                    "La lista de reproducción ya está agregada.");
        }

        listasReproduccion.add(lista);
    }

    // toString
    @Override
    public String toString() {
        return "UsuarioFinal{" +
                "idUsuario=" + getIdUsuario() +
                ", nombreCompleto='" + nombreCompleto + '\'' +
                ", fechaNacimiento=" + fechaNacimiento +
                ", nacionalidad='" + nacionalidad + '\'' +
                ", cedula='" + cedula + '\'' +
                ", avatar='" + avatar + '\'' +
                ", saldo=" + saldo +
                ", cancionesCompradas=" + cancionesCompradas.size() +
                ", listasReproduccion=" + listasReproduccion.size() +
                ", nombreUsuario='" + getNombreUsuario() + '\'' +
                '}';
    }
}