package com.marcus.chronos.enrollment.entity;

import com.marcus.chronos.academic.entity.SchoolClass;
import com.marcus.chronos.enrollment.enums.EnrollmentOrigin;
import com.marcus.chronos.enrollment.enums.EnrollmentStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** Acompanhamento de uma turma por um estudante; há no máximo um registro por estudante e turma. */
@Entity
@Table(name = "class_enrollment")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ClassEnrollment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, updatable = false)
    private Long studentId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "school_class_id", nullable = false, updatable = false)
    private SchoolClass schoolClass;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EnrollmentStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EnrollmentOrigin origin;

    private Long approvedById;

    private String rejectionReason;

    @Column(nullable = false)
    private LocalDateTime requestedAt;

    private LocalDateTime respondedAt;

    public static ClassEnrollment request(Long studentId, SchoolClass schoolClass) {
        ClassEnrollment enrollment = new ClassEnrollment();
        enrollment.studentId = studentId;
        enrollment.schoolClass = schoolClass;
        enrollment.reopen();
        return enrollment;
    }

    /** Nova solicitação sobre o mesmo registro, depois de rejeitada ou cancelada. */
    public void reopen() {
        status = EnrollmentStatus.PENDING;
        origin = EnrollmentOrigin.REQUEST;
        approvedById = null;
        rejectionReason = null;
        respondedAt = null;
        requestedAt = LocalDateTime.now();
    }

    public void cancel() {
        status = EnrollmentStatus.CANCELED;
    }

    public boolean isOpen() {
        return status == EnrollmentStatus.PENDING || status == EnrollmentStatus.APPROVED;
    }
}
