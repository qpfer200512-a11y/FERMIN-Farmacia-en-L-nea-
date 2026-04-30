package com.delivery.farmacia.infrastructure.security;

import com.delivery.farmacia.domain.model.Usuario;
import com.delivery.farmacia.domain.model.valueobjects.Email;
import com.delivery.farmacia.domain.repository.UsuarioRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.HashSet;

@Service
public class AuthUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public AuthUserDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByEmail(Email.of(username))
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));

        var authorities = new HashSet<SimpleGrantedAuthority>();
        usuario.getRoles().forEach(r -> {
            authorities.add(new SimpleGrantedAuthority("ROLE_" + r.getName()));
            r.getPermissions().forEach(p -> authorities.add(new SimpleGrantedAuthority("PERM_" + p.name())));
        });

        return new AuthUserDetails(
                usuario.getEmail().value(),
                usuario.getPasswordHash(),
                usuario.isEnabled(),
                authorities
        );
    }
}

