package com.marcus.chronos.shared.exception.academic;

public class ProfessorLinkAlreadyRegisteredException extends RuntimeException {

    public ProfessorLinkAlreadyRegisteredException() {
        super("Vínculo já cadastrado");
    }
}
