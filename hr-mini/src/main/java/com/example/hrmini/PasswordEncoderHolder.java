package com.example.hrmini;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Небольшая обёртка, чтобы контроллеры не зависели напрямую от конкретной
 * реализации PasswordEncoder (BCrypt задаётся в SecurityConfig).
 */
@Component
public class PasswordEncoderHolder {

    private final PasswordEncoder passwordEncoder;

    public PasswordEncoderHolder(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    public PasswordEncoder encoder() {
        return passwordEncoder;
    }
}
