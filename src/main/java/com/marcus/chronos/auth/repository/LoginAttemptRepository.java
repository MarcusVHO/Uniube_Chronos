package com.marcus.chronos.auth.repository;

import com.marcus.chronos.auth.entity.LoginAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface LoginAttemptRepository extends JpaRepository<LoginAttempt, String> {

    // Um único comando, para tentativas simultâneas não escaparem da contagem
    @Query(value = """
            INSERT INTO login_attempt AS a (ra, failed_count, locked_until) VALUES (:ra, 1, NULL)
            ON CONFLICT (ra) DO UPDATE SET
                failed_count = CASE WHEN a.locked_until <= :now THEN 1 ELSE a.failed_count + 1 END,
                locked_until = CASE
                    WHEN a.locked_until <= :now THEN NULL
                    WHEN a.locked_until IS NULL AND a.failed_count + 1 >= :max THEN :lockUntil
                    ELSE a.locked_until END
            RETURNING failed_count
            """, nativeQuery = true)
    int register(@Param("ra") String ra, @Param("max") int max,
                 @Param("now") LocalDateTime now, @Param("lockUntil") LocalDateTime lockUntil);
}
