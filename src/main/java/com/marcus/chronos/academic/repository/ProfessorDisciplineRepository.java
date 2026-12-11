package com.marcus.chronos.academic.repository;

import com.marcus.chronos.academic.entity.ProfessorDiscipline;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProfessorDisciplineRepository extends JpaRepository<ProfessorDiscipline, Long> {

    boolean existsByProfessorIdAndDisciplineId(Long professorId, Long disciplineId);
}
