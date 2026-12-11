package com.marcus.chronos.enrollment.mapper;

import com.marcus.chronos.academic.entity.Discipline;
import com.marcus.chronos.academic.entity.SchoolClass;
import com.marcus.chronos.enrollment.dto.response.EnrollmentResponse;
import com.marcus.chronos.enrollment.entity.ClassEnrollment;
import org.springframework.stereotype.Component;

@Component
public class EnrollmentMapper {

    public EnrollmentResponse toResponse(ClassEnrollment enrollment) {
        SchoolClass schoolClass = enrollment.getSchoolClass();
        Discipline discipline = schoolClass.getDiscipline();
        return new EnrollmentResponse(
                enrollment.getId(),
                enrollment.getStatus(),
                enrollment.getOrigin(),
                enrollment.getRejectionReason(),
                enrollment.getRequestedAt(),
                enrollment.getRespondedAt(),
                schoolClass.getId(),
                schoolClass.getCode(),
                schoolClass.getPeriod(),
                schoolClass.getShift(),
                discipline.getSubject().getName(),
                discipline.getType(),
                discipline.getCampus().getId());
    }
}
