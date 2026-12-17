package com.asa.best_travel.domain.repositories;

import com.asa.best_travel.domain.entity.TicketEntity;
import org.springframework.data.repository.CrudRepository;

import java.util.UUID;

public interface TicketRepository extends CrudRepository<TicketEntity, UUID> {
}
