package com.delivery.farmacia.application.service;

import com.delivery.farmacia.application.dto.command.CreateRoleCommand;
import com.delivery.farmacia.application.dto.command.CreateUserCommand;
import com.delivery.farmacia.application.dto.command.LoginCommand;
import com.delivery.farmacia.application.dto.command.UpdateRoleCommand;
import com.delivery.farmacia.application.dto.command.UpdateUserCommand;
import com.delivery.farmacia.application.dto.command.VerifyMfaCommand;
import com.delivery.farmacia.application.dto.response.LoginResponse;
import com.delivery.farmacia.application.dto.response.MeResponse;
import com.delivery.farmacia.application.dto.response.RoleResponse;
import com.delivery.farmacia.application.dto.response.TokenResponse;
import com.delivery.farmacia.application.dto.response.UserAdminResponse;
import com.delivery.farmacia.application.port.in.AdminRoleUseCase;
import com.delivery.farmacia.application.port.in.AdminUserUseCase;
import com.delivery.farmacia.application.port.in.AuthUseCase;
import com.delivery.farmacia.domain.model.MfaChallenge;
import com.delivery.farmacia.domain.model.Permission;
import com.delivery.farmacia.domain.model.Rol;
import com.delivery.farmacia.domain.model.Usuario;
import com.delivery.farmacia.domain.model.valueobjects.Email;
import com.delivery.farmacia.domain.model.valueobjects.RolId;
import com.delivery.farmacia.domain.model.valueobjects.UsuarioId;
import com.delivery.farmacia.domain.repository.MfaChallengeRepository;
import com.delivery.farmacia.domain.repository.RolRepository;
import com.delivery.farmacia.domain.repository.UsuarioRepository;
import com.delivery.farmacia.infrastructure.security.JwtService;
import com.delivery.farmacia.shared.annotation.UseCase;
import com.delivery.farmacia.shared.exception.BusinessException;
import com.delivery.farmacia.shared.exception.ErrorCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@UseCase
@Transactional
public class IdentityApplicationService implements AuthUseCase, AdminRoleUseCase, AdminUserUseCase {

    private static final Logger log = LoggerFactory.getLogger(IdentityApplicationService.class);

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final MfaChallengeRepository mfaChallengeRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public IdentityApplicationService(
            UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            MfaChallengeRepository mfaChallengeRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.mfaChallengeRepository = mfaChallengeRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Override
    public LoginResponse login(LoginCommand command) {
        Email email = Email.of(command.getEmail());
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException(ErrorCode.CREDENCIALES_INVALIDAS, "Credenciales inválidas"));

        if (!usuario.isEnabled()) {
            throw new BusinessException(ErrorCode.ACCESO_DENEGADO, "Usuario deshabilitado");
        }

        if (!passwordEncoder.matches(command.getPassword(), usuario.getPasswordHash())) {
            throw new BusinessException(ErrorCode.CREDENCIALES_INVALIDAS, "Credenciales inválidas");
        }

        String code = generateOtp6();
        String codeHash = passwordEncoder.encode(code);
        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(5);
        MfaChallenge challenge = new MfaChallenge(
                UUID.randomUUID(),
                usuario.getId(),
                codeHash,
                expiresAt,
                false,
                LocalDateTime.now()
        );
        mfaChallengeRepository.save(challenge);

        log.info("MFA generado para usuario={}", usuario.getEmail().value());

        return LoginResponse.builder()
                .mfaRequired(true)
                .mfaToken(challenge.id().toString())
                .mfaCode(code)
                .build();
    }

    @Override
    public TokenResponse verifyMfa(VerifyMfaCommand command) {
        UUID challengeId;
        try {
            challengeId = UUID.fromString(command.getMfaToken());
        } catch (Exception ex) {
            throw new BusinessException(ErrorCode.TOKEN_INVALIDO, "mfaToken inválido");
        }

        MfaChallenge challenge = mfaChallengeRepository.findById(challengeId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TOKEN_INVALIDO, "MFA no encontrado"));

        if (challenge.used()) {
            throw new BusinessException(ErrorCode.TOKEN_INVALIDO, "MFA ya usado");
        }
        if (LocalDateTime.now().isAfter(challenge.expiresAt())) {
            throw new BusinessException(ErrorCode.TOKEN_INVALIDO, "MFA expirado");
        }
        if (!passwordEncoder.matches(command.getCode(), challenge.codeHash())) {
            throw new BusinessException(ErrorCode.CREDENCIALES_INVALIDAS, "Código MFA inválido");
        }

        Usuario usuario = usuarioRepository.findById(challenge.usuarioId())
                .orElseThrow(() -> new BusinessException(ErrorCode.USUARIO_NO_ENCONTRADO, "Usuario no encontrado"));

        if (!usuario.isEnabled()) {
            throw new BusinessException(ErrorCode.ACCESO_DENEGADO, "Usuario deshabilitado");
        }

        mfaChallengeRepository.markUsed(challenge.id());

        String token = jwtService.generateAccessToken(usuario);
        return TokenResponse.builder()
                .tokenType("Bearer")
                .accessToken(token)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public MeResponse me(String email) {
        Usuario usuario = usuarioRepository.findByEmail(Email.of(email))
                .orElseThrow(() -> new BusinessException(ErrorCode.USUARIO_NO_ENCONTRADO, "Usuario no encontrado"));

        List<String> roles = usuario.getRoles().stream().map(Rol::getName).distinct().toList();
        List<String> permissions = usuario.getRoles().stream()
                .flatMap(r -> r.getPermissions().stream())
                .distinct()
                .map(Permission::name)
                .toList();

        return MeResponse.builder()
                .id(usuario.getId().value())
                .email(usuario.getEmail().value())
                .roles(roles)
                .permissions(permissions)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoleResponse> listRoles() {
        return rolRepository.findAll().stream().map(this::toRoleResponse).toList();
    }

    @Override
    public RoleResponse createRole(CreateRoleCommand command) {
        String name = normalizeRoleName(command.getName());
        if (rolRepository.existsByName(name)) {
            throw new BusinessException(ErrorCode.OPERACION_NO_PERMITIDA, "El rol ya existe");
        }
        Set<Permission> permissions = parsePermissions(command.getPermissions());
        Rol rol = Rol.create(name, permissions);
        Rol saved = rolRepository.save(rol);
        return toRoleResponse(saved);
    }

    @Override
    public RoleResponse updateRole(UUID id, UpdateRoleCommand command) {
        Rol rol = rolRepository.findById(RolId.of(id))
                .orElseThrow(() -> new BusinessException(ErrorCode.OPERACION_NO_PERMITIDA, "Rol no encontrado"));

        if (command.getName() != null && !command.getName().isBlank()) {
            String nextName = normalizeRoleName(command.getName());
            if (!nextName.equals(rol.getName()) && rolRepository.existsByName(nextName)) {
                throw new BusinessException(ErrorCode.OPERACION_NO_PERMITIDA, "El rol ya existe");
            }
            rol.rename(nextName);
        }

        if (command.getPermissions() != null) {
            rol.replacePermissions(parsePermissions(command.getPermissions()));
        }

        Rol saved = rolRepository.save(rol);
        return toRoleResponse(saved);
    }

    @Override
    public void deleteRole(UUID id) {
        Rol rol = rolRepository.findById(RolId.of(id))
                .orElseThrow(() -> new BusinessException(ErrorCode.OPERACION_NO_PERMITIDA, "Rol no encontrado"));
        if ("ADMIN".equals(rol.getName()) || "USER".equals(rol.getName())) {
            throw new BusinessException(ErrorCode.OPERACION_NO_PERMITIDA, "No se puede eliminar este rol");
        }
        rolRepository.delete(rol.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserAdminResponse> listUsers() {
        return usuarioRepository.findAll().stream().map(this::toUserAdminResponse).toList();
    }

    @Override
    public UserAdminResponse createUser(CreateUserCommand command) {
        Email email = Email.of(command.getEmail());
        if (usuarioRepository.existsByEmail(email)) {
            throw new BusinessException(ErrorCode.OPERACION_NO_PERMITIDA, "El usuario ya existe");
        }

        Set<Rol> roles = resolveRolesForUser(command.getRoleIds());
        Usuario usuario = Usuario.create(email, passwordEncoder.encode(command.getPassword()), roles);
        Usuario saved = usuarioRepository.save(usuario);
        return toUserAdminResponse(saved);
    }

    @Override
    public UserAdminResponse updateUser(UUID id, UpdateUserCommand command) {
        Usuario usuario = usuarioRepository.findById(UsuarioId.of(id))
                .orElseThrow(() -> new BusinessException(ErrorCode.USUARIO_NO_ENCONTRADO, "Usuario no encontrado"));

        if (command.getEnabled() != null) {
            usuario.setEnabled(command.getEnabled());
        }
        if (command.getPassword() != null && !command.getPassword().isBlank()) {
            usuario.setPasswordHash(passwordEncoder.encode(command.getPassword()));
        }
        if (command.getRoleIds() != null) {
            usuario.replaceRoles(resolveRolesForUser(command.getRoleIds()));
        }

        Usuario saved = usuarioRepository.save(usuario);
        return toUserAdminResponse(saved);
    }

    @Override
    public void deleteUser(UUID id) {
        usuarioRepository.delete(UsuarioId.of(id));
    }

    private RoleResponse toRoleResponse(Rol rol) {
        return RoleResponse.builder()
                .id(rol.getId().value())
                .name(rol.getName())
                .permissions(rol.getPermissions().stream().map(Permission::name).sorted().toList())
                .build();
    }

    private UserAdminResponse toUserAdminResponse(Usuario usuario) {
        return UserAdminResponse.builder()
                .id(usuario.getId().value())
                .email(usuario.getEmail().value())
                .enabled(usuario.isEnabled())
                .roles(usuario.getRoles().stream().map(Rol::getName).sorted().toList())
                .build();
    }

    private Set<Rol> resolveRolesForUser(List<String> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return rolRepository.findByName("USER").map(Set::of)
                    .orElseThrow(() -> new BusinessException(ErrorCode.OPERACION_NO_PERMITIDA, "Rol USER no existe"));
        }

        Set<Rol> roles = new HashSet<>();
        for (String roleId : roleIds) {
            if (roleId == null || roleId.isBlank()) continue;
            Rol rol = rolRepository.findById(RolId.of(roleId))
                    .orElseThrow(() -> new BusinessException(ErrorCode.OPERACION_NO_PERMITIDA, "Rol no encontrado"));
            roles.add(rol);
        }
        if (roles.isEmpty()) {
            throw new BusinessException(ErrorCode.OPERACION_NO_PERMITIDA, "Se requieren roles");
        }
        return roles;
    }

    private Set<Permission> parsePermissions(List<String> permissions) {
        Set<Permission> result = new HashSet<>();
        if (permissions == null) return result;
        for (String p : permissions) {
            if (p == null || p.isBlank()) continue;
            try {
                result.add(Permission.valueOf(p.trim().toUpperCase()));
            } catch (Exception ex) {
                throw new BusinessException(ErrorCode.VALIDACION_ERROR, "Permiso inválido: " + p);
            }
        }
        return result;
    }

    private String normalizeRoleName(String name) {
        if (name == null) throw new BusinessException(ErrorCode.VALIDACION_ERROR, "Nombre de rol requerido");
        return name.trim().toUpperCase();
    }

    private String generateOtp6() {
        int value = (int) (Math.random() * 900000) + 100000;
        return Integer.toString(value);
    }
}

