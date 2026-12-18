package com.asa.best_travel.api.model.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Set;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class ReservationRequest implements Serializable {

    @Size(min = 18, max = 20, message = "The size have to a length between 18")
    @NotBlank(message = "Id Client is required")
    private String idClient;

    @Positive
    @NotNull(message = "Id hotel is required")
    private Long idHotel;

    @Min(value = 1, message = "Min one days to make reservation")
    @Max(value = 30, message = "Max 30 days to male reservation")
    @NotNull(message = "total days is required")
    private Integer totalDays;

    @Email(message = "Invalid email")
    private String email;
}
