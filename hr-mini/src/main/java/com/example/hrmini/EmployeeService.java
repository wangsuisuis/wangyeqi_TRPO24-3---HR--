package com.example.hrmini;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Бизнес-логика справочника сотрудников: постраничная выдача, поиск,
 * сохранение карточки вместе с подразделением и удаление записей.
 * Контроллеры работают через сервис и не содержат правил.
 */
@Service
public class EmployeeService {

    /** Допустимые поля сортировки: имя параметра -> путь в сущности. */
    private static final Map<String, String> SORTABLE = new LinkedHashMap<>();

    static {
        SORTABLE.put("lastName", "lastName");
        SORTABLE.put("firstName", "firstName");
        SORTABLE.put("position", "position");
        SORTABLE.put("hireDate", "hireDate");
        SORTABLE.put("department", "department.name");
    }

    private final EmployeeRepository employees;
    private final DepartmentRepository departments;

    public EmployeeService(EmployeeRepository employees, DepartmentRepository departments) {
        this.employees = employees;
        this.departments = departments;
    }

    public Map<String, String> sortableFields() {
        return SORTABLE;
    }

    /** Страница сотрудников с поиском; неверная сортировка откатывается к фамилии. */
    @Transactional(readOnly = true)
    public Page<Employee> page(String query, String sortKey, Sort.Direction direction, int page, int size) {
        String field = SORTABLE.getOrDefault(sortKey, "lastName");
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, field));
        return (query == null || query.isBlank())
                ? employees.findAll(pageable)
                : employees.search(query.trim(), pageable);
    }

    @Transactional(readOnly = true)
    public Employee get(Long id) {
        return employees.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Сотрудник не найден: " + id));
    }

    /** Сохраняет карточку: подразделение подставляется по идентификатору, пустой выбор даёт null. */
    @Transactional
    public boolean save(Employee employee, Long departmentId) {
        employee.setDepartment(departmentId == null ? null : departments.findById(departmentId)
                .orElseThrow(() -> new NoSuchElementException("Подразделение не найдено: " + departmentId)));
        boolean created = employee.getId() == null;
        employees.save(employee);
        return created;
    }

    @Transactional
    public void delete(Long id) {
        if (!employees.existsById(id)) {
            throw new NoSuchElementException("Сотрудник не найден: " + id);
        }
        employees.deleteById(id);
    }
}
