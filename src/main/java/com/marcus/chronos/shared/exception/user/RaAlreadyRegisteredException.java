package com.marcus.chronos.shared.exception.user;

public class RaAlreadyRegisteredException extends RuntimeException {

    public RaAlreadyRegisteredException() {
        super("RA já cadastrado");
    }
}
