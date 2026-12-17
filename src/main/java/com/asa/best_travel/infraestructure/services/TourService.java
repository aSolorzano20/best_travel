package com.asa.best_travel.infraestructure.services;

import com.asa.best_travel.api.model.request.TourRequest;
import com.asa.best_travel.api.model.responses.TourResponse;
import com.asa.best_travel.domain.entity.*;
import com.asa.best_travel.domain.repositories.CustomerRepository;
import com.asa.best_travel.domain.repositories.FlyRepository;
import com.asa.best_travel.domain.repositories.HotelRepository;
import com.asa.best_travel.domain.repositories.TourRepository;
import com.asa.best_travel.infraestructure.abstract_services.ITourService;
import com.asa.best_travel.infraestructure.helper.CustomerHelper;
import com.asa.best_travel.infraestructure.helper.TourHelper;
import com.asa.best_travel.util.exceptions.IdNotFoundException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.HashSet;
import java.util.UUID;
import java.util.stream.Collectors;

@Transactional
@Service
@Slf4j
@AllArgsConstructor
public class TourService implements ITourService {

    private final TourRepository tourRepository;
    private final FlyRepository flyRepository;
    private final HotelRepository hotelRepository;
    private final CustomerRepository customerRepository;
    private final TourHelper tourHelper;
    private final CustomerHelper customerHelper;

    @Override
    public void deleteTicket(Long tourId, UUID ticketId) {

        var tourUpdated = this.tourRepository.findById(tourId).orElseThrow(() -> new IdNotFoundException("tour"));
        tourUpdated.removeTicket(ticketId);

        this.tourRepository.save(tourUpdated);
    }

    @Override
    public UUID addTicket(Long tourId, Long flyId) {

        var tourUpdated = this.tourRepository.findById(tourId).orElseThrow(() -> new IdNotFoundException("tour"));
        var fly = this.flyRepository.findById(flyId).orElseThrow(() -> new IdNotFoundException("fly"));
        var ticket = this.tourHelper.createTicket(fly, tourUpdated.getCustomer());

        tourUpdated.addTicket(ticket);
        this.tourRepository.save(tourUpdated);

        return ticket.getId();
    }

    @Override
    public void deleteReservation(Long tourId, UUID reservationId) {

        var tourUpdated = this.tourRepository.findById(tourId).orElseThrow(() -> new IdNotFoundException("tour"));
        tourUpdated.removeReservation(reservationId);

        this.tourRepository.save(tourUpdated);
    }

    @Override
    public UUID addReservation(Long tourId, Long hotelId, Integer totalDays) {

        var tourUpdated = this.tourRepository.findById(tourId).orElseThrow(() -> new IdNotFoundException("tour"));
        var hotel = this.hotelRepository.findById(hotelId).orElseThrow(() -> new IdNotFoundException("hotel"));
        var reservation = this.tourHelper.createReservation(hotel, tourUpdated.getCustomer(), totalDays);

        tourUpdated.addReservation(reservation);
        this.tourRepository.save(tourUpdated);

        return reservation.getId();
    }

    @Override
    public TourResponse create(TourRequest request) {

        var customer = customerRepository.findById(request.getCustomerId()).orElseThrow(() -> new IdNotFoundException("customer"));
        var flights = new HashSet<FlyEntity>();

        request.getFlights().forEach(fly -> flights.add(this.flyRepository.findById(fly.getId()).orElseThrow(() -> new IdNotFoundException("fly"))));

        var hotels = new HashMap<HotelEntity, Integer>();
        request.getHotels().forEach(hotel -> hotels.put(this.hotelRepository.findById(hotel.getId()).orElseThrow(() -> new IdNotFoundException("hotel")), hotel.getTotalDays()));

        var tourToSave = TourEntity.builder()
                .tickets(this.tourHelper.createTickets(flights, customer))
                .reservations(this.tourHelper.createReservation(hotels, customer))
                .customer(customer)
                .build();

        var tourSaved = this.tourRepository.save(tourToSave);
        this.customerHelper.increase(customer.getDni(), TourService.class);

        return TourResponse.builder()
                .reservationIds(tourSaved.getReservations().stream().map(ReservationEntity::getId).collect(Collectors.toSet()))
                .ticketIds(tourSaved.getTickets().stream().map(TicketEntity::getId).collect(Collectors.toSet()))
                .id(tourSaved.getId())
                .build();
    }

    @Override
    public TourResponse read(Long id) {


        var tourFromDB = this.tourRepository.findById(id).orElseThrow(() -> new IdNotFoundException("tour"));

        return TourResponse.builder()
                .reservationIds(tourFromDB.getReservations().stream().map(ReservationEntity::getId).collect(Collectors.toSet()))
                .ticketIds(tourFromDB.getTickets().stream().map(TicketEntity::getId).collect(Collectors.toSet()))
                .id(tourFromDB.getId())
                .build();
    }

    @Override
    public void delete(Long id) {

        var tourToDelete = this.tourRepository.findById(id).orElseThrow(() -> new IdNotFoundException("tour"));
        this.tourRepository.delete(tourToDelete);

    }
}
