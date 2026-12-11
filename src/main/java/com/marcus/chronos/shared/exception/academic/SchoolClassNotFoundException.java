package com.marcus.chronos.shared.exception.academic;

public class SchoolClassNotFoundException extends RuntimeException {

    public SchoolClassNotFoundException() {
        super("Turma não encontrada");
    }
}
