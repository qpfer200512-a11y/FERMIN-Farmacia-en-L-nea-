package com.delivery.farmacia.application.port.in;

import com.delivery.farmacia.application.dto.command.LoginCommand;
import com.delivery.farmacia.application.dto.command.VerifyMfaCommand;
import com.delivery.farmacia.application.dto.response.LoginResponse;
import com.delivery.farmacia.application.dto.response.MeResponse;
import com.delivery.farmacia.application.dto.response.TokenResponse;

public interface AuthUseCase {
    LoginResponse login(LoginCommand command);

    TokenResponse verifyMfa(VerifyMfaCommand command);

    MeResponse me(String email);
}

