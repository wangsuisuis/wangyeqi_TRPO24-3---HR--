package com.example.hrmini;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Расчёт сводных показателей для страницы статистики.
 * 统计页汇总指标的计算。
 */
@Service
// @Service — бин сервиса: бизнес-логика
// @Service — 服务 bean：业务逻辑
// Отдельный сервис (а не метод контроллера): расчёт можно тестировать независимо.
// 单独的 service（不是控制器方法）：计算可以独立测试。
public class StatisticsService {

    /**
     * Строка отчёта «подразделение — численность — доля от максимума».
     * 报表行「部门 — 人数 — 相对最大值的比例」。
     */
    public record DepartmentStat(String name, long count, int percent) {
    }

    /**
     * Готовый набор показателей страницы.
     * 页面指标的汇总结果。
     */
    public record Summary(long totalEmployees, long totalDepartments, long totalUsers,
                          double averageYears, long withoutDepartment, long withoutEmail,
                          List<DepartmentStat> byDepartment) {
    }

    private final EmployeeRepository employees;
    private final DepartmentRepository departments;
    private final AppUserRepository users;

    public StatisticsService(EmployeeRepository employees, DepartmentRepository departments,
                             AppUserRepository users) {
        this.employees = employees;
        this.departments = departments;
        this.users = users;
    }

    @Transactional(readOnly = true)
    // @Transactional — открывает транзакцию; readOnly=true — только чтение; в тестах — откат
    // @Transactional — 开启事务；readOnly=true 只读；测试里回滚
    public Summary collect() {
        // findAll(): для учебного объёма приемлемо; на больших данных — count/group by.
        // findAll()：教学规模够用；数据量大时用 count/group by。
        List<Employee> all = employees.findAll();

        List<Object[]> grouped = employees.countGroupedByDepartment();
        long max = grouped.stream().mapToLong(row -> ((Number) row[1]).longValue()).max().orElse(0);
        List<DepartmentStat> byDepartment = new ArrayList<>();
        for (Object[] row : grouped) {
            long count = ((Number) row[1]).longValue();
            byDepartment.add(new DepartmentStat((String) row[0], count,
                    max == 0 ? 0 : (int) Math.round(count * 100.0 / max)));
        }

        double averageYears = all.stream()
                .filter(e -> e.getHireDate() != null)
                .mapToInt(e -> e.getYearsOfService() == null ? 0 : e.getYearsOfService())
                .average()
                .orElse(0.0);
        averageYears = Math.round(averageYears * 10) / 10.0;

        long withoutDepartment = all.stream().filter(e -> e.getDepartment() == null).count();
        long withoutEmail = all.stream().filter(e -> e.getEmail() == null || e.getEmail().isBlank()).count();

        return new Summary(all.size(), departments.count(), users.count(), averageYears,
                withoutDepartment, withoutEmail, byDepartment);
    }
}
