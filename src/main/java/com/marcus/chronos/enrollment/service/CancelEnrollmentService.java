package com.marcus.chronos.enrollment.service;

import com.marcus.chronos.enrollment.dto.response.EnrollmentResponse;
import com.marcus.chronos.enrollment.entity.ClassEnrollment;
import com.marcus.chronos.enrollment.mapper.EnrollmentMapper;
import com.marcus.chronos.enrollment.repository.ClassEnrollmentRepository;
import com.marcus.chronos.shared.connector.CurrentUserProvider;
import com.marcus.chronos.shared.exception.auth.ForbiddenActionException;
import com.marcus.chronos.shared.exception.enrollment.EnrollmentNotFoundException;
import com.marcus.chronos.shared.exception.enrollment.InvalidEnrollmentStatusException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CancelEnrollmentService {

    private final ClassEnrollmentRepository enrollmentRepository;
    private final CurrentUserProvider currentUserProvider;
    private final EnrollmentMapper enrollmentMapper;

    @Transactional
    public EnrollmentResponse cancel(Long id) {
        Long studentId = currentUserProvider.currentUserId()
                .orElseThrow(() -> new ForbiddenActionException("Usuário não identificado"));
        // O acompanhamento de outro estudante responde como inexistente, sem revelar que existe
        ClassEnrollment enrollment = enrollmentRepository.findById(id)
                .filter(found -> found.getStudentId().equals(studentId))
                .orElseThrow(EnrollmentNotFoundException::new);
        if (!enrollment.isOpen()) {
            throw new InvalidEnrollmentStatusException("Somente acompanhamentos pendentes ou aprovados podem ser cancelados");
        }
        enrollment.cancel();
        return enrollmentMapper.toResponse(enrollmentRepository.saveAndFlush(enrollment));
    }
}
