package com.marcus.chronos.enrollment.service;

import com.marcus.chronos.enrollment.dto.response.EnrollmentResponse;
import com.marcus.chronos.enrollment.enums.EnrollmentStatus;
import com.marcus.chronos.enrollment.mapper.EnrollmentMapper;
import com.marcus.chronos.enrollment.repository.ClassEnrollmentRepository;
import com.marcus.chronos.shared.connector.CurrentUserProvider;
import com.marcus.chronos.shared.exception.auth.ForbiddenActionException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListMyEnrollmentsService {

    private static final Sort MOST_RECENT_FIRST = Sort.by(Sort.Order.desc("requestedAt"), Sort.Order.desc("id"));

    private final ClassEnrollmentRepository enrollmentRepository;
    private final CurrentUserProvider currentUserProvider;
    private final EnrollmentMapper enrollmentMapper;

    /** Lista apenas os acompanhamentos do estudante logado; sem status, traz todos. */
    @Transactional(readOnly = true)
    public List<EnrollmentResponse> list(EnrollmentStatus status) {
        Long studentId = currentUserProvider.currentUserId()
                .orElseThrow(() -> new ForbiddenActionException("Usuário não identificado"));
        return (status == null
                ? enrollmentRepository.findByStudentId(studentId, MOST_RECENT_FIRST)
                : enrollmentRepository.findByStudentIdAndStatus(studentId, status, MOST_RECENT_FIRST))
                .stream().map(enrollmentMapper::toResponse).toList();
    }
}
