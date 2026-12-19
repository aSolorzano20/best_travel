package com.asa.best_travel.infraestructure.abstract_services;

import com.asa.best_travel.api.model.request.ReservationRequest;
import com.asa.best_travel.api.model.responses.ReservationResponse;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.UUID;

public interface IReservationService extends CrudServices<ReservationRequest, ReservationResponse, UUID> {

    BigDecimal getPrice(Long hotelId, Currency currency);
}
