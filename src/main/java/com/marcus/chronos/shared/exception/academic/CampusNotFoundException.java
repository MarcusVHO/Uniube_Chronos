package com.marcus.chronos.shared.exception.academic;

public class CampusNotFoundException extends RuntimeException {

    public CampusNotFoundException() {
        super("Campus não encontrado");
    }
}
