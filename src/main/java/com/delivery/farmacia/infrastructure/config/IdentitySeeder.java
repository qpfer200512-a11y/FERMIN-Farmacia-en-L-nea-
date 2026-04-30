package com.delivery.farmacia.infrastructure.config;

import com.delivery.farmacia.domain.model.Permission;
import com.delivery.farmacia.domain.model.Rol;
import com.delivery.farmacia.domain.model.Usuario;
import com.delivery.farmacia.domain.model.valueobjects.Email;
import com.delivery.farmacia.domain.repository.RolRepository;
import com.delivery.farmacia.domain.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

@Configuration
public class IdentitySeeder {

    @Bean
    public CommandLineRunner seedIdentity(
            RolRepository rolRepository,
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            Rol adminRole = rolRepository.findByName("ADMIN").orElseGet(() -> rolRepository.save(
                    Rol.create("ADMIN", Set.of(Permission.USERS_CRUD, Permission.ROLES_CRUD, Permission.ASSIGN_ROLES))
            ));

            Rol userRole = rolRepository.findByName("USER").orElseGet(() -> rolRepository.save(
                    Rol.create("USER", Set.of())
            ));

            Email adminEmail = Email.of("admin@demo.com");
            if (!usuarioRepository.existsByEmail(adminEmail)) {
                Usuario admin = Usuario.create(adminEmail, passwordEncoder.encode("Admin123"), Set.of(adminRole));
                usuarioRepository.save(admin);
            }

            Email userEmail = Email.of("user@demo.com");
            if (!usuarioRepository.existsByEmail(userEmail)) {
                Usuario user = Usuario.create(userEmail, passwordEncoder.encode("User123"), Set.of(userRole));
                usuarioRepository.save(user);
            }
        };
    }
}

