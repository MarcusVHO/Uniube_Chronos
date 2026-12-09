package com.marcus.chronos.shared.exception.academic;

public class SubjectAlreadyRegisteredException extends RuntimeException {

    public SubjectAlreadyRegisteredException() {
        super("Matéria já cadastrada");
    }
}
