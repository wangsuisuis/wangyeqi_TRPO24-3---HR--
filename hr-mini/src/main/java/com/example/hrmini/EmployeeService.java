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
 * 员工名录的业务逻辑：分页、搜索、
 * 带部门保存卡片、删除记录。
 * 控制器通过服务工作，不含业务规则。
 */
@Service
// @Service — бин сервиса: бизнес-логика
// @Service — 服务 bean：业务逻辑
public class EmployeeService {

    /**
     * Допустимые поля сортировки: имя параметра -> путь в сущности.
     * 允许排序的字段：参数名 -> 实体属性路径。
     */
    // В списке есть firstName: сортировать по имени можно через URL, хотя столбца в таблице нет.
    // 白名单含 firstName：可通过 URL 按名排序，表格里没有该列。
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

    // Не используется — остаток ранней версии, можно удалить.
    // 未被使用——早期版本遗留，可以删除。
    public Map<String, String> sortableFields() {
        return SORTABLE;
    }

    /**
     * Страница сотрудников с поиском; неверная сортировка откатывается к фамилии.
     * 带搜索的员工分页；非法排序字段回退到按姓排序。
     */
    // readOnly = true: подсказка JDBC и запрет изменений; транзакция закрывается после чтения.
    // readOnly = true：给 JDBC 的提示并禁止修改；读完后事务关闭。
    @Transactional(readOnly = true)
    // @Transactional — открывает транзакцию; readOnly=true — только чтение; в тестах — откат
    // @Transactional — 开启事务；readOnly=true 只读；测试里回滚
    public Page<Employee> page(String query, String sortKey, Sort.Direction direction, int page, int size) {
        String field = SORTABLE.getOrDefault(sortKey, "lastName");
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, field));
        return (query == null || query.isBlank())
                ? employees.findAll(pageable)
                : employees.search(query.trim(), pageable);
    }

    @Transactional(readOnly = true)
    // @Transactional — открывает транзакцию; readOnly=true — только чтение; в тестах — откат
    // @Transactional — 开启事务；readOnly=true 只读；测试里回滚
    public Employee get(Long id) {
        return employees.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Сотрудник не найден: " + id));
    }

    /**
     * Сохраняет карточку: подразделение подставляется по идентификатору, пустой выбор даёт null.
     * 保存卡片：按 id 解析部门，未选择则为 null。
     */
    @Transactional
    // @Transactional — открывает транзакцию; readOnly=true — только чтение; в тестах — откат
    // @Transactional — 开启事务；readOnly=true 只读；测试里回滚
    public boolean save(Employee employee, Long departmentId) {
        employee.setDepartment(departmentId == null ? null : departments.findById(departmentId)
                .orElseThrow(() -> new NoSuchElementException("Подразделение не найдено: " + departmentId)));
        // id приходит скрытым полем формы: id == null — новая запись, иначе обновление.
        // id 由表单隐藏字段传来：id == null 为新建，否则是更新。
        boolean created = employee.getId() == null;
        employees.save(employee);
        return created;
    }

    @Transactional
    // @Transactional — открывает транзакцию; readOnly=true — только чтение; в тестах — откат
    // @Transactional — 开启事务；readOnly=true 只读；测试里回滚
    public void delete(Long id) {
        if (!employees.existsById(id)) {
            throw new NoSuchElementException("Сотрудник не найден: " + id);
        }
        employees.deleteById(id);
    }
}
