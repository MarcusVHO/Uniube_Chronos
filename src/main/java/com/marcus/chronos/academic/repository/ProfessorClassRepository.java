package com.marcus.chronos.academic.repository;

import com.marcus.chronos.academic.entity.ProfessorClass;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProfessorClassRepository extends JpaRepository<ProfessorClass, Long> {

    boolean existsByProfessorIdAndSchoolClassId(Long professorId, Long schoolClassId);
}
