package com.poseidon.aquagest.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

/** Reglas de contraseña y utilidades para tokens de recuperación. */
public final class PasswordPolicy {

    private PasswordPolicy() {}

    /** @return mensaje de error, o null si la contraseña es válida. */
    public static String validar(String password, String confirmacion) {
        if (password == null || password.length() < 8) {
            return "La contraseña debe tener al menos 8 caracteres.";
        }
        if (password.length() > 72) { // límite de BCrypt
            return "La contraseña no puede superar 72 caracteres.";
        }
        if (!password.matches(".*[A-Za-z].*") || !password.matches(".*\\d.*")) {
            return "La contraseña debe incluir al menos una letra y un número.";
        }
        if (confirmacion != null && !password.equals(confirmacion)) {
            return "Las contraseñas no coinciden.";
        }
        return null;
    }

    /** Los tokens se guardan como SHA-256: si la BD se filtra, los enlaces no sirven. */
    public static String hashToken(String token) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
