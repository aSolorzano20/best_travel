package com.asa.best_travel.api.model.responses;

import lombok.*;

@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Data
@SuperBuilder
public class ErrorResponse extends BaseErrorResponse {

    private String message;

}
