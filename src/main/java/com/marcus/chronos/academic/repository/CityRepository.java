package com.marcus.chronos.academic.repository;

import com.marcus.chronos.academic.entity.City;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CityRepository extends JpaRepository<City, Long> {

    boolean existsByNameIgnoreCaseAndState(String name, String state);
}
