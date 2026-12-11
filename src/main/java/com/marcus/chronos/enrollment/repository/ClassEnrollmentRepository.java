package com.marcus.chronos.enrollment.repository;

import com.marcus.chronos.enrollment.entity.ClassEnrollment;
import com.marcus.chronos.enrollment.enums.EnrollmentStatus;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClassEnrollmentRepository extends JpaRepository<ClassEnrollment, Long> {

    Optional<ClassEnrollment> findByStudentIdAndSchoolClassId(Long studentId, Long schoolClassId);

    List<ClassEnrollment> findByStudentId(Long studentId, Sort sort);

    List<ClassEnrollment> findByStudentIdAndStatus(Long studentId, EnrollmentStatus status, Sort sort);
}
