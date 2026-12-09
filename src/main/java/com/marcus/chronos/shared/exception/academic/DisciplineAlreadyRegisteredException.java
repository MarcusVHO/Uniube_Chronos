package com.marcus.chronos.shared.exception.academic;

public class DisciplineAlreadyRegisteredException extends RuntimeException {

    public DisciplineAlreadyRegisteredException() {
        super("Disciplina já cadastrada para esta matéria, campus e tipo");
    }
}
