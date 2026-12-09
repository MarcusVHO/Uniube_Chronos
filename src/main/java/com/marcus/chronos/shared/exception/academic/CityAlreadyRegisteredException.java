package com.marcus.chronos.shared.exception.academic;

public class CityAlreadyRegisteredException extends RuntimeException {

    public CityAlreadyRegisteredException() {
        super("Cidade já cadastrada");
    }
}
