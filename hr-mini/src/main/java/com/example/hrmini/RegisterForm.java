package com.example.hrmini;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Форма регистрации. Отдельный объект нужен, чтобы валидировать только те поля,
 * которые заполняет пользователь: роль и признак активности назначаются сервером.
 * 注册表单。单独的 DTO 用来只校验用户填写的字段：
 * 角色和启用标志由服务端指定。
 */
public class RegisterForm {

    @NotBlank(message = "{user.username.required}")
    // @NotBlank — строка не пустая и не из пробелов
    // @NotBlank — 字符串不能为空/不能全是空格
    @Size(min = 3, max = 40, message = "{user.username.size.register}")
    // @Size — ограничение длины строки
    // @Size — 字符串长度限制
    private String username;

    @NotBlank(message = "{user.fullName.required}")
    @Size(max = 100, message = "{user.fullName.size}")
    private String fullName;

    @NotBlank(message = "{user.password.required}")
    // Минимум 3 символа — из-за демо-учёток (hr/123); для продакшена нужно 8+ и сложность.
    // 最少 3 位——因为演示账号（hr/123）；正式环境应 8 位以上并加复杂度要求。
    @Size(min = 3, max = 60, message = "{user.password.short}")
    private String password;

    @NotBlank(message = "{user.password.confirm.required}")
    private String confirmPassword;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }
}
