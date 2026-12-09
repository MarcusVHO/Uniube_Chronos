package com.marcus.chronos.shared.exception;

public class RaJaCadastradoException extends RuntimeException {

    public RaJaCadastradoException() {
        super("RA já cadastrado");
    }
}
