package com.marcus.chronos.shared.exception.enrollment;

public class EnrollmentNotFoundException extends RuntimeException {

    public EnrollmentNotFoundException() {
        super("Acompanhamento não encontrado");
    }
}
