package com.example.hrmini;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.ArrayList;
import java.util.List;

/**
 * Страница статистики: агрегированные показатели по справочнику сотрудников.
 */
@Controller
public class StatisticsController {

    /** Строка отчёта «подразделение — количество сотрудников — доля от максимума». */
    public record DepartmentStat(String name, long count, int percent) {
    }

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final AppUserRepository userRepository;

    public StatisticsController(EmployeeRepository employeeRepository,
                                DepartmentRepository departmentRepository,
                                AppUserRepository userRepository) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/statistics")
    public String statistics(Model model) {
        List<Employee> employees = employeeRepository.findAll();

        List<DepartmentStat> departmentStats = new ArrayList<>();
        long max = 0;
        for (Object[] row : employeeRepository.countGroupedByDepartment()) {
            max = Math.max(max, ((Number) row[1]).longValue());
        }
        for (Object[] row : employeeRepository.countGroupedByDepartment()) {
            long count = ((Number) row[1]).longValue();
            int percent = max == 0 ? 0 : (int) Math.round(count * 100.0 / max);
            departmentStats.add(new DepartmentStat((String) row[0], count, percent));
        }

        double averageYears = employees.stream()
                .filter(e -> e.getHireDate() != null)
                .mapToInt(e -> e.getYearsOfService() == null ? 0 : e.getYearsOfService())
                .average()
                .orElse(0.0);

        long withoutDepartment = employees.stream().filter(e -> e.getDepartment() == null).count();
        long withoutEmail = employees.stream().filter(e -> e.getEmail() == null || e.getEmail().isBlank()).count();

        model.addAttribute("totalEmployees", employees.size());
        model.addAttribute("totalDepartments", departmentRepository.count());
        model.addAttribute("totalUsers", userRepository.count());
        model.addAttribute("departmentStats", departmentStats);
        model.addAttribute("averageYears", Math.round(averageYears * 10) / 10.0);
        model.addAttribute("withoutDepartment", withoutDepartment);
        model.addAttribute("withoutEmail", withoutEmail);
        return "statistics";
    }
}
