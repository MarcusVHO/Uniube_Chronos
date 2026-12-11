package com.marcus.chronos.enrollment.service;

import com.marcus.chronos.academic.entity.SchoolClass;
import com.marcus.chronos.academic.repository.SchoolClassRepository;
import com.marcus.chronos.enrollment.dto.response.EnrollmentResponse;
import com.marcus.chronos.enrollment.entity.ClassEnrollment;
import com.marcus.chronos.enrollment.mapper.EnrollmentMapper;
import com.marcus.chronos.enrollment.repository.ClassEnrollmentRepository;
import com.marcus.chronos.shared.connector.CurrentUserProvider;
import com.marcus.chronos.shared.exception.academic.SchoolClassNotFoundException;
import com.marcus.chronos.shared.exception.auth.ForbiddenActionException;
import com.marcus.chronos.shared.exception.enrollment.EnrollmentAlreadyRequestedException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RequestEnrollmentService {

    private final ClassEnrollmentRepository enrollmentRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final CurrentUserProvider currentUserProvider;
    private final EnrollmentMapper enrollmentMapper;

    @Transactional
    public EnrollmentResponse request(Long schoolClassId) {
        Long studentId = currentUserProvider.currentUserId()
                .orElseThrow(() -> new ForbiddenActionException("Usuário não identificado"));
        SchoolClass schoolClass = schoolClassRepository.findById(schoolClassId)
                .orElseThrow(SchoolClassNotFoundException::new);
        ClassEnrollment enrollment = enrollmentRepository
                .findByStudentIdAndSchoolClassId(studentId, schoolClass.getId())
                .map(existing -> {
                    if (existing.isOpen()) {
                        throw new EnrollmentAlreadyRequestedException();
                    }
                    existing.reopen();
                    return existing;
                })
                .orElseGet(() -> ClassEnrollment.request(studentId, schoolClass));
        return enrollmentMapper.toResponse(enrollmentRepository.save(enrollment));
    }
}
