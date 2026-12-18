package com.example.hrmini;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.TestPropertySource;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Проверка поиска и агрегации на уровне доступа к данным.
 * Используется встроенная H2 и те же миграции Flyway, что и в рабочем профиле.
 * 数据访问层的搜索与聚合测试。
 * 使用内嵌 H2 和与运行 profile 相同的 Flyway 迁移。
 */
// Тесты идут на H2 с теми же миграциями Flyway: быстро и без сервера; прод — PostgreSQL.
// 测试用 H2 + 同样的 Flyway 迁移：快且免服务器；生产用 PostgreSQL。
@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:hrmini-repo-test;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=validate",
        "spring.flyway.enabled=true",
        "spring.flyway.locations=classpath:db/migration"
})
// @DataJpaTest — поднимает только JPA-слой (быстрее)
// @DataJpaTest — 只启动 JPA 层（更快）
@TestPropertySource(properties = "spring.flyway.enabled=true")
// @TestPropertySource — переопределяет настройки (H2, flyway)
// @TestPropertySource — 覆盖配置（H2、flyway）
class EmployeeRepositoryTest {

    @Autowired
    // @Autowired — попросить Spring передать зависимость
    // @Autowired — 让 Spring 注入依赖
    private EmployeeRepository employeeRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    // @Test — один тестовый метод JUnit
    // @Test — 一个 JUnit 测试方法
    void searchFindsEmployeeByLastNamePart() {
        Page<Employee> found = employeeRepository.search("иванов",
                PageRequest.of(0, 10, Sort.by("lastName")));

        assertThat(found.getTotalElements()).isGreaterThanOrEqualTo(1);
        assertThat(found.getContent())
                .anyMatch(e -> e.getLastName().equalsIgnoreCase("Иванов"));

        // поиск по ФИО целиком тоже должен срабатывать
        // 按完整姓名搜索也应生效
        Page<Employee> byFullName = employeeRepository.search("Григорьева Светлана Петровна",
                PageRequest.of(0, 10));
        assertThat(byFullName.getTotalElements()).isGreaterThanOrEqualTo(1);
        assertThat(byFullName.getContent())
                .anyMatch(e -> e.getFullName().equalsIgnoreCase("Григорьева Светлана Петровна"));
    }

    @Test
    void searchMatchesPositionAndDepartment() {
        Page<Employee> byPosition = employeeRepository.search("программист",
                PageRequest.of(0, 20));
        assertThat(byPosition.getTotalElements()).isGreaterThanOrEqualTo(1);

        Page<Employee> byDepartment = employeeRepository.search("бухгалтерия",
                PageRequest.of(0, 20));
        assertThat(byDepartment.getTotalElements()).isGreaterThanOrEqualTo(1);
    }

    @Test
    void searchReturnsEmptyPageForUnknownQuery() {
        Page<Employee> found = employeeRepository.search("неттакогосотрудника",
                PageRequest.of(0, 10));
        assertThat(found.getTotalElements()).isZero();
        assertThat(found.getContent()).isEmpty();
    }

    @Test
    void countsEmployeesGroupedByDepartment() {
        assertThat(employeeRepository.countGroupedByDepartment()).isNotEmpty();
        long total = employeeRepository.count();
        long grouped = employeeRepository.countGroupedByDepartment().stream()
                .mapToLong(row -> ((Number) row[1]).longValue())
                .sum();
        assertThat(grouped).isEqualTo(total);
    }

    @Test
    void savesNewEmployeeWithDepartment() {
        Department department = departmentRepository.findByNameIgnoreCase("Отдел кадров").orElseThrow();

        Employee employee = new Employee();
        employee.setLastName("Проверкин");
        employee.setFirstName("Тест");
        employee.setPosition("Специалист");
        employee.setHireDate(LocalDate.of(2024, 1, 15));
        employee.setDepartment(department);
        entityManager.persistAndFlush(employee);
        entityManager.clear();

        Employee saved = employeeRepository.findById(employee.getId()).orElseThrow();
        assertThat(saved.getDepartment().getName()).isEqualTo("Отдел кадров");
        assertThat(saved.getFullName()).isEqualTo("Проверкин Тест");
    }
}
