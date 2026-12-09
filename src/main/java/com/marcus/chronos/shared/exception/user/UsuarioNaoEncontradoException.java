package com.marcus.chronos.shared.exception.user;

public class UsuarioNaoEncontradoException extends RuntimeException {

    public UsuarioNaoEncontradoException(Long id) {
        super("Usuário não encontrado: id " + id);
    }
}
