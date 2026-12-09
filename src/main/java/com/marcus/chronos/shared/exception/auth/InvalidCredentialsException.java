package com.marcus.chronos.shared.exception.auth;

public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException() {
        super("RA ou senha inválidos");
    }
}
