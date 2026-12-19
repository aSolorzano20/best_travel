package com.asa.best_travel.api.controller;

import com.asa.best_travel.api.model.request.ReservationRequest;
import com.asa.best_travel.api.model.responses.ErrorResponse;
import com.asa.best_travel.api.model.responses.ReservationResponse;
import com.asa.best_travel.infraestructure.abstract_services.IReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("reservation")
@AllArgsConstructor
@Tag(name="Reservation")
public class ReservationController {

    private final IReservationService reservationService;

    @ApiResponse(
            responseCode = "400",
            description = "When the request have a field invalid we response this",
            content = {
                    @Content(mediaType = "application/json",
                        schema = @Schema(implementation = ErrorResponse.class)
                    )
            }
    )
    @Operation(summary = "Save in system a Reservation with the fly passed in parameter")
    @PostMapping
    public ResponseEntity<ReservationResponse> post(@Valid @RequestBody ReservationRequest request) {

        return ResponseEntity.ok(reservationService.create(request));
    }

    @Operation(summary = "Return a Reservation with passed")
    @GetMapping(path = "{id}")
    public ResponseEntity<ReservationResponse> get(@PathVariable UUID id) {
        return ResponseEntity.ok(reservationService.read(id));
    }

    @Operation(summary = "Update Reservation")
    @PutMapping(path = "{id}")
    public ResponseEntity<ReservationResponse> put(@PathVariable UUID id, @Valid @RequestBody ReservationRequest request) {

        return ResponseEntity.ok(this.reservationService.update(request, id));
    }

    @Operation(summary = "Delete Reservation")
    @DeleteMapping(path = "{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {

        reservationService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Return a Reservation price given hotelId")
    @GetMapping
    public ResponseEntity<Map<String, BigDecimal>> getReservationPrice(@RequestParam Long hotelId, @RequestHeader(required = false) Currency currency) {

        if(Objects.isNull(currency)){
            currency = Currency.getInstance("USD");
        }

        return ResponseEntity.ok(Collections.singletonMap("hotelPrice", this.reservationService.getPrice(hotelId, currency)));
    }
}
