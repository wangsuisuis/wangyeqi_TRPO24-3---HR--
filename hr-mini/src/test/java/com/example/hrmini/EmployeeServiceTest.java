package com.example.hrmini;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Проверки бизнес-логики справочника: выдача страниц, поиск, сохранение
 * карточки с подразделением и удаление.
 * 名录业务逻辑测试：分页、搜索、带部门保存
 * 卡片以及删除。
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:hrmini-service-test;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=validate",
        "spring.flyway.enabled=true",
        "spring.flyway.locations=classpath:db/migration"
})
// @SpringBootTest — поднимает весь контекст приложения
// @SpringBootTest — 启动完整应用上下文
@TestPropertySource(properties = "spring.flyway.enabled=true")
// @TestPropertySource — переопределяет настройки (H2, flyway)
// @TestPropertySource — 覆盖配置（H2、flyway）
@Transactional
// @Transactional — открывает транзакцию; readOnly=true — только чтение; в тестах — откат
// @Transactional — 开启事务；readOnly=true 只读；测试里回滚
class EmployeeServiceTest {

    @Autowired
    // @Autowired — попросить Spring передать зависимость
    // @Autowired — 让 Spring 注入依赖
    private EmployeeService employeeService;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Test
    // @Test — один тестовый метод JUnit
    // @Test — 一个 JUnit 测试方法
    void pageReturnsFiveRecordsSortedByLastName() {
        Page<Employee> page = employeeService.page(null, "lastName", Sort.Direction.ASC, 0, 5);

        assertThat(page.getSize()).isEqualTo(5);
        assertThat(page.getContent()).hasSize(5);
        assertThat(page.getTotalElements()).isGreaterThanOrEqualTo(16);
        assertThat(page.getContent().get(0).getLastName())
                .isLessThanOrEqualTo(page.getContent().get(1).getLastName());
    }

    @Test
    void unknownSortFieldFallsBackToLastName() {
        Page<Employee> page = employeeService.page(null, "; DROP TABLE employees; --",
                Sort.Direction.ASC, 0, 5);

        assertThat(page.getContent()).isNotEmpty();
        assertThat(page.getContent().get(0).getLastName()).isNotBlank();
    }

    @Test
    void pageOutOfRangeReturnsEmptyContent() {
        Page<Employee> page = employeeService.page(null, "lastName", Sort.Direction.ASC, 999, 5);

        assertThat(page.getContent()).isEmpty();
        assertThat(page.getTotalPages()).isPositive();
    }

    @Test
    void searchFindsByLastNameAndPosition() {
        Page<Employee> byName = employeeService.page("иванов", "lastName", Sort.Direction.ASC, 0, 5);
        Page<Employee> byPosition = employeeService.page("бухгалтер", "lastName", Sort.Direction.ASC, 0, 5);

        assertThat(byName.getTotalElements()).isGreaterThanOrEqualTo(1);
        assertThat(byPosition.getTotalElements()).isGreaterThanOrEqualTo(1);
    }

    @Test
    void searchIgnoresCaseAndExtraSpaces() {
        Page<Employee> lower = employeeService.page("  пЕтРоВа  ", "lastName", Sort.Direction.ASC, 0, 5);

        assertThat(lower.getTotalElements()).isGreaterThanOrEqualTo(1);
        assertThat(lower.getContent().get(0).getLastName()).isEqualTo("Петрова");
    }

    @Test
    void saveCreatesEmployeeWithDepartment() {
        Employee employee = new Employee();
        employee.setLastName("Сервисов");
        employee.setFirstName("Тест");
        employee.setPosition("Инженер");

        Long departmentId = departmentRepository.findAll().get(0).getId();
        boolean created = employeeService.save(employee, departmentId);

        assertThat(created).isTrue();
        assertThat(employee.getId()).isNotNull();
        assertThat(employeeService.get(employee.getId()).getDepartment().getId()).isEqualTo(departmentId);
    }

    @Test
    void saveWithoutDepartmentLeavesFieldEmpty() {
        Employee employee = new Employee();
        employee.setLastName("Безотделов");
        employee.setFirstName("Тест");
        employee.setPosition("Стажёр");

        employeeService.save(employee, null);

        assertThat(employeeService.get(employee.getId()).getDepartment()).isNull();
    }

    @Test
    void saveExistingEmployeeUpdatesCard() {
        Long id = employeeService.page(null, "lastName", Sort.Direction.ASC, 0, 1)
                .getContent().get(0).getId();
        Employee existing = employeeService.get(id);
        existing.setPosition("Ведущий специалист");

        boolean created = employeeService.save(existing, null);

        assertThat(created).isFalse();
        assertThat(employeeService.get(id).getPosition()).isEqualTo("Ведущий специалист");
    }

    @Test
    void getMissingEmployeeThrowsException() {
        assertThatThrownBy(() -> employeeService.get(999_999L))
                .isInstanceOf(NoSuchElementException.class)
                .hasMessageContaining("не найден");
    }

    @Test
    void deleteRemovesEmployee() {
        Long id = employeeService.page(null, "lastName", Sort.Direction.ASC, 0, 1)
                .getContent().get(0).getId();

        employeeService.delete(id);

        assertThatThrownBy(() -> employeeService.get(id)).isInstanceOf(NoSuchElementException.class);
    }

    @Test
    void deleteMissingEmployeeThrowsException() {
        assertThatThrownBy(() -> employeeService.delete(999_999L))
                .isInstanceOf(NoSuchElementException.class);
    }
}
