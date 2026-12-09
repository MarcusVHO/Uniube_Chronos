package com.marcus.chronos.shared.exception.response;

public record ErrorResponse(String mensagem, String descricao, int status) {
}
