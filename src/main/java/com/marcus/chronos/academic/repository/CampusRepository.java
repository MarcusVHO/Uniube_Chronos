package com.marcus.chronos.academic.repository;

import com.marcus.chronos.academic.entity.Campus;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CampusRepository extends JpaRepository<Campus, Long> {

    boolean existsByNameIgnoreCaseAndCityId(String name, Long cityId);

    List<Campus> findByCityId(Long cityId, Sort sort);
}
