package com.marcus.chronos.shared.exception.academic;

public class CityNotFoundException extends RuntimeException {

    public CityNotFoundException() {
        super("Cidade não encontrada");
    }
}
