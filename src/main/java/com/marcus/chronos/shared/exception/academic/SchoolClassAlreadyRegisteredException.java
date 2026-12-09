package com.marcus.chronos.shared.exception.academic;

public class SchoolClassAlreadyRegisteredException extends RuntimeException {

    public SchoolClassAlreadyRegisteredException() {
        super("Turma já cadastrada nesta disciplina e período");
    }
}
