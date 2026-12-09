package com.marcus.chronos.academic.mapper;

import com.marcus.chronos.academic.dto.response.CampusResponse;
import com.marcus.chronos.academic.entity.Campus;
import org.springframework.stereotype.Component;

@Component
public class CampusMapper {

    public CampusResponse toResponse(Campus campus) {
        return new CampusResponse(campus.getId(), campus.getName(), campus.getCity().getId());
    }
}
