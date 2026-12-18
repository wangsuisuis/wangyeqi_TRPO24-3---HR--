package com.example.hrmini;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Учётная запись пользователя системы (хранится в БД, пароль — BCrypt-хеш).
 * 系统用户账号（保存在数据库，密码为 BCrypt 哈希）。
 */
@Entity
// @Entity — класс = таблица базы данных
// @Entity — 类对应数据库表
@Table(name = "app_users")
// @Table — имя таблицы в БД
// @Table — 数据库表名
public class AppUser {

    @Id
    // @Id — первичный ключ
    // @Id — 主键
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // @GeneratedValue — id генерирует БД (IDENTITY, автоинкремент)
    // @GeneratedValue — id 由数据库自增生成（IDENTITY）
    private Long id;

    @NotBlank(message = "{user.username.required}")
    // @NotBlank — строка не пустая и не из пробелов
    // @NotBlank — 字符串不能为空/不能全是空格
    @Size(min = 2, max = 40, message = "{user.username.size}")
    // @Size — ограничение длины строки
    // @Size — 字符串长度限制
    @Column(nullable = false, unique = true, length = 40)
    // @Column — колонка БД: имя, nullable, length
    // @Column — 数据库列：列名、可空、长度
    private String username;

    @Column(nullable = false, length = 100)
    private String password;

    @NotBlank(message = "{user.fullName.required}")
    @Size(max = 100, message = "{user.fullName.size}")
    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @NotNull(message = "{user.role.required}")
    // @NotNull — значение не null
    // @NotNull — 值不能是 null
    @Enumerated(EnumType.STRING)
    // @Enumerated — enum хранится в БД строкой (HR / ADMIN)
    // @Enumerated — 枚举按字符串存库（HR / ADMIN）
    @Column(nullable = false, length = 20)
    private Role role;

    @Column(nullable = false)
    private boolean enabled = true;

    public AppUser() {
    }

    public AppUser(String username, String password, String fullName, Role role) {
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.role = role;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}
