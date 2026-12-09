package com.marcus.chronos.shared.exception.user;

public class RaJaCadastradoException extends RuntimeException {

    public RaJaCadastradoException() {
        super("RA já cadastrado");
    }
}
