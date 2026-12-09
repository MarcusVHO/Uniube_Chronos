package com.marcus.chronos.shared.connector;

import java.time.Duration;
import java.util.UUID;

public interface TokenIssuer {

    String SESSION_CLAIM = "sid";

    Token issue(Long userId, UUID sessionId);

    record Token(String value, Duration expiresIn) {
    }
}
