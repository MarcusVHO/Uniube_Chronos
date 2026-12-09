package com.marcus.chronos.shared.exception.user;

public class UserNotFoundException extends RuntimeException {

    public UserNotFoundException(Long id) {
        super("Usuário não encontrado: id " + id);
    }
}
