package com.marcus.chronos.academic.service;

import com.marcus.chronos.academic.dto.request.RegisterDisciplineRequest;
import com.marcus.chronos.academic.dto.response.DisciplineResponse;
import com.marcus.chronos.academic.entity.Campus;
import com.marcus.chronos.academic.entity.Discipline;
import com.marcus.chronos.academic.entity.Subject;
import com.marcus.chronos.academic.mapper.DisciplineMapper;
import com.marcus.chronos.academic.repository.CampusRepository;
import com.marcus.chronos.academic.repository.DisciplineRepository;
import com.marcus.chronos.academic.repository.SubjectRepository;
import com.marcus.chronos.shared.exception.academic.CampusNotFoundException;
import com.marcus.chronos.shared.exception.academic.DisciplineAlreadyRegisteredException;
import com.marcus.chronos.shared.exception.academic.SubjectNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class RegisterDisciplineService {

    private final DisciplineRepository disciplineRepository;
    private final SubjectRepository subjectRepository;
    private final CampusRepository campusRepository;
    private final DisciplineMapper disciplineMapper;

    @Transactional
    public DisciplineResponse register(RegisterDisciplineRequest request) {
        Subject subject = subjectRepository.findById(request.subjectId()).orElseThrow(SubjectNotFoundException::new);
        Campus campus = campusRepository.findById(request.campusId()).orElseThrow(CampusNotFoundException::new);
        if (disciplineRepository.existsBySubjectIdAndCampusIdAndType(subject.getId(), campus.getId(), request.type())) {
            throw new DisciplineAlreadyRegisteredException();
        }
        String code = request.code().strip().toUpperCase(Locale.ROOT);
        return disciplineMapper.toResponse(
                disciplineRepository.save(new Discipline(subject, campus, request.type(), code)));
    }
}
