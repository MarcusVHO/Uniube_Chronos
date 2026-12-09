package com.marcus.chronos.user.repository;

import com.marcus.chronos.user.entity.User;
import com.marcus.chronos.user.enums.UserRole;
import com.marcus.chronos.user.enums.UserStatus;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class UserSpecifications {

    private static final char ESCAPE = '!';

    private UserSpecifications() {
    }

    /** Todos os filtros são opcionais e ignorados quando vazios. */
    public static Specification<User> matching(UserRole role, String name, String ra, UserStatus status) {
        return (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (role != null) {
                predicates.add(builder.equal(root.get("role"), role));
            }
            if (name != null && !name.isBlank()) {
                predicates.add(builder.like(builder.lower(root.get("name")), contains(name), ESCAPE));
            }
            if (ra != null && !ra.isBlank()) {
                predicates.add(builder.like(builder.lower(root.get("ra")), contains(ra), ESCAPE));
            }
            if (status != null) {
                predicates.add(builder.equal(root.get("status"), status));
            }
            return builder.and(predicates.toArray(Predicate[]::new));
        };
    }

    // Trata % e _ digitados pelo usuário como texto comum
    private static String contains(String value) {
        String escaped = value.strip().toLowerCase(Locale.ROOT)
                .replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_");
        return "%" + escaped + "%";
    }
}
