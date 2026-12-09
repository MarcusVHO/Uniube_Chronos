package com.marcus.chronos.user.repository;

import com.marcus.chronos.user.entity.User;
import com.marcus.chronos.user.enums.UserRole;
import com.marcus.chronos.user.enums.UserStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {

    Optional<User> findByEmail(String email);

    Optional<User> findByRa(String ra);

    List<User> findByStatus(UserStatus status);

    List<User> findByRaIn(Collection<String> ras);

    boolean existsByEmail(String email);

    boolean existsByRa(String ra);

    boolean existsByRole(UserRole role);
}
