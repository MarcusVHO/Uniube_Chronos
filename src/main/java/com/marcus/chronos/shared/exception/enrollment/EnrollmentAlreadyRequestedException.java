package com.marcus.chronos.shared.exception.enrollment;

public class EnrollmentAlreadyRequestedException extends RuntimeException {

    public EnrollmentAlreadyRequestedException() {
        super("Você já solicitou ou já acompanha esta turma");
    }
}
