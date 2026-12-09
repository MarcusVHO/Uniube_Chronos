package com.marcus.chronos.academic.service;

import com.marcus.chronos.academic.dto.response.CityResponse;
import com.marcus.chronos.academic.mapper.CityMapper;
import com.marcus.chronos.academic.repository.CityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListCitiesService {

    private final CityRepository cityRepository;
    private final CityMapper cityMapper;

    @Transactional(readOnly = true)
    public List<CityResponse> list() {
        return cityRepository.findAll(Sort.by("name", "state")).stream().map(cityMapper::toResponse).toList();
    }
}
