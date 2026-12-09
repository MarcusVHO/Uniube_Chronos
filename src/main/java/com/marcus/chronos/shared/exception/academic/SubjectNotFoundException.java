package com.marcus.chronos.shared.exception.academic;

public class SubjectNotFoundException extends RuntimeException {

    public SubjectNotFoundException() {
        super("Matéria não encontrada");
    }
}
