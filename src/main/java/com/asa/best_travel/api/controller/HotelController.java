package com.asa.best_travel.api.controller;

import com.asa.best_travel.api.model.responses.FlyResponse;
import com.asa.best_travel.api.model.responses.HotelResponse;
import com.asa.best_travel.infraestructure.abstract_services.IHotelService;
import com.asa.best_travel.util.enums.SortType;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Set;

@RestController
@RequestMapping("hotel")
@AllArgsConstructor
@Tag(name="Hotel")
public class HotelController {

    private final IHotelService hotelService;


    @GetMapping
    public ResponseEntity<Page<HotelResponse>> getAll(@RequestParam Integer page,
                                                      @RequestParam Integer size,
                                                      @RequestHeader(required = false) SortType sortType) {

        if(Objects.isNull(sortType)){
            sortType = SortType.NONE;
        }

        var response = this.hotelService.readAll(page, size, sortType);

        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }


    @GetMapping(path = "less_price")
    public ResponseEntity<Set<HotelResponse>> getLessPrice(@RequestParam BigDecimal price) {

        var response = this.hotelService.readLessPrice(price);

        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }


    @GetMapping(path = "between_price")
    public ResponseEntity<Set<HotelResponse>> getBetweenPrice(@RequestParam BigDecimal min,
                                                            @RequestParam BigDecimal max) {

        var response = this.hotelService.readBetweenPrices(min, max);

        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }

    @GetMapping(path = "rating")
    public ResponseEntity<Set<HotelResponse>> readGreaterThan(@RequestParam Integer rating) {

        if(rating > 4 ) {
            rating = 4;
        }
        if(rating < 1) {
            rating = 1;
        }

        var response = this.hotelService.readGreaterThan(rating);

        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }
}
