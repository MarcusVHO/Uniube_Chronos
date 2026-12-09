package com.marcus.chronos.auth.service;

import com.marcus.chronos.auth.repository.LoginAttemptRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;

/** Bloqueio temporário após tentativas seguidas (RNF-SEG-005). */
@Service
@RequiredArgsConstructor
public class LoginAttemptService {

    static final int MAX_ATTEMPTS = 5;
    private static final Duration LOCK_TIME = Duration.ofMinutes(15);

    private final LoginAttemptRepository repository;

    /** Conta a tentativa antes de conferir a senha. Devolve false se o RA estiver bloqueado. */
    @Transactional
    public boolean tryAcquire(String ra) {
        LocalDateTime now = LocalDateTime.now();
        return repository.register(ra, MAX_ATTEMPTS, now, now.plus(LOCK_TIME)) <= MAX_ATTEMPTS;
    }

    @Transactional
    public void reset(String ra) {
        repository.deleteById(ra);
    }
}
