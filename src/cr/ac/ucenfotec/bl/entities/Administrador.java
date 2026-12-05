package cr.ac.ucenfotec.bl.entities;

public class Administrador extends Usuario {

    // Metodos
    // Constructor
    public Administrador(String correoElectronico,
                         String nombreUsuario,
                         String contrasenia) {

        super(correoElectronico, nombreUsuario, contrasenia);
    }

    // Constructor para recuperar administradores desde la base de datos
    public Administrador(String correoElectronico,
                         String nombreUsuario) {

        super(correoElectronico, nombreUsuario);
    }

    // toString
    @Override
    public String toString() {
        return "Administrador{" +
                "idUsuario=" + getIdUsuario() +
                ", correoElectronico='" + getCorreoElectronico() + '\'' +
                ", nombreUsuario='" + getNombreUsuario() + '\'' +
                '}';
    }
}