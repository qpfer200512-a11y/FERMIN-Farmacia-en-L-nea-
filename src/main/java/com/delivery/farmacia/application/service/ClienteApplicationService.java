package com.delivery.farmacia.application.service;

import com.delivery.farmacia.application.dto.command.ActualizarClienteCommand;
import com.delivery.farmacia.application.dto.command.RegistrarClienteCommand;
import com.delivery.farmacia.application.dto.response.ClienteResponse;
import com.delivery.farmacia.application.mapper.ClienteMapper;
import com.delivery.farmacia.application.port.in.ActualizarClienteUseCase;
import com.delivery.farmacia.application.port.in.BuscarClienteUseCase;
import com.delivery.farmacia.application.port.in.EliminarClienteUseCase;
import com.delivery.farmacia.application.port.in.RegistrarClienteUseCase;
import com.delivery.farmacia.domain.exception.ClienteNotFoundException;
import com.delivery.farmacia.domain.model.Cliente;
import com.delivery.farmacia.domain.model.valueobjects.*;
import com.delivery.farmacia.domain.repository.ClienteRepository;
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
public class ClienteApplicationService
        implements RegistrarClienteUseCase, BuscarClienteUseCase, ActualizarClienteUseCase, EliminarClienteUseCase {

    private static final Logger log = LoggerFactory.getLogger(ClienteApplicationService.class);

    private final ClienteRepository clienteRepository;
    private final ClienteMapper clienteMapper;

    public ClienteApplicationService(ClienteRepository clienteRepository,
                                      ClienteMapper clienteMapper) {
        this.clienteRepository = clienteRepository;
        this.clienteMapper = clienteMapper;
    }

    // ── RegistrarClienteUseCase ───────────────────────────────────────────

    @Override
    public ClienteResponse registrar(RegistrarClienteCommand command) {
        log.info("Registrando cliente con email: {}", command.getEmail());

        Email email = Email.of(command.getEmail());

        if (clienteRepository.existsByEmail(email)) {
            throw new BusinessException(ErrorCode.EMAIL_YA_REGISTRADO,
                    "Ya existe un cliente registrado con el email: " + command.getEmail());
        }

        Direccion direccionPrincipal = Direccion.of(
                command.getCalle(),
                command.getNumero(),
                command.getDistrito(),
                command.getCiudad(),
                command.getReferencia()
        );

        Telefono telefono = command.getTelefono() != null
                ? Telefono.of(command.getTelefono())
                : null;

        Cliente cliente = Cliente.registrar(
                command.getNombre(),
                command.getApellido(),
                email,
                telefono,
                direccionPrincipal
        );

        Cliente guardado = clienteRepository.save(cliente);
        log.info("Cliente registrado con ID: {}", guardado.getId());

        return clienteMapper.toResponse(guardado);
    }

    // ── BuscarClienteUseCase ──────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public ClienteResponse buscarPorId(UUID id) {
        Cliente cliente = clienteRepository.findById(ClienteId.of(id))
                .orElseThrow(() -> new ClienteNotFoundException(id));
        return clienteMapper.toResponse(cliente);
    }

    @Override
    @Transactional(readOnly = true)
    public ClienteResponse buscarPorEmail(String email) {
        Cliente cliente = clienteRepository.findByEmail(Email.of(email))
                .orElseThrow(() -> new ClienteNotFoundException(email));
        return clienteMapper.toResponse(cliente);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClienteResponse> listarTodos() {
        return clienteRepository.findAll().stream()
                .map(clienteMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClienteResponse> listarActivos() {
        return clienteRepository.findActivos().stream()
                .map(clienteMapper::toResponse)
                .toList();
    }

    // ── ActualizarClienteUseCase ───────────────────────────────────────────

    @Override
    public ClienteResponse actualizar(UUID id, ActualizarClienteCommand command) {
        Cliente cliente = clienteRepository.findById(ClienteId.of(id))
                .orElseThrow(() -> new ClienteNotFoundException(id));

        Telefono telefono = command.getTelefono() != null
                ? Telefono.of(command.getTelefono())
                : null;

        cliente.actualizarDatos(command.getNombre(), command.getApellido(), telefono);

        Direccion direccion = Direccion.of(
                command.getCalle(),
                command.getNumero(),
                command.getDistrito(),
                command.getCiudad(),
                command.getReferencia()
        );
        cliente.cambiarDireccionPrincipal(direccion);

        if (command.getActivo() != null) {
            if (command.getActivo()) cliente.activar();
            else cliente.desactivar();
        }

        Cliente guardado = clienteRepository.save(cliente);
        return clienteMapper.toResponse(guardado);
    }

    // ── EliminarClienteUseCase (soft delete) ───────────────────────────────

    @Override
    public void eliminar(UUID id) {
        Cliente cliente = clienteRepository.findById(ClienteId.of(id))
                .orElseThrow(() -> new ClienteNotFoundException(id));
        cliente.desactivar();
        clienteRepository.save(cliente);
    }
}
