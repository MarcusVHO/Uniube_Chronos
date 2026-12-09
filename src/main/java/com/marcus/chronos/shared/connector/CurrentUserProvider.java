package com.marcus.chronos.shared.connector;

import java.util.Optional;

/** Informa quem está fazendo a requisição. */
public interface CurrentUserProvider {

    Optional<Long> currentUserId();
}
