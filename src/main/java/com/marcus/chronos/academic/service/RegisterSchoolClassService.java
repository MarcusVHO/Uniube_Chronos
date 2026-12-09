package com.marcus.chronos.academic.service;

import com.marcus.chronos.academic.dto.request.RegisterSchoolClassRequest;
import com.marcus.chronos.academic.dto.response.SchoolClassResponse;
import com.marcus.chronos.academic.entity.Discipline;
import com.marcus.chronos.academic.entity.SchoolClass;
import com.marcus.chronos.academic.mapper.SchoolClassMapper;
import com.marcus.chronos.academic.repository.DisciplineRepository;
import com.marcus.chronos.academic.repository.SchoolClassRepository;
import com.marcus.chronos.shared.exception.academic.DisciplineNotFoundException;
import com.marcus.chronos.shared.exception.academic.SchoolClassAlreadyRegisteredException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class RegisterSchoolClassService {

    private final SchoolClassRepository schoolClassRepository;
    private final DisciplineRepository disciplineRepository;
    private final SchoolClassMapper schoolClassMapper;

    @Transactional
    public SchoolClassResponse register(RegisterSchoolClassRequest request) {
        Discipline discipline = disciplineRepository.findById(request.disciplineId())
                .orElseThrow(DisciplineNotFoundException::new);
        String code = request.code().strip().toUpperCase(Locale.ROOT);
        if (schoolClassRepository.existsByDisciplineIdAndCodeAndPeriod(discipline.getId(), code, request.period())) {
            throw new SchoolClassAlreadyRegisteredException();
        }
        return schoolClassMapper.toResponse(
                schoolClassRepository.save(new SchoolClass(discipline, code, request.period(), request.shift())));
    }
}
