package com.delivery.farmacia.infrastructure.adapter.in.web;

import com.delivery.farmacia.infrastructure.integration.entidad.ConsultarDataEntidadRequest;
import com.delivery.farmacia.infrastructure.integration.entidad.ConsultarDataEntidadResult;
import com.delivery.farmacia.infrastructure.integration.entidad.EntidadConsultaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/integrations/entidad")
public class EntidadConsultaController {

    private final EntidadConsultaService entidadConsultaService;

    public EntidadConsultaController(EntidadConsultaService entidadConsultaService) {
        this.entidadConsultaService = entidadConsultaService;
    }

    @PostMapping("/consultar")
    public ResponseEntity<ConsultarDataEntidadResult> consultar(@Valid @RequestBody ConsultarDataEntidadRequest request) {
        return ResponseEntity.ok(entidadConsultaService.consultar(request));
    }
}

