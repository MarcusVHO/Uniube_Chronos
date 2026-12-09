package com.marcus.chronos.academic.service;

import com.marcus.chronos.academic.dto.response.DisciplineResponse;
import com.marcus.chronos.academic.mapper.DisciplineMapper;
import com.marcus.chronos.academic.repository.DisciplineRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListDisciplinesService {

    private static final Sort BY_SUBJECT = Sort.by("subject.name", "type", "id");

    private final DisciplineRepository disciplineRepository;
    private final DisciplineMapper disciplineMapper;

    /** Sem campusId, lista as disciplinas de todos os campi. */
    @Transactional(readOnly = true)
    public List<DisciplineResponse> list(Long campusId) {
        return (campusId == null
                ? disciplineRepository.findAll(BY_SUBJECT)
                : disciplineRepository.findByCampusId(campusId, BY_SUBJECT))
                .stream().map(disciplineMapper::toResponse).toList();
    }
}
