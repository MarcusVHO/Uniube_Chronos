package com.marcus.chronos.academic.service;

import com.marcus.chronos.academic.dto.request.RegisterCityRequest;
import com.marcus.chronos.academic.dto.response.CityResponse;
import com.marcus.chronos.academic.entity.City;
import com.marcus.chronos.academic.mapper.CityMapper;
import com.marcus.chronos.academic.repository.CityRepository;
import com.marcus.chronos.shared.exception.academic.CityAlreadyRegisteredException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class RegisterCityService {

    private final CityRepository cityRepository;
    private final CityMapper cityMapper;

    @Transactional
    public CityResponse register(RegisterCityRequest request) {
        String name = request.name().strip();
        String state = request.state().toUpperCase(Locale.ROOT);
        if (cityRepository.existsByNameIgnoreCaseAndState(name, state)) {
            throw new CityAlreadyRegisteredException();
        }
        return cityMapper.toResponse(cityRepository.save(new City(name, state)));
    }
}
