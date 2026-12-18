package com.example.hrmini;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Comparator;
import java.util.List;

/**
 * Панель администратора: управление учётными записями и ролями.
 * Доступна только пользователям с ролью ADMIN (см. SecurityConfig).
 * 管理员面板：管理用户账号与角色。
 * 仅 ADMIN 角色可用（见 SecurityConfig）。
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AppUserRepository userRepository;
    private final EmployeeRepository employeeRepository;
    private final MessageSource messages;

    public AdminController(AppUserRepository userRepository, EmployeeRepository employeeRepository,
                           MessageSource messages) {
        this.userRepository = userRepository;
        this.employeeRepository = employeeRepository;
        this.messages = messages;
    }

    /**
     * Текст сообщения на языке текущего пользователя.
     * 按当前用户的语言返回消息文本。
     */
    private String message(String code, Object... args) {
        return messages.getMessage(code, args, LocaleContextHolder.getLocale());
    }

    @GetMapping("/users")
    public String users(Model model) {
        List<AppUser> users = userRepository.findAll();
        users.sort(Comparator.comparing(AppUser::getRole).thenComparing(AppUser::getUsername));
        model.addAttribute("users", users);
        model.addAttribute("roles", Role.values());
        return "admin-users";
    }

    /**
     * Изменение роли пользователя — функция, доступная исключительно администратору.
     * 修改用户角色——仅管理员可用的功能。
     */
    @PostMapping("/users/{id}/role")
    public String changeRole(@PathVariable Long id,
                             @RequestParam Role role,
                             Authentication authentication,
                             RedirectAttributes ra) {

        AppUser user = userRepository.findById(id)
                .orElseThrow(() -> new java.util.NoSuchElementException("Пользователь не найден: " + id));

        if (user.getUsername().equalsIgnoreCase(authentication.getName()) && role != Role.ADMIN) {
            ra.addFlashAttribute("errorMessage", message("msg.admin.cannotDemote"));
            return "redirect:/admin/users";
        }

        long admins = userRepository.findAll().stream().filter(u -> u.getRole() == Role.ADMIN).count();
        if (user.getRole() == Role.ADMIN && role != Role.ADMIN && admins <= 1) {
            ra.addFlashAttribute("errorMessage", message("msg.admin.lastAdmin"));
            return "redirect:/admin/users";
        }

        user.setRole(role);
        userRepository.save(user);
        ra.addFlashAttribute("successMessage", message("msg.admin.roleChanged", user.getUsername(), role));
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/enabled")
    public String toggleEnabled(@PathVariable Long id,
                                @RequestParam boolean enabled,
                                Authentication authentication,
                                RedirectAttributes ra) {
        AppUser user = userRepository.findById(id)
                .orElseThrow(() -> new java.util.NoSuchElementException("Пользователь не найден: " + id));

        if (user.getUsername().equalsIgnoreCase(authentication.getName())) {
            ra.addFlashAttribute("errorMessage", message("msg.admin.cannotBlockSelf"));
            return "redirect:/admin/users";
        }

        user.setEnabled(enabled);
        userRepository.save(user);
        ra.addFlashAttribute("successMessage", message(enabled ? "msg.admin.unblocked" : "msg.admin.blocked", user.getUsername()));
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id,
                             Authentication authentication,
                             RedirectAttributes ra) {
        AppUser user = userRepository.findById(id)
                .orElseThrow(() -> new java.util.NoSuchElementException("Пользователь не найден: " + id));

        if (user.getUsername().equalsIgnoreCase(authentication.getName())) {
            ra.addFlashAttribute("errorMessage", message("msg.admin.cannotDeleteSelf"));
            return "redirect:/admin/users";
        }

        userRepository.delete(user);
        ra.addFlashAttribute("successMessage", message("msg.admin.deleted", user.getUsername()));
        return "redirect:/admin/users";
    }

    /**
     * Удаление сотрудника — тоже прерогатива администратора.
     * 删除员工同样是管理员的权限。
     */
    @PostMapping("/employees/{id}/delete")
    public String deleteEmployee(@PathVariable Long id, RedirectAttributes ra) {
        if (!employeeRepository.existsById(id)) {
            throw new java.util.NoSuchElementException("Сотрудник не найден: " + id);
        }
        employeeRepository.deleteById(id);
        ra.addFlashAttribute("successMessage", message("msg.employee.deleted"));
        return "redirect:/employees";
    }
}
