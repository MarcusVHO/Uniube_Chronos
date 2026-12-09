package com.marcus.chronos.academic.service;

import com.marcus.chronos.academic.dto.response.SchoolClassResponse;
import com.marcus.chronos.academic.mapper.SchoolClassMapper;
import com.marcus.chronos.academic.repository.SchoolClassRepository;
import com.marcus.chronos.academic.repository.SchoolClassSpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListSchoolClassesService {

    private static final Sort ORDER = Sort.by(
            Sort.Order.asc("discipline.subject.name"), Sort.Order.desc("period"),
            Sort.Order.asc("code"), Sort.Order.asc("id"));

    private final SchoolClassRepository schoolClassRepository;
    private final SchoolClassMapper schoolClassMapper;

    @Transactional(readOnly = true)
    public List<SchoolClassResponse> list(Long disciplineId, Long campusId) {
        return schoolClassRepository
                .findAll(SchoolClassSpecifications.matching(disciplineId, campusId), ORDER)
                .stream().map(schoolClassMapper::toResponse).toList();
    }
}
