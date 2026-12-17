package com.asa.best_travel;

import com.asa.best_travel.domain.repositories.*;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BestTravelApplication {

	private final HotelRepository hotelRepository;
	private final FlyRepository flyRepository;
	private final TicketRepository ticketRepository;
	private final ReservationRepository reservationRepository;
	private final TourRepository tourRepository;
	private final CustomerRepository customerRepository;

	private BestTravelApplication(HotelRepository hotelRepository,
								  FlyRepository flyRepository,
								  TicketRepository ticketRepository,
								  ReservationRepository reservationRepository,
								  TourRepository tourRepository,
								  CustomerRepository customerRepository) {
		this.hotelRepository = hotelRepository;
		this.flyRepository = flyRepository;
		this.ticketRepository = ticketRepository;
		this.reservationRepository = reservationRepository;
		this.tourRepository = tourRepository;
		this.customerRepository = customerRepository;

	}

	public static void main(String[] args) {
		SpringApplication.run(BestTravelApplication.class, args);
	}



}
