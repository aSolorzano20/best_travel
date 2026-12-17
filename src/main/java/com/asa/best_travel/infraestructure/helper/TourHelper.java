package com.asa.best_travel.infraestructure.helper;


import com.asa.best_travel.domain.entity.*;
import com.asa.best_travel.domain.repositories.ReservationRepository;
import com.asa.best_travel.domain.repositories.TicketRepository;
import com.asa.best_travel.util.enums.BestTravleUtil;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static com.asa.best_travel.infraestructure.services.ReservationService.charges_price_percentage;
import static com.asa.best_travel.infraestructure.services.TicketService.charger_price_percentage;

@Transactional
@Component
@AllArgsConstructor
public class TourHelper {

    private final TicketRepository ticketRepository;
    private final ReservationRepository reservationRepository;

    public Set<TicketEntity> createTickets(Set<FlyEntity> flights, CustomerEntity customer) {

        var response = new HashSet<TicketEntity>(flights.size());

        flights.forEach( fly -> {
            var ticketToPersist = TicketEntity.builder()
                    .id(UUID.randomUUID())
                    .fly(fly)
                    .customer(customer)
                    .price(fly.getPrice().add(fly.getPrice().multiply(charger_price_percentage)))
                    .purchaseDate(LocalDate.now())
                    .arrivalDate(BestTravleUtil.getRandomLatter())
                    .departureDate(BestTravleUtil.getRandomSoon())
                    .build();

            response.add(this.ticketRepository.save(ticketToPersist));
        });
            return response;
    }


    public Set<ReservationEntity> createReservation(HashMap<HotelEntity, Integer> hotels, CustomerEntity customer) {

        var response = new HashSet<ReservationEntity>(hotels.size());

        hotels.forEach((hotel, totalDays) -> {

            var reservationToPersist = ReservationEntity.builder()
                    .id(UUID.randomUUID())
                    .hotel(hotel)
                    .customer(customer)
                    .totalDays(totalDays)
                    .dateTimeReservation(LocalDateTime.now())
                    .dateStart(LocalDate.now())
                    .dateEnd(LocalDate.now())
                    .price(hotel.getPrice().add(hotel.getPrice().multiply(charges_price_percentage)))
                    .build();

            response.add(this.reservationRepository.save(reservationToPersist));

        });

        return response;
    }

    public TicketEntity createTicket(FlyEntity fly, CustomerEntity customer) {

        var ticketToPersist = TicketEntity.builder()
                .id(UUID.randomUUID())
                .fly(fly)
                .customer(customer)
                .price(fly.getPrice().add(fly.getPrice().multiply(charger_price_percentage)))
                .purchaseDate(LocalDate.now())
                .arrivalDate(BestTravleUtil.getRandomLatter())
                .departureDate(BestTravleUtil.getRandomSoon())
                .build();

        return this.ticketRepository.save(ticketToPersist);
    }

    public ReservationEntity createReservation(HotelEntity hotel, CustomerEntity customer, Integer totalDays) {

        var reservationToPersist = ReservationEntity.builder()
                .id(UUID.randomUUID())
                .hotel(hotel)
                .customer(customer)
                .totalDays(totalDays)
                .dateTimeReservation(LocalDateTime.now())
                .dateStart(LocalDate.now())
                .dateEnd(LocalDate.now())
                .price(hotel.getPrice().add(hotel.getPrice().multiply(charges_price_percentage)))
                .build();

        return this.reservationRepository.save(reservationToPersist);
    }
}
