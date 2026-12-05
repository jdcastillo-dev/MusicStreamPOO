package cr.ac.ucenfotec.utils;

import java.security.SecureRandom;
import java.security.MessageDigest;
import java.security.GeneralSecurityException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class SeguridadContrasenia {

    private static final int ITERACIONES = 600000;
    private static final int LONGITUD_HASH = 256;

    // Generar hash de la contrasenia
    public static String generarHash(String contrasenia) {

        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);

        byte[] hash = calcularHash(contrasenia, salt);

        return Base64.getEncoder().encodeToString(salt)
                + ":" +
                Base64.getEncoder().encodeToString(hash);
    }

    // Verificar la contrasenia
    public static boolean verificarContrasenia(
            String contrasenia, String hashGuardado) {

        if (contrasenia == null || hashGuardado == null) {
            return false;
        }

        try {
            String[] partes = hashGuardado.split(":");

            if (partes.length != 2) {
                return false;
            }

            byte[] salt = Base64.getDecoder().decode(partes[0]);
            byte[] hashOriginal = Base64.getDecoder().decode(partes[1]);

            byte[] hashCalculado = calcularHash(contrasenia, salt);

            return MessageDigest.isEqual(
                    hashOriginal, hashCalculado);

        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    // Calcular hash mediante PBKDF2
    private static byte[] calcularHash(
            String contrasenia, byte[] salt) {

        PBEKeySpec especificacion = new PBEKeySpec(
                contrasenia.toCharArray(),
                salt,
                ITERACIONES,
                LONGITUD_HASH);

        try {
            SecretKeyFactory fabrica =
                    SecretKeyFactory.getInstance(
                            "PBKDF2WithHmacSHA256");

            return fabrica.generateSecret(
                    especificacion).getEncoded();

        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(
                    "Error al proteger la contrasenia.", e);
        } finally {
            especificacion.clearPassword();
        }
    }
}
