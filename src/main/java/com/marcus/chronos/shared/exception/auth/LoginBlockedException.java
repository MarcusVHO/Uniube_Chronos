package com.marcus.chronos.shared.exception.auth;

public class LoginBlockedException extends RuntimeException {

    public LoginBlockedException() {
        super("Muitas tentativas. Tente novamente em alguns minutos");
    }
}
