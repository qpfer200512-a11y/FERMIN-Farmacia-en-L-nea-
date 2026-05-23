package com.delivery.farmacia.application.service;

import com.delivery.farmacia.application.dto.command.RegisterCustomerCommand;
import com.delivery.farmacia.application.dto.response.RegisterCustomerResponse;
import com.delivery.farmacia.application.port.in.RegisterCustomerUseCase;
import com.delivery.farmacia.domain.model.Cliente;
import com.delivery.farmacia.domain.model.Rol;
import com.delivery.farmacia.domain.model.Usuario;
import com.delivery.farmacia.domain.model.valueobjects.Direccion;
import com.delivery.farmacia.domain.model.valueobjects.Email;
import com.delivery.farmacia.domain.model.valueobjects.Telefono;
import com.delivery.farmacia.domain.repository.ClienteRepository;
import com.delivery.farmacia.domain.repository.RolRepository;
import com.delivery.farmacia.domain.repository.UsuarioRepository;
import com.delivery.farmacia.shared.annotation.UseCase;
import com.delivery.farmacia.shared.exception.BusinessException;
import com.delivery.farmacia.shared.exception.ErrorCode;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@UseCase
@Transactional
public class RegisterCustomerApplicationService implements RegisterCustomerUseCase {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final ClienteRepository clienteRepository;
    private final PasswordEncoder passwordEncoder;

    public RegisterCustomerApplicationService(
            UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            ClienteRepository clienteRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.clienteRepository = clienteRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public RegisterCustomerResponse register(RegisterCustomerCommand command) {
        Email email = Email.of(command.getEmail());

        if (usuarioRepository.existsByEmail(email)) {
            throw new BusinessException(ErrorCode.OPERACION_NO_PERMITIDA, "El usuario ya existe");
        }
        if (clienteRepository.existsByEmail(email)) {
            throw new BusinessException(ErrorCode.EMAIL_YA_REGISTRADO, "Ya existe un cliente registrado con el email: " + command.getEmail());
        }

        Rol userRole = rolRepository.findByName("USER")
                .orElseThrow(() -> new BusinessException(ErrorCode.OPERACION_NO_PERMITIDA, "Rol USER no existe"));

        Usuario usuario = Usuario.create(email, passwordEncoder.encode(command.getPassword()), Set.of(userRole));
        Usuario savedUser = usuarioRepository.save(usuario);

        Telefono telefono = command.getTelefono() != null && !command.getTelefono().isBlank()
                ? Telefono.of(command.getTelefono())
                : null;

        Direccion direccion = toDireccionOrNull(
                command.getCalle(),
                command.getNumero(),
                command.getDistrito(),
                command.getCiudad(),
                command.getReferencia()
        );

        Cliente cliente = Cliente.registrar(
                command.getNombre(),
                command.getApellido(),
                email,
                telefono,
                direccion
        );
        Cliente savedCliente = clienteRepository.save(cliente);

        return RegisterCustomerResponse.builder()
                .ok(true)
                .userId(savedUser.getId().value())
                .clienteId(savedCliente.getId().value())
                .build();
    }

    private Direccion toDireccionOrNull(String calle, String numero, String distrito, String ciudad, String referencia) {
        if (calle == null || calle.isBlank()) return null;
        if (distrito == null || distrito.isBlank()) return null;
        if (ciudad == null || ciudad.isBlank()) return null;
        return Direccion.of(calle.trim(), numero, distrito.trim(), ciudad.trim(), referencia);
    }
}

