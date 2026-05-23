package com.delivery.farmacia.application.port.in;

import com.delivery.farmacia.application.dto.command.RegisterCustomerCommand;
import com.delivery.farmacia.application.dto.response.RegisterCustomerResponse;

public interface RegisterCustomerUseCase {
    RegisterCustomerResponse register(RegisterCustomerCommand command);
}

