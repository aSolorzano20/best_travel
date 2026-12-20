package com.asa.best_travel.infraestructure.services;

import com.asa.best_travel.api.model.request.ReservationRequest;
import com.asa.best_travel.api.model.responses.HotelResponse;
import com.asa.best_travel.api.model.responses.ReservationResponse;
import com.asa.best_travel.domain.entity.ReservationEntity;
import com.asa.best_travel.domain.repositories.CustomerRepository;
import com.asa.best_travel.domain.repositories.HotelRepository;
import com.asa.best_travel.domain.repositories.ReservationRepository;
import com.asa.best_travel.infraestructure.abstract_services.IReservationService;
import com.asa.best_travel.infraestructure.helper.ApiCurrencyConnectorHelper;
import com.asa.best_travel.infraestructure.helper.BlackListHelper;
import com.asa.best_travel.infraestructure.helper.CustomerHelper;
import com.asa.best_travel.infraestructure.helper.EmailHelper;
import com.asa.best_travel.util.enums.Tables;
import com.asa.best_travel.util.exceptions.IdNotFoundException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Currency;
import java.util.Objects;
import java.util.UUID;

@Transactional
@Service
@Slf4j
@AllArgsConstructor
public class ReservationService implements IReservationService {

    public static final BigDecimal charges_price_percentage = BigDecimal.valueOf(0.25);

    private final CustomerRepository customerRepository;
    private final HotelRepository hotelRepository;
    private final ReservationRepository reservationRepository;
    private final CustomerHelper customerHelper;
    private final BlackListHelper blackListHelper;
    private final ApiCurrencyConnectorHelper apiCurrencyConnectorHelper;
    private final EmailHelper emailHelper;

    @Override
    public ReservationResponse create(ReservationRequest request) {

        blackListHelper.isInBlackList(request.getIdClient());
        var hotel = this.hotelRepository.findById(request.getIdHotel()).orElseThrow(() -> new IdNotFoundException(Tables.hotel.name()));
        var customer = this.customerRepository.findById(request.getIdClient()).orElseThrow(() -> new IdNotFoundException(Tables.customer.name()));

        var reservationToPersist = ReservationEntity.builder()
                .id(UUID.randomUUID())
                .hotel(hotel)
                .customer(customer)
                .totalDays(request.getTotalDays())
                .dateTimeReservation(LocalDateTime.now())
                .dateStart(LocalDate.now())
                .dateEnd(LocalDate.now())
                .price(hotel.getPrice().add(hotel.getPrice().multiply(charges_price_percentage)))
                .build();

        var reservationPersisted = this.reservationRepository.save(reservationToPersist);
        this.customerHelper.increase(customer.getDni(), ReservationService.class);

        if(Objects.nonNull(request.getEmail())) {
            this.emailHelper.sendMail(request.getEmail(), customer.getFullName(), Tables.reservation.name());
        }

        return this.entityToResponse(reservationPersisted);
    }

    @Override
    public ReservationResponse read(UUID uuid) {
        var response = reservationRepository.findById(uuid).orElseThrow(() -> new IdNotFoundException(Tables.reservation.name()));
        return this.entityToResponse(response);
    }

    @Override
    public ReservationResponse update(ReservationRequest request, UUID id) {

        var hotel = this.hotelRepository.findById(request.getIdHotel()).orElseThrow(() -> new IdNotFoundException(Tables.hotel.name()));
        var reservationToUpdate = this.reservationRepository.findById(id).orElseThrow(() -> new IdNotFoundException(Tables.reservation.name()));
        reservationToUpdate.setHotel(hotel);
        reservationToUpdate.setTotalDays(request.getTotalDays());
        reservationToUpdate.setDateTimeReservation(LocalDateTime.now());
        reservationToUpdate.setDateStart(LocalDate.now());
        reservationToUpdate.setDateEnd(LocalDate.now().plusDays(request.getTotalDays()));
        reservationToUpdate.setPrice(hotel.getPrice().add(hotel.getPrice().multiply(charges_price_percentage)));

        var reservationPersisted = this.reservationRepository.save(reservationToUpdate);

        log.info("Reservation updated with id {}", reservationToUpdate.getId());

        return this.entityToResponse(reservationPersisted);
    }

    @Override
    public void delete(UUID id) {

        var reservationToDelete = reservationRepository.findById(id).orElseThrow(() -> new IdNotFoundException(Tables.reservation.name()));
        this.reservationRepository.delete(reservationToDelete);
    }

    @Override
    public BigDecimal getPrice(Long hotelId, Currency currency) {

        var hotel = hotelRepository.findById(hotelId).orElseThrow(() -> new IdNotFoundException(Tables.hotel.name()));
        var priceInEur = hotel.getPrice().add(hotel.getPrice().multiply(charges_price_percentage));

        if(currency.equals(Currency.getInstance("EUR"))){
            return priceInEur;
        }

        var currencyDTO = this.apiCurrencyConnectorHelper.getCurrency(currency);
        log.info("API currency in {}, response {}", currencyDTO.getExchangeDate().toString(), currencyDTO.getRates());

        return priceInEur.multiply(currencyDTO.getRates().get(currency));
    }

    private ReservationResponse entityToResponse(ReservationEntity entity) {

        var response = new ReservationResponse();
        BeanUtils.copyProperties(entity, response);

        var hotelResponse = new HotelResponse();
        BeanUtils.copyProperties(entity.getHotel(), hotelResponse);

        response.setHotel(hotelResponse);

        return response;

    }
}
