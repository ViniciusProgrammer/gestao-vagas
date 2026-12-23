package br.ufrn.imd.gestao_vagas.security;

import java.nio.charset.StandardCharsets;

/** O BCrypt so considera os primeiros 72 bytes da senha. */
public final class PasswordPolicy {

    private PasswordPolicy() {
    }

    public static void check(String password) {
        if (!fits(password)) {
            throw new IllegalArgumentException("A senha é longa demais (máximo de 72 bytes).");
        }
    }

    public static boolean fits(String password) {
        return password.getBytes(StandardCharsets.UTF_8).length <= 72;
    }
}
