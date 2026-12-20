package com.asa.best_travel.api.model.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class TicketRequest implements Serializable {

    @Positive
    @NotNull(message = "Id Client is required")
    private String idClient;

    @Positive
    @NotNull(message = "Id fly is required")
    private Long idFly;

    @Email(message = "Invalid email")
    private String email;
}
