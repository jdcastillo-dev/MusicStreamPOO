package cr.ac.ucenfotec.dl;

import cr.ac.ucenfotec.bl.entities.Usuario;
import java.sql.SQLException;
import java.util.ArrayList;
import java.math.BigDecimal;

public interface UsuarioDAO {

    void registrar(Usuario usuario) throws SQLException;

    Usuario buscarPorNombreUsuario(String nombreUsuario)
            throws SQLException;

    Usuario buscarPorCorreo(String correoElectronico)
            throws SQLException;

    boolean existeAdministrador() throws SQLException;

    boolean autenticar(String nombreUsuario, String contrasenia)
            throws SQLException;

    void actualizarContrasenia(String nombreUsuario, String nuevaContrasenia)
            throws SQLException;

    ArrayList<Usuario> listarUsuarios() throws SQLException;

    boolean existeCedula(String cedula) throws SQLException;

    BigDecimal recargarSaldo(int idUsuario, BigDecimal monto) throws SQLException;
}
