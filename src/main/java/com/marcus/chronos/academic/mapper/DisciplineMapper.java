package com.marcus.chronos.academic.mapper;

import com.marcus.chronos.academic.dto.response.DisciplineResponse;
import com.marcus.chronos.academic.entity.Discipline;
import org.springframework.stereotype.Component;

@Component
public class DisciplineMapper {

    public DisciplineResponse toResponse(Discipline discipline) {
        return new DisciplineResponse(
                discipline.getId(),
                discipline.getCode(),
                discipline.getType(),
                discipline.getSubject().getId(),
                discipline.getSubject().getName(),
                discipline.getCampus().getId());
    }
}
