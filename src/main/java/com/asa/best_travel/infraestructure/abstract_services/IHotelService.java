package com.asa.best_travel.infraestructure.abstract_services;

import com.asa.best_travel.api.model.responses.HotelResponse;

import java.util.Set;

public interface IHotelService extends CatalogService<HotelResponse> {

    Set<HotelResponse> readGreaterThan(Integer rating);

}
