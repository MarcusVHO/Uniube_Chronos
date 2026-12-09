package com.marcus.chronos.academic.repository;

import com.marcus.chronos.academic.entity.Subject;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubjectRepository extends JpaRepository<Subject, Long> {

    boolean existsByCode(String code);
}
