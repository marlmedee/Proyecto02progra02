package proyecto02progra02.datos;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class Seguridad {
    private static final int ITERACIONES = 60000;
    private static final int BITS = 256;
    private static final SecureRandom RANDOM = new SecureRandom();

    private Seguridad() {
    }

    public static byte[] nuevaSal() {
        byte[] sal = new byte[16];
        RANDOM.nextBytes(sal);
        return sal;
    }

    public static byte[] hash(String contrasena, byte[] sal) {
        try {
            KeySpec spec = new PBEKeySpec(contrasena.toCharArray(), sal, ITERACIONES, BITS);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo proteger la contraseña", e);
        }
    }

    public static boolean verificar(String contrasena, byte[] sal, byte[] hashGuardado) {
        return MessageDigest.isEqual(hash(contrasena, sal), hashGuardado);
    }

    public static boolean largoMinimo(String c) {
        return c.length() >= 8;
    }

    public static boolean tieneMayuscula(String c) {
        return c.chars().anyMatch(Character::isUpperCase);
    }

    public static boolean tieneMinuscula(String c) {
        return c.chars().anyMatch(Character::isLowerCase);
    }

    public static boolean tieneNumero(String c) {
        return c.chars().anyMatch(Character::isDigit);
    }

    public static boolean tieneSimbolo(String c) {
        return c.chars().anyMatch(ch -> !Character.isLetterOrDigit(ch) && !Character.isWhitespace(ch));
    }

    public static boolean esValida(String c) {
        return largoMinimo(c) && tieneMayuscula(c) && tieneMinuscula(c) && tieneNumero(c) && tieneSimbolo(c);
    }
}
