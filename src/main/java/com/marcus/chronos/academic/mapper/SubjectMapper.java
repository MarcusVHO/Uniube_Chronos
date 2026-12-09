package com.marcus.chronos.academic.mapper;

import com.marcus.chronos.academic.dto.response.SubjectResponse;
import com.marcus.chronos.academic.entity.Subject;
import org.springframework.stereotype.Component;

@Component
public class SubjectMapper {

    public SubjectResponse toResponse(Subject subject) {
        return new SubjectResponse(subject.getId(), subject.getName(), subject.getCode());
    }
}
