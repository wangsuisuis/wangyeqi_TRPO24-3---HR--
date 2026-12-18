package com.example.hrmini;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Конфигурация безопасности: аутентификация по учётным записям из БД,
 * пароли хранятся в виде BCrypt-хешей, разграничение прав по ролям HR / ADMIN.
 * 安全配置：按数据库中的账号认证，
 * 密码以 BCrypt 哈希保存，按 HR / ADMIN 角色划分权限。
 */
@Configuration
// @Configuration — класс объявляет бины (@Bean)
// @Configuration — 配置类：声明 bean（@Bean）
@EnableWebSecurity
// @EnableWebSecurity — включает настройку Spring Security
// @EnableWebSecurity — 启用 Spring Security 配置
public class SecurityConfig {

    @Bean
    // @Bean — метод возвращает объект под управлением Spring
    // @Bean — 方法的返回值交给 Spring 管理
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    // @Bean — метод возвращает объект под управлением Spring
    // @Bean — 方法的返回值交给 Spring 管理
    public UserDetailsService userDetailsService(AppUserRepository userRepository) {
        return username -> userRepository.findByUsernameIgnoreCase(username)
                .map(user -> User.withUsername(user.getUsername())
                        .password(user.getPassword())
                        // roles() добавляет префикс ROLE_, hasRole("ADMIN") его подставляет — правила совпадают.
                        // roles() 会自动加 ROLE_ 前缀，hasRole("ADMIN") 也自动补前缀——对得上。
                        .roles(user.getRole().name())
                        .disabled(!user.isEnabled())
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден: " + username));
    }

    @Bean
    // @Bean — метод возвращает объект под управлением Spring
    // @Bean — 方法的返回值交给 Spring 管理
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // Открытые страницы: вход, регистрация, статика, страницы ошибок
                        // 开放页面：登录、注册、静态资源、错误页
                        // /error в permitAll: иначе страница ошибки требовала бы вход (403 вместо 404).
                        // /error 放行：否则错误页也要登录（403 而不是 404）。
                        .requestMatchers("/login", "/register", "/css/**", "/js/**", "/error").permitAll()
                        // Консоль H2 доступна только в профиле h2 и только администратору
                        // H2 控制台仅在 h2 profile 下可用，且仅管理员
                        .requestMatchers("/h2-console/**").hasRole("ADMIN")
                        // Управление пользователями и удаление сотрудников — только ADMIN
                        // 用户管理与删除员工——仅 ADMIN
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/employees/*/delete").hasRole("ADMIN")
                        // Всё остальное — только после аутентификации
                        // 其余全部——登录后才能访问
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/employees", true)
                        .failureUrl("/login?error")
                        .permitAll())
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll())
                // sameOrigin — чтобы работала H2-консоль (она в frame); заодно защита от clickjacking.
                // sameOrigin——让 H2 控制台（frame）可用；同时防点击劫持。
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
                // CSRF отключён только для /h2-console: консоль H2 не умеет токен; она только для ADMIN и профиля h2.
                // 仅对 /h2-console 关闭 CSRF：H2 控制台不支持 token；它只对 ADMIN 且只在 h2 profile 下开放。
                .csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"));
        return http.build();
    }
}
