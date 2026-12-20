package com.asa.best_travel.infraestructure.services;

import com.asa.best_travel.api.model.request.TourRequest;
import com.asa.best_travel.api.model.responses.TourResponse;
import com.asa.best_travel.domain.entity.*;
import com.asa.best_travel.domain.repositories.CustomerRepository;
import com.asa.best_travel.domain.repositories.FlyRepository;
import com.asa.best_travel.domain.repositories.HotelRepository;
import com.asa.best_travel.domain.repositories.TourRepository;
import com.asa.best_travel.infraestructure.abstract_services.ITourService;
import com.asa.best_travel.infraestructure.helper.BlackListHelper;
import com.asa.best_travel.infraestructure.helper.CustomerHelper;
import com.asa.best_travel.infraestructure.helper.EmailHelper;
import com.asa.best_travel.infraestructure.helper.TourHelper;
import com.asa.best_travel.util.enums.Tables;
import com.asa.best_travel.util.exceptions.IdNotFoundException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Objects;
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
    private final BlackListHelper blackListHelper;
    private final EmailHelper emailHelper;

    @Override
    public void deleteTicket(Long tourId, UUID ticketId) {

        var tourUpdated = this.tourRepository.findById(tourId).orElseThrow(() -> new IdNotFoundException(Tables.tour.name()));
        tourUpdated.removeTicket(ticketId);

        this.tourRepository.save(tourUpdated);
    }

    @Override
    public UUID addTicket(Long tourId, Long flyId) {

        var tourUpdated = this.tourRepository.findById(tourId).orElseThrow(() -> new IdNotFoundException(Tables.tour.name()));
        var fly = this.flyRepository.findById(flyId).orElseThrow(() -> new IdNotFoundException(Tables.fly.name()));
        var ticket = this.tourHelper.createTicket(fly, tourUpdated.getCustomer());

        tourUpdated.addTicket(ticket);
        this.tourRepository.save(tourUpdated);

        return ticket.getId();
    }

    @Override
    public void deleteReservation(Long tourId, UUID reservationId) {

        var tourUpdated = this.tourRepository.findById(tourId).orElseThrow(() -> new IdNotFoundException(Tables.tour.name()));
        tourUpdated.removeReservation(reservationId);

        this.tourRepository.save(tourUpdated);
    }

    @Override
    public UUID addReservation(Long tourId, Long hotelId, Integer totalDays) {

        var tourUpdated = this.tourRepository.findById(tourId).orElseThrow(() -> new IdNotFoundException(Tables.tour.name()));
        var hotel = this.hotelRepository.findById(hotelId).orElseThrow(() -> new IdNotFoundException(Tables.hotel.name()));
        var reservation = this.tourHelper.createReservation(hotel, tourUpdated.getCustomer(), totalDays);

        tourUpdated.addReservation(reservation);
        this.tourRepository.save(tourUpdated);

        return reservation.getId();
    }

    @Override
    public TourResponse create(TourRequest request) {

        blackListHelper.isInBlackList(request.getCustomerId());
        var customer = customerRepository.findById(request.getCustomerId()).orElseThrow(() -> new IdNotFoundException(Tables.customer.name()));
        var flights = new HashSet<FlyEntity>();

        request.getFlights().forEach(fly -> flights.add(this.flyRepository.findById(fly.getId()).orElseThrow(() -> new IdNotFoundException(Tables.fly.name()))));

        var hotels = new HashMap<HotelEntity, Integer>();
        request.getHotels().forEach(hotel -> hotels.put(this.hotelRepository.findById(hotel.getId()).orElseThrow(() -> new IdNotFoundException(Tables.hotel.name())), hotel.getTotalDays()));

        var tourToSave = TourEntity.builder()
                .tickets(this.tourHelper.createTickets(flights, customer))
                .reservations(this.tourHelper.createReservation(hotels, customer))
                .customer(customer)
                .build();

        var tourSaved = this.tourRepository.save(tourToSave);
        this.customerHelper.increase(customer.getDni(), TourService.class);

        if(Objects.nonNull(request.getEmail())) {
            this.emailHelper.sendMail(request.getEmail(), customer.getFullName(), Tables.tour.name());
        }

        return TourResponse.builder()
                .reservationIds(tourSaved.getReservations().stream().map(ReservationEntity::getId).collect(Collectors.toSet()))
                .ticketIds(tourSaved.getTickets().stream().map(TicketEntity::getId).collect(Collectors.toSet()))
                .id(tourSaved.getId())
                .build();
    }

    @Override
    public TourResponse read(Long id) {


        var tourFromDB = this.tourRepository.findById(id).orElseThrow(() -> new IdNotFoundException(Tables.tour.name()));

        return TourResponse.builder()
                .reservationIds(tourFromDB.getReservations().stream().map(ReservationEntity::getId).collect(Collectors.toSet()))
                .ticketIds(tourFromDB.getTickets().stream().map(TicketEntity::getId).collect(Collectors.toSet()))
                .id(tourFromDB.getId())
                .build();
    }

    @Override
    public void delete(Long id) {

        var tourToDelete = this.tourRepository.findById(id).orElseThrow(() -> new IdNotFoundException(Tables.tour.name()));
        this.tourRepository.delete(tourToDelete);

    }
}
