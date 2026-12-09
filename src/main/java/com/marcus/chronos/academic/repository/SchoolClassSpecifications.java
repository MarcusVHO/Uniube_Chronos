package com.marcus.chronos.academic.repository;

import com.marcus.chronos.academic.entity.SchoolClass;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class SchoolClassSpecifications {

    private SchoolClassSpecifications() {
    }

    /** Filtros opcionais e combináveis; o campus da turma é o da sua disciplina. */
    public static Specification<SchoolClass> matching(Long disciplineId, Long campusId) {
        return (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (disciplineId != null) {
                predicates.add(builder.equal(root.get("discipline").get("id"), disciplineId));
            }
            if (campusId != null) {
                predicates.add(builder.equal(root.get("discipline").get("campus").get("id"), campusId));
            }
            return builder.and(predicates.toArray(Predicate[]::new));
        };
    }
}
