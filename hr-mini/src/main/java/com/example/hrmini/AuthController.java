package com.example.hrmini;

import jakarta.validation.Valid;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Регистрация новых пользователей. Самостоятельно зарегистрироваться можно
 * только с ролью HR; повышение до ADMIN выполняет администратор.
 * 新用户注册。自助注册只能得到 HR 角色；
 * 提升为 ADMIN 由管理员执行。
 */
@Controller
public class AuthController {

    private final AppUserRepository userRepository;
    private final PasswordEncoderHolder encoderHolder;
    private final MessageSource messages;

    public AuthController(AppUserRepository userRepository, PasswordEncoderHolder encoderHolder,
                          MessageSource messages) {
        this.userRepository = userRepository;
        this.encoderHolder = encoderHolder;
        this.messages = messages;
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("form", new RegisterForm());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegisterForm form,
                           BindingResult binding,
                           RedirectAttributes ra) {

        // Проверка кодом + UNIQUE в БД. При гонке регистраций один получит
        // DataIntegrityViolation → 500; лучше ловить и показывать сообщение (известное ограничение).
        // 代码检查 + 数据库 UNIQUE。并发注册时一个会抛 DataIntegrityViolation → 500；
        // 更好是捕获并提示（已知局限）。
        if (form.getUsername() != null
                && userRepository.existsByUsernameIgnoreCase(form.getUsername().trim())) {
            binding.rejectValue("username", "user.username.exists",
                    "Пользователь с таким логином уже существует");
        }
        if (form.getPassword() != null && !form.getPassword().equals(form.getConfirmPassword())) {
            binding.rejectValue("confirmPassword", "user.password.mismatch", "Пароли не совпадают");
        }
        if (binding.hasErrors()) {
            return "register";
        }

        AppUser entity = new AppUser();
        entity.setUsername(form.getUsername().trim());
        entity.setFullName(form.getFullName().trim());
        entity.setPassword(encoderHolder.encoder().encode(form.getPassword()));
        entity.setRole(Role.HR);
        entity.setEnabled(true);
        userRepository.save(entity);

        ra.addFlashAttribute("successMessage", messages.getMessage("msg.register.done", null,
                LocaleContextHolder.getLocale()));
        return "redirect:/login";
    }
}
