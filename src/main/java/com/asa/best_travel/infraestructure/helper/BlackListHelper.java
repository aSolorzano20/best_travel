package com.asa.best_travel.infraestructure.helper;

import com.asa.best_travel.util.exceptions.ForbiddenCustomerException;
import org.springframework.stereotype.Component;

@Component
public class BlackListHelper {

    public void isInBlackList(String customerId) {

        if (customerId.equals("ForbiddenCustomerException")){
            throw new ForbiddenCustomerException();
        }

    }

}
