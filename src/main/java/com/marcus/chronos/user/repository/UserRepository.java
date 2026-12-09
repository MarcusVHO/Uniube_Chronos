package com.marcus.chronos.user.repository;

import com.marcus.chronos.user.entity.User;
import com.marcus.chronos.user.enums.UserStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Optional<User> findByRa(String ra);

    List<User> findByStatus(UserStatus status);

    boolean existsByEmail(String email);

    boolean existsByRa(String ra);
}
