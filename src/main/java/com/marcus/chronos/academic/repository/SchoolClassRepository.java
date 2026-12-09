package com.marcus.chronos.academic.repository;

import com.marcus.chronos.academic.entity.SchoolClass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface SchoolClassRepository extends JpaRepository<SchoolClass, Long>, JpaSpecificationExecutor<SchoolClass> {

    boolean existsByDisciplineIdAndCodeAndPeriod(Long disciplineId, String code, String period);
}
