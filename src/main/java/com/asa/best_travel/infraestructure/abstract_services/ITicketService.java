package com.asa.best_travel.infraestructure.abstract_services;

import com.asa.best_travel.api.model.request.TicketRequest;
import com.asa.best_travel.api.model.responses.TicketResponse;

import java.math.BigDecimal;
import java.util.UUID;

public interface ITicketService extends CrudServices<TicketRequest, TicketResponse, UUID> {

    BigDecimal findPrice(Long flyId);


}
