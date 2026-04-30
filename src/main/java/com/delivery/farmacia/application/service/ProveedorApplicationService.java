package com.delivery.farmacia.application.service;

import com.delivery.farmacia.application.dto.command.RegistrarProveedorCommand;
import com.delivery.farmacia.application.dto.response.ProveedorResponse;
import com.delivery.farmacia.application.mapper.ProveedorMapper;
import com.delivery.farmacia.application.port.in.BuscarProveedorUseCase;
import com.delivery.farmacia.application.port.in.RegistrarProveedorUseCase;
import com.delivery.farmacia.domain.exception.ProveedorNotFoundException;
import com.delivery.farmacia.domain.model.Proveedor;
import com.delivery.farmacia.domain.model.valueobjects.*;
import com.delivery.farmacia.domain.repository.ProveedorRepository;
import com.delivery.farmacia.shared.annotation.UseCase;
import com.delivery.farmacia.shared.exception.BusinessException;
import com.delivery.farmacia.shared.exception.ErrorCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@UseCase
@Transactional
public class ProveedorApplicationService
        implements RegistrarProveedorUseCase, BuscarProveedorUseCase {

    private static final Logger log = LoggerFactory.getLogger(ProveedorApplicationService.class);

    private final ProveedorRepository proveedorRepository;
    private final ProveedorMapper proveedorMapper;

    public ProveedorApplicationService(ProveedorRepository proveedorRepository,
                                        ProveedorMapper proveedorMapper) {
        this.proveedorRepository = proveedorRepository;
        this.proveedorMapper = proveedorMapper;
    }

    @Override
    public ProveedorResponse registrar(RegistrarProveedorCommand command) {
        log.info("Registrando proveedor con RUC: {}", command.getRuc());

        if (proveedorRepository.existsByRuc(command.getRuc())) {
            throw new BusinessException(ErrorCode.PROVEEDOR_YA_EXISTE,
                    "Ya existe un proveedor con el RUC: " + command.getRuc());
        }

        Proveedor proveedor = Proveedor.crear(
                command.getRazonSocial(),
                command.getRuc(),
                Email.of(command.getEmail()),
                command.getTelefono() != null ? Telefono.of(command.getTelefono()) : null,
                command.getCalle() != null ? Direccion.of(
                        command.getCalle(), command.getNumero(),
                        command.getDistrito(), command.getCiudad(),
                        command.getReferencia()) : null,
                command.getContactoNombre()
        );

        Proveedor guardado = proveedorRepository.save(proveedor);
        log.info("Proveedor registrado con ID: {}", guardado.getId());
        return proveedorMapper.toResponse(guardado);
    }

    @Override
    @Transactional(readOnly = true)
    public ProveedorResponse buscarPorId(UUID id) {
        Proveedor proveedor = proveedorRepository.findById(ProveedorId.of(id))
                .orElseThrow(() -> new ProveedorNotFoundException(id));
        return proveedorMapper.toResponse(proveedor);
    }

    @Override
    @Transactional(readOnly = true)
    public ProveedorResponse buscarPorRuc(String ruc) {
        Proveedor proveedor = proveedorRepository.findByRuc(ruc)
                .orElseThrow(() -> new ProveedorNotFoundException(ruc));
        return proveedorMapper.toResponse(proveedor);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProveedorResponse> listarTodos() {
        return proveedorRepository.findAll().stream()
                .map(proveedorMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProveedorResponse> listarActivos() {
        return proveedorRepository.findActivos().stream()
                .map(proveedorMapper::toResponse)
                .toList();
    }
}
