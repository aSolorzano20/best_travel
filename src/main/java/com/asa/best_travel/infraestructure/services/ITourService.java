package com.asa.best_travel.infraestructure.services;

import com.asa.best_travel.api.model.request.TourRequest;
import com.asa.best_travel.api.model.responses.TourResponse;
import com.asa.best_travel.infraestructure.abstract_services.SimpleCrudService;

import java.util.UUID;

public interface ITourService extends SimpleCrudService<TourRequest, TourResponse, Long> {

    void deleteTicket(Long tourId, UUID ticketId);

    UUID addTicket(Long tourId, Long flyId );

    void deleteReservation(Long tourId, UUID reservationId);

    UUID addReservation(Long tourId, Long hotelId, Integer totalDays);

}
