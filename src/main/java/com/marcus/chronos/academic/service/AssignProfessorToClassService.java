package com.marcus.chronos.academic.service;

import com.marcus.chronos.academic.dto.response.ProfessorClassResponse;
import com.marcus.chronos.academic.entity.ProfessorClass;
import com.marcus.chronos.academic.entity.SchoolClass;
import com.marcus.chronos.academic.repository.ProfessorClassRepository;
import com.marcus.chronos.academic.repository.ProfessorDisciplineRepository;
import com.marcus.chronos.academic.repository.SchoolClassRepository;
import com.marcus.chronos.shared.exception.academic.ProfessorLinkAlreadyRegisteredException;
import com.marcus.chronos.shared.exception.academic.ProfessorNotLinkedToDisciplineException;
import com.marcus.chronos.shared.exception.academic.SchoolClassNotFoundException;
import com.marcus.chronos.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AssignProfessorToClassService {

    private final ProfessorClassRepository professorClassRepository;
    private final ProfessorDisciplineRepository professorDisciplineRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final ProfessorFinder professorFinder;

    @Transactional
    public ProfessorClassResponse assign(Long schoolClassId, Long professorId) {
        SchoolClass schoolClass = schoolClassRepository.findById(schoolClassId)
                .orElseThrow(SchoolClassNotFoundException::new);
        User professor = professorFinder.findActive(professorId);
        if (!professorDisciplineRepository.existsByProfessorIdAndDisciplineId(
                professor.getId(), schoolClass.getDiscipline().getId())) {
            throw new ProfessorNotLinkedToDisciplineException();
        }
        if (professorClassRepository.existsByProfessorIdAndSchoolClassId(professor.getId(), schoolClass.getId())) {
            throw new ProfessorLinkAlreadyRegisteredException();
        }
        ProfessorClass assignment = professorClassRepository.save(new ProfessorClass(professor.getId(), schoolClass));
        return new ProfessorClassResponse(assignment.getId(), professor.getId(), professor.getName(), schoolClass.getId());
    }
}
