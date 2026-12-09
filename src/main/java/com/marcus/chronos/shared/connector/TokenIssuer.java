package com.marcus.chronos.shared.connector;

import java.time.Duration;

public interface TokenIssuer {

    Token issue(Long userId);

    record Token(String value, Duration expiresIn) {
    }
}
