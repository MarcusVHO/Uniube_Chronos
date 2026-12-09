package com.marcus.chronos.shared.exception.auth;

public class InvalidPasswordResetTokenException extends RuntimeException {

    public InvalidPasswordResetTokenException() {
        super("Token de redefinição inválido, expirado ou já utilizado");
    }
}
