package com.asa.best_travel.api.model.responses;

import lombok.*;

import java.io.Serializable;

@NoArgsConstructor
@AllArgsConstructor
@Data
@SuperBuilder
public class BaseErrorResponse implements Serializable {

    private String status;
    private Integer code;

}
