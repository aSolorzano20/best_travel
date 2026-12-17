package com.asa.best_travel.infraestructure.abstract_services;

import com.asa.best_travel.api.model.responses.FlyResponse;

import java.util.Set;

public interface IFlyService extends CatalogService<FlyResponse> {

    Set<FlyResponse>  readByOriginDestiny(String origen, String destiny);


}
