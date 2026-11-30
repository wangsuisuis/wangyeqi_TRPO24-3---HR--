package com.example.hrmini;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Контроллер справочника сотрудников: просмотр, поиск, сортировка,
 * постраничный вывод, создание, редактирование и удаление записей.
 */
@Controller
public class MainController {

    /** Белый список полей сортировки: исключает подстановку произвольного выражения. */
    private static final Map<String, String> SORTABLE = new LinkedHashMap<>();

    static {
        SORTABLE.put("lastName", "lastName");
        SORTABLE.put("firstName", "firstName");
        SORTABLE.put("position", "position");
        SORTABLE.put("hireDate", "hireDate");
        SORTABLE.put("department", "department.name");
    }

    private static final int PAGE_SIZE = 5;

    private final EmployeeRepository repo;
    private final DepartmentRepository deptRepo;

    public MainController(EmployeeRepository repo, DepartmentRepository deptRepo) {
        this.repo = repo;
        this.deptRepo = deptRepo;
    }

    @GetMapping("/")
    public String root() {
        return "redirect:/employees";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/about")
    public String about() {
        return "about";
    }

    /**
     * Список сотрудников с поиском, сортировкой и пагинацией.
     * Некорректные параметры (страница вне диапазона, неизвестное поле сортировки)
     * не приводят к ошибке — подставляются значения по умолчанию.
     */
    @GetMapping("/employees")
    public String list(@RequestParam(required = false) String q,
                       @RequestParam(defaultValue = "lastName") String sort,
                       @RequestParam(defaultValue = "asc") String dir,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {

        String sortField = SORTABLE.getOrDefault(sort, "lastName");
        Sort.Direction direction = "desc".equalsIgnoreCase(dir) ? Sort.Direction.DESC : Sort.Direction.ASC;

        if (page < 0) {
            page = 0;
        }

        PageRequest pageable = PageRequest.of(page, PAGE_SIZE, Sort.by(direction, sortField));
        Page<Employee> employeePage = (q == null || q.isBlank())
                ? repo.findAll(pageable)
                : repo.search(q.trim(), pageable);

        // Если запрошена страница за пределами диапазона — показываем последнюю непустую
        if (page > 0 && employeePage.isEmpty() && employeePage.getTotalPages() > 0) {
            page = Math.max(0, employeePage.getTotalPages() - 1);
            pageable = PageRequest.of(page, PAGE_SIZE, Sort.by(direction, sortField));
            employeePage = (q == null || q.isBlank()) ? repo.findAll(pageable) : repo.search(q.trim(), pageable);
        }

        model.addAttribute("employees", employeePage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", employeePage.getTotalPages());
        model.addAttribute("totalItems", employeePage.getTotalElements());
        model.addAttribute("q", q);
        model.addAttribute("sort", SORTABLE.containsKey(sort) ? sort : "lastName");
        model.addAttribute("dir", direction == Sort.Direction.DESC ? "desc" : "asc");
        return "employees";
    }

    @GetMapping("/employees/new")
    public String createForm(Model model) {
        model.addAttribute("employee", new Employee());
        model.addAttribute("departments", deptRepo.findAll());
        return "employee-form";
    }

    /**
     * Создание новой записи либо сохранение изменений существующей.
     * Подразделение принимается отдельным параметром departmentId:
     * так пустой выбор корректно превращается в null, без «пустого» объекта Department.
     */
    @PostMapping("/employees")
    public String save(@Valid @ModelAttribute("employee") Employee employee,
                       BindingResult binding,
                       @RequestParam(required = false) Long departmentId,
                       Model model,
                       RedirectAttributes ra) {

        if (binding.hasErrors()) {
            model.addAttribute("departments", deptRepo.findAll());
            return "employee-form";
        }

        if (departmentId != null) {
            Department department = deptRepo.findById(departmentId)
                    .orElseThrow(() -> new NoSuchElementException("Подразделение не найдено: " + departmentId));
            employee.setDepartment(department);
        } else {
            employee.setDepartment(null);
        }

        boolean isNew = employee.getId() == null;
        repo.save(employee);

        ra.addFlashAttribute("successMessage",
                isNew ? "Сотрудник успешно добавлен" : "Данные сотрудника сохранены");
        return "redirect:/employees";
    }

    @GetMapping("/employees/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        Employee employee = repo.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Сотрудник не найден: " + id));
        model.addAttribute("employee", employee);
        model.addAttribute("departments", deptRepo.findAll());
        return "employee-form";
    }

    @PostMapping("/employees/{id}/delete")
    public String delete(@PathVariable Long id) {
        if (!repo.existsById(id)) {
            throw new NoSuchElementException("Сотрудник не найден: " + id);
        }
        repo.deleteById(id);
        return "redirect:/employees";
    }

    /** Список подразделений (справочник) — только просмотр. */
    @GetMapping("/departments")
    public String departments(Model model) {
        List<Department> departments = deptRepo.findAll();
        model.addAttribute("departments", departments);
        return "departments";
    }
}
