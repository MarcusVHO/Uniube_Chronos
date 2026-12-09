package com.marcus.chronos.academic.service;

import com.marcus.chronos.academic.dto.request.RegisterSubjectRequest;
import com.marcus.chronos.academic.dto.response.SubjectResponse;
import com.marcus.chronos.academic.entity.Subject;
import com.marcus.chronos.academic.mapper.SubjectMapper;
import com.marcus.chronos.academic.repository.SubjectRepository;
import com.marcus.chronos.shared.exception.academic.SubjectAlreadyRegisteredException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class RegisterSubjectService {

    private final SubjectRepository subjectRepository;
    private final SubjectMapper subjectMapper;

    @Transactional
    public SubjectResponse register(RegisterSubjectRequest request) {
        String code = request.code().strip().toUpperCase(Locale.ROOT);
        if (subjectRepository.existsByCode(code)) {
            throw new SubjectAlreadyRegisteredException();
        }
        return subjectMapper.toResponse(subjectRepository.save(new Subject(request.name().strip(), code)));
    }
}
