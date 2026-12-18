package com.asa.best_travel.api.model.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class TourHotelRequest implements Serializable {

    @Positive
    @NotNull(message = "Id is required")
    private Long id;

    @Positive
    @NotNull(message = "total days is required")
    private Integer totalDays;
}
