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
// @Controller — принимает HTTP-запросы и возвращает имя шаблона
// @Controller — 控制器：接收 HTTP 请求并返回模板名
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
    // @GetMapping — обрабатывает GET-запрос (показать страницу)
    // @GetMapping — GET 请求（显示页面）
    public String registerForm(Model model) {
        model.addAttribute("form", new RegisterForm());
        return "register";
    }

    @PostMapping("/register")
    // @PostMapping — обрабатывает POST-запрос (сохранить, удалить, войти)
    // @PostMapping — POST 请求（保存、删除、登录）
    public String register(@Valid @ModelAttribute("form") RegisterForm form,
    // @Valid — запускает валидацию (@NotBlank, @Size …), ошибки — в BindingResult
    // @Valid — 触发校验，错误进 BindingResult
    // @ModelAttribute — связывает поля формы с объектом и кладёт его в модель
    // @ModelAttribute — 把表单字段绑定到对象并放进模型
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
