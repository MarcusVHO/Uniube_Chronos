package com.marcus.chronos.academic.service;

import com.marcus.chronos.academic.dto.response.SubjectResponse;
import com.marcus.chronos.academic.mapper.SubjectMapper;
import com.marcus.chronos.academic.repository.SubjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListSubjectsService {

    private final SubjectRepository subjectRepository;
    private final SubjectMapper subjectMapper;

    @Transactional(readOnly = true)
    public List<SubjectResponse> list() {
        return subjectRepository.findAll(Sort.by("name", "id")).stream().map(subjectMapper::toResponse).toList();
    }
}
