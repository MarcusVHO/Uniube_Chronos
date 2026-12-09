package com.marcus.chronos.academic.service;

import com.marcus.chronos.academic.dto.request.RegisterCampusRequest;
import com.marcus.chronos.academic.dto.response.CampusResponse;
import com.marcus.chronos.academic.entity.Campus;
import com.marcus.chronos.academic.entity.City;
import com.marcus.chronos.academic.mapper.CampusMapper;
import com.marcus.chronos.academic.repository.CampusRepository;
import com.marcus.chronos.academic.repository.CityRepository;
import com.marcus.chronos.shared.exception.academic.CampusAlreadyRegisteredException;
import com.marcus.chronos.shared.exception.academic.CityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RegisterCampusService {

    private final CampusRepository campusRepository;
    private final CityRepository cityRepository;
    private final CampusMapper campusMapper;

    @Transactional
    public CampusResponse register(RegisterCampusRequest request) {
        City city = cityRepository.findById(request.cityId()).orElseThrow(CityNotFoundException::new);
        String name = request.name().strip();
        if (campusRepository.existsByNameIgnoreCaseAndCityId(name, city.getId())) {
            throw new CampusAlreadyRegisteredException();
        }
        return campusMapper.toResponse(campusRepository.save(new Campus(name, city)));
    }
}
