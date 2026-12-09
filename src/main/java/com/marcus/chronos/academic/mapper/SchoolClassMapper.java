package com.marcus.chronos.academic.mapper;

import com.marcus.chronos.academic.dto.response.SchoolClassResponse;
import com.marcus.chronos.academic.entity.Campus;
import com.marcus.chronos.academic.entity.Discipline;
import com.marcus.chronos.academic.entity.SchoolClass;
import org.springframework.stereotype.Component;

@Component
public class SchoolClassMapper {

    public SchoolClassResponse toResponse(SchoolClass schoolClass) {
        Discipline discipline = schoolClass.getDiscipline();
        Campus campus = discipline.getCampus();
        return new SchoolClassResponse(
                schoolClass.getId(),
                schoolClass.getCode(),
                schoolClass.getPeriod(),
                schoolClass.getShift(),
                discipline.getId(),
                discipline.getSubject().getName(),
                discipline.getType(),
                campus.getId(),
                campus.getCity().getId());
    }
}
