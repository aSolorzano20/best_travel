package com.asa.best_travel.domain.repositories;

import com.asa.best_travel.domain.entity.FlyEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;

public interface FlyRepository extends JpaRepository<FlyEntity, Long> {

    @Query("Select f from fly f where f.price < :price") //JPQL
    Set<FlyEntity> selectLessPrice(BigDecimal price);

    @Query("Select f from fly f where f.price between :min and :max") //JPQL
    Set<FlyEntity> selectBetweenPrice(BigDecimal min, BigDecimal max);

    @Query("Select f from fly f where f.originName = :origin and f.destinyName = :destiny") //JPQL
    Set<FlyEntity> selectOriginDestiny(String origin, String destiny);

    @Query("Select f from fly f join fetch f.tickets t where t.id = :id")
    Set<FlyEntity> findByTicketId(UUID id);
}
