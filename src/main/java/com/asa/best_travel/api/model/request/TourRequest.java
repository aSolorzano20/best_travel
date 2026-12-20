package com.asa.best_travel.api.model.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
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
public class TourRequest implements Serializable {

    @Size(min = 18, max = 20, message = "The size have to a length between 18")
    @NotBlank(message = "Id Client is required")
    public  String customerId;

    @Size(min = 1, message = "Min flight tour per tour")
    private Set<TourFlyRequest> flights;

    @Size(min = 1, message = "Min hotel tour per tour ")
    private Set<TourHotelRequest> hotels;

    @Email(message = "Invalid email")
    private String email;

}
