package com.marcus.chronos.academic.mapper;

import com.marcus.chronos.academic.dto.response.CityResponse;
import com.marcus.chronos.academic.entity.City;
import org.springframework.stereotype.Component;

@Component
public class CityMapper {

    public CityResponse toResponse(City city) {
        return new CityResponse(city.getId(), city.getName(), city.getState());
    }
}
