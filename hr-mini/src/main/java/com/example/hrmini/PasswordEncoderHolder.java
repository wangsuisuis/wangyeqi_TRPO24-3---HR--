package com.example.hrmini;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Небольшая обёртка, чтобы контроллеры не зависели напрямую от конкретной
 * реализации PasswordEncoder (BCrypt задаётся в SecurityConfig).
 * 小封装：让控制器不直接依赖具体的
 * PasswordEncoder 实现（BCrypt 在 SecurityConfig 中配置）。
 */
@Component
// @Component — простой бин Spring
// @Component — 普通 Spring bean
public class PasswordEncoderHolder {

    private final PasswordEncoder passwordEncoder;

    public PasswordEncoderHolder(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    public PasswordEncoder encoder() {
        return passwordEncoder;
    }
}
