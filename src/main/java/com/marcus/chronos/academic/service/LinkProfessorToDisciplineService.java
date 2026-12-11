package com.marcus.chronos.academic.service;

import com.marcus.chronos.academic.dto.response.ProfessorDisciplineResponse;
import com.marcus.chronos.academic.entity.Discipline;
import com.marcus.chronos.academic.entity.ProfessorDiscipline;
import com.marcus.chronos.academic.repository.DisciplineRepository;
import com.marcus.chronos.academic.repository.ProfessorDisciplineRepository;
import com.marcus.chronos.shared.exception.academic.DisciplineNotFoundException;
import com.marcus.chronos.shared.exception.academic.ProfessorLinkAlreadyRegisteredException;
import com.marcus.chronos.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LinkProfessorToDisciplineService {

    private final ProfessorDisciplineRepository professorDisciplineRepository;
    private final DisciplineRepository disciplineRepository;
    private final ProfessorFinder professorFinder;

    @Transactional
    public ProfessorDisciplineResponse link(Long disciplineId, Long professorId) {
        Discipline discipline = disciplineRepository.findById(disciplineId)
                .orElseThrow(DisciplineNotFoundException::new);
        User professor = professorFinder.findActive(professorId);
        if (professorDisciplineRepository.existsByProfessorIdAndDisciplineId(professor.getId(), discipline.getId())) {
            throw new ProfessorLinkAlreadyRegisteredException();
        }
        ProfessorDiscipline link = professorDisciplineRepository
                .save(new ProfessorDiscipline(professor.getId(), discipline));
        return new ProfessorDisciplineResponse(link.getId(), professor.getId(), professor.getName(), discipline.getId());
    }
}
