package com.asa.best_travel.domain.repositories;

import com.asa.best_travel.domain.entity.TourEntity;
import org.springframework.data.repository.CrudRepository;

public interface TourRepository extends CrudRepository<TourEntity, Long> {
}
