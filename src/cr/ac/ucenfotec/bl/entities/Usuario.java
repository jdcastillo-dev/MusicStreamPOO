package cr.ac.ucenfotec.bl.entities;

public abstract class Usuario {

    // Atributos
    private int idUsuario;
    private String correoElectronico;
    private String nombreUsuario;
    private String contrasenia;

    // Metodos
    // Constructor
    public Usuario(String correoElectronico,
                   String nombreUsuario,
                   String contrasenia) {

        setCorreoElectronico(correoElectronico);
        setNombreUsuario(nombreUsuario);
        setContrasenia(contrasenia);
    }

    // Constructor para recuperar usuarios desde la base de datos
    protected Usuario(String correoElectronico,
                      String nombreUsuario) {

        setCorreoElectronico(correoElectronico);
        setNombreUsuario(nombreUsuario);
    }

    // Getters
    public int getIdUsuario() {
        return idUsuario;
    }

    public String getCorreoElectronico() {
        return correoElectronico;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public String getContrasenia() {
        return contrasenia;
    }

    // Setters
    public void setIdUsuario(int idUsuario) {

        if (idUsuario <= 0) {

            throw new IllegalArgumentException(
                    "El ID del usuario debe ser mayor a cero.");
        }

        this.idUsuario = idUsuario;
    }

    public void setCorreoElectronico(String correoElectronico) {

        if (correoElectronico == null ||
                correoElectronico.isBlank()) {

            throw new IllegalArgumentException(
                    "El correo electrónico no puede estar vacío.");
        }

        this.correoElectronico = correoElectronico;
    }

    public void setNombreUsuario(String nombreUsuario) {

        if (nombreUsuario == null ||
                nombreUsuario.isBlank()) {

            throw new IllegalArgumentException(
                    "El nombre de usuario no puede estar vacío.");
        }

        this.nombreUsuario = nombreUsuario;
    }

    public void setContrasenia(String contrasenia) {

        if (contrasenia == null ||
                !contrasenia.matches(
                        "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)" +
                                "(?=.*[^a-zA-Z0-9\\s])\\S{8,12}$")) {

            throw new IllegalArgumentException(
                    "La contraseña debe tener entre 8 y 12 caracteres, " +
                            "una mayúscula, una minúscula, " +
                            "un número y un carácter especial.");
        }

        this.contrasenia = contrasenia;
    }

    // toString
    @Override
    public String toString() {
        return "Usuario{" +
                "idUsuario=" + idUsuario +
                ", correoElectronico='" + correoElectronico + '\'' +
                ", nombreUsuario='" + nombreUsuario + '\'' +
                '}';
    }
}