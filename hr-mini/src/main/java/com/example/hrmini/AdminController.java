package com.example.hrmini;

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
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AppUserRepository userRepository;
    private final EmployeeRepository employeeRepository;

    public AdminController(AppUserRepository userRepository, EmployeeRepository employeeRepository) {
        this.userRepository = userRepository;
        this.employeeRepository = employeeRepository;
    }

    @GetMapping("/users")
    public String users(Model model) {
        List<AppUser> users = userRepository.findAll();
        users.sort(Comparator.comparing(AppUser::getRole).thenComparing(AppUser::getUsername));
        model.addAttribute("users", users);
        model.addAttribute("roles", Role.values());
        return "admin-users";
    }

    /** Изменение роли пользователя — функция, доступная исключительно администратору. */
    @PostMapping("/users/{id}/role")
    public String changeRole(@PathVariable Long id,
                             @RequestParam Role role,
                             Authentication authentication,
                             RedirectAttributes ra) {

        AppUser user = userRepository.findById(id)
                .orElseThrow(() -> new java.util.NoSuchElementException("Пользователь не найден: " + id));

        if (user.getUsername().equalsIgnoreCase(authentication.getName()) && role != Role.ADMIN) {
            ra.addFlashAttribute("errorMessage", "Нельзя понизить собственную роль администратора");
            return "redirect:/admin/users";
        }

        long admins = userRepository.findAll().stream().filter(u -> u.getRole() == Role.ADMIN).count();
        if (user.getRole() == Role.ADMIN && role != Role.ADMIN && admins <= 1) {
            ra.addFlashAttribute("errorMessage", "В системе должен остаться хотя бы один администратор");
            return "redirect:/admin/users";
        }

        user.setRole(role);
        userRepository.save(user);
        ra.addFlashAttribute("successMessage", "Роль пользователя " + user.getUsername() + " изменена на " + role);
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
            ra.addFlashAttribute("errorMessage", "Нельзя заблокировать собственную учётную запись");
            return "redirect:/admin/users";
        }

        user.setEnabled(enabled);
        userRepository.save(user);
        ra.addFlashAttribute("successMessage", "Учётная запись " + user.getUsername() + (enabled ? " разблокирована" : " заблокирована"));
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id,
                             Authentication authentication,
                             RedirectAttributes ra) {
        AppUser user = userRepository.findById(id)
                .orElseThrow(() -> new java.util.NoSuchElementException("Пользователь не найден: " + id));

        if (user.getUsername().equalsIgnoreCase(authentication.getName())) {
            ra.addFlashAttribute("errorMessage", "Нельзя удалить собственную учётную запись");
            return "redirect:/admin/users";
        }

        userRepository.delete(user);
        ra.addFlashAttribute("successMessage", "Пользователь " + user.getUsername() + " удалён");
        return "redirect:/admin/users";
    }

    /** Удаление сотрудника — тоже прерогатива администратора. */
    @PostMapping("/employees/{id}/delete")
    public String deleteEmployee(@PathVariable Long id, RedirectAttributes ra) {
        if (!employeeRepository.existsById(id)) {
            throw new java.util.NoSuchElementException("Сотрудник не найден: " + id);
        }
        employeeRepository.deleteById(id);
        ra.addFlashAttribute("successMessage", "Сотрудник удалён");
        return "redirect:/employees";
    }
}
