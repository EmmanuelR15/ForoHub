package com.alura.forohub.config;

import com.alura.forohub.entity.Usuario;
import com.alura.forohub.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Objects;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initDefaultUser(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            var email = "admin@forohub.com";
            var defaultPassword = "admin123";

            var usuarioOpt = usuarioRepository.findByEmail(email);
            if (usuarioOpt.isEmpty()) {
                var usuario = Usuario.builder()
                        .nombre("Admin ForoHub")
                        .email(email)
                        .password(passwordEncoder.encode(defaultPassword))
                        .activo(true)
                        .build();

                usuarioRepository.save(Objects.requireNonNull(usuario, "usuario"));
                return;
            }

            var usuario = usuarioOpt.get();
            var necesitaActualizar = false;

            if (!passwordEncoder.matches(defaultPassword, usuario.getPassword())) {
                usuario.setPassword(passwordEncoder.encode(defaultPassword));
                necesitaActualizar = true;
            }

            if (Boolean.FALSE.equals(usuario.getActivo())) {
                usuario.setActivo(true);
                necesitaActualizar = true;
            }

            if (necesitaActualizar) {
                usuarioRepository.save(Objects.requireNonNull(usuario, "usuario"));
            }
        };
    }
}
