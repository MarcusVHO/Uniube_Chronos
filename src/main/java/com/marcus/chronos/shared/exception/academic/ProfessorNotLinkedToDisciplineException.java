package com.marcus.chronos.shared.exception.academic;

public class ProfessorNotLinkedToDisciplineException extends RuntimeException {

    public ProfessorNotLinkedToDisciplineException() {
        super("Professor não está vinculado à disciplina da turma");
    }
}
