package com.marcus.chronos.shared.connector;

import org.springframework.stereotype.Component;

import java.util.Optional;

/** Provisório: enquanto não há login, ninguém é identificado. Será substituído pela leitura do JWT. */
@Component
public class AnonymousCurrentUserProvider implements CurrentUserProvider {

    @Override
    public Optional<Long> currentUserId() {
        return Optional.empty();
    }
}
