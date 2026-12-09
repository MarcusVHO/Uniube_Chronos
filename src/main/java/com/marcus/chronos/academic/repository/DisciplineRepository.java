package com.marcus.chronos.academic.repository;

import com.marcus.chronos.academic.entity.Discipline;
import com.marcus.chronos.academic.enums.DisciplineType;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DisciplineRepository extends JpaRepository<Discipline, Long> {

    boolean existsBySubjectIdAndCampusIdAndType(Long subjectId, Long campusId, DisciplineType type);

    List<Discipline> findByCampusId(Long campusId, Sort sort);
}
