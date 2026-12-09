package com.marcus.chronos.academic.service;

import com.marcus.chronos.academic.dto.response.CampusResponse;
import com.marcus.chronos.academic.mapper.CampusMapper;
import com.marcus.chronos.academic.repository.CampusRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListCampusesService {

    private static final Sort BY_NAME = Sort.by("name", "id");

    private final CampusRepository campusRepository;
    private final CampusMapper campusMapper;

    /** Sem cityId, lista os campi de todas as cidades. */
    @Transactional(readOnly = true)
    public List<CampusResponse> list(Long cityId) {
        return (cityId == null ? campusRepository.findAll(BY_NAME) : campusRepository.findByCityId(cityId, BY_NAME))
                .stream().map(campusMapper::toResponse).toList();
    }
}
