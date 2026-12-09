package com.marcus.chronos.shared.exception.academic;

public class DisciplineNotFoundException extends RuntimeException {

    public DisciplineNotFoundException() {
        super("Disciplina não encontrada");
    }
}
