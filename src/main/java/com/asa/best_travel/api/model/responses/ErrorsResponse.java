package com.asa.best_travel.api.model.responses;

import lombok.*;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Data
@SuperBuilder
public class ErrorsResponse extends BaseErrorResponse {

    private List<String> errors;

}
