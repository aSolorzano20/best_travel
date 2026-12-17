package com.asa.best_travel.domain.repositories;

import com.asa.best_travel.domain.entity.CustomerEntity;
import org.springframework.data.repository.CrudRepository;

public interface CustomerRepository extends CrudRepository<CustomerEntity, String> {

}
