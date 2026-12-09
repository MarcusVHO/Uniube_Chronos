package com.marcus.chronos.shared.exception.academic;

public class CampusAlreadyRegisteredException extends RuntimeException {

    public CampusAlreadyRegisteredException() {
        super("Campus já cadastrado nesta cidade");
    }
}
