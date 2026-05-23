package com.delivery.farmacia.infrastructure.adapter.in.web;

import com.delivery.farmacia.application.dto.command.LoginCommand;
import com.delivery.farmacia.application.dto.command.RegisterCustomerCommand;
import com.delivery.farmacia.application.dto.command.VerifyMfaCommand;
import com.delivery.farmacia.application.dto.response.LoginResponse;
import com.delivery.farmacia.application.dto.response.MeResponse;
import com.delivery.farmacia.application.dto.response.RegisterCustomerResponse;
import com.delivery.farmacia.application.dto.response.TokenResponse;
import com.delivery.farmacia.application.port.in.AuthUseCase;
import com.delivery.farmacia.application.port.in.RegisterCustomerUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Auth", description = "Autenticación (login + MFA + JWT)")
public class AuthController {

    private final AuthUseCase authUseCase;
    private final RegisterCustomerUseCase registerCustomerUseCase;

    public AuthController(AuthUseCase authUseCase, RegisterCustomerUseCase registerCustomerUseCase) {
        this.authUseCase = authUseCase;
        this.registerCustomerUseCase = registerCustomerUseCase;
    }

    @PostMapping("/login")
    @Operation(summary = "Login (step 1)", description = "Valida credenciales y genera un desafío MFA")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginCommand command) {
        return ResponseEntity.ok(authUseCase.login(command));
    }

    @PostMapping("/mfa/verify")
    @Operation(summary = "Verificar MFA (step 2)", description = "Valida el código MFA y entrega JWT")
    public ResponseEntity<TokenResponse> verifyMfa(@Valid @RequestBody VerifyMfaCommand command) {
        return ResponseEntity.ok(authUseCase.verifyMfa(command));
    }

    @PostMapping("/register")
    @Operation(summary = "Registro", description = "Registra un usuario (rol USER) y su cliente asociado")
    public ResponseEntity<RegisterCustomerResponse> register(@Valid @RequestBody RegisterCustomerCommand command) {
        return ResponseEntity.ok(registerCustomerUseCase.register(command));
    }

    @GetMapping("/me")
    @Operation(summary = "Perfil actual", description = "Retorna datos del usuario autenticado")
    public ResponseEntity<MeResponse> me(Authentication authentication) {
        return ResponseEntity.ok(authUseCase.me(authentication.getName()));
    }
}
