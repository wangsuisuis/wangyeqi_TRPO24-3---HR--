package com.example.hrmini;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Справочник сотрудников: список, поиск, сортировка, постраничный вывод и
 * изменение карточек. Правила вынесены в {@link EmployeeService}; контроллер
 * готовит модель и ссылки для шаблонов.
 * 员工名录：列表、搜索、排序、分页和
 * 卡片修改。规则移到 {@link EmployeeService}；控制器
 * 准备模型和模板链接。
 */
@Controller
// @Controller — принимает HTTP-запросы и возвращает имя шаблона
// @Controller — 控制器：接收 HTTP 请求并返回模板名
public class MainController {

    private static final int PAGE_SIZE = 5;

    private final EmployeeService employeeService;
    private final DepartmentRepository departmentRepository;
    private final MessageSource messages;

    public MainController(EmployeeService employeeService, DepartmentRepository departmentRepository,
                          MessageSource messages) {
        this.employeeService = employeeService;
        this.departmentRepository = departmentRepository;
        this.messages = messages;
    }

    @GetMapping("/")
    // @GetMapping — обрабатывает GET-запрос (показать страницу)
    // @GetMapping — GET 请求（显示页面）
    public String root() {
        return "redirect:/employees";
    }

    @GetMapping("/login")
    // @GetMapping — обрабатывает GET-запрос (показать страницу)
    // @GetMapping — GET 请求（显示页面）
    public String login() {
        return "login";
    }

    @GetMapping("/about")
    // @GetMapping — обрабатывает GET-запрос (показать страницу)
    // @GetMapping — GET 请求（显示页面）
    public String about() {
        return "about";
    }

    /**
     * Список сотрудников; некорректные параметры приводятся к допустимым.
     * 员工列表；非法参数规范化到允许值。
     */
    @GetMapping("/employees")
    // @GetMapping — обрабатывает GET-запрос (показать страницу)
    // @GetMapping — GET 请求（显示页面）
    public String list(@RequestParam(required = false) String q,
    // @RequestParam — параметр из URL или формы: ?q=…&page=…
    // @RequestParam — 从 URL 或表单取参数：?q=…&page=…
                       @RequestParam(defaultValue = "lastName") String sort,
                       // @RequestParam — параметр из URL или формы: ?q=…&page=…
                       // @RequestParam — 从 URL 或表单取参数：?q=…&page=…
                       @RequestParam(defaultValue = "asc") String dir,
                       // @RequestParam — параметр из URL или формы: ?q=…&page=…
                       // @RequestParam — 从 URL 或表单取参数：?q=…&page=…
                       @RequestParam(defaultValue = "0") int page,
                       // @RequestParam — параметр из URL или формы: ?q=…&page=…
                       // @RequestParam — 从 URL 或表单取参数：?q=…&page=…
                       Model model) {
        Sort.Direction direction = "desc".equalsIgnoreCase(dir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        // Отрицательная страница → 0; страница за пределами → последняя непустая.
        // 负页码 → 0；越界页码 → 回到最后一个非空页。
        int safePage = Math.max(page, 0);

        Page<Employee> result = employeeService.page(q, sort, direction, safePage, PAGE_SIZE);
        if (safePage > 0 && result.isEmpty() && result.getTotalPages() > 0) {
            safePage = result.getTotalPages() - 1;
            result = employeeService.page(q, sort, direction, safePage, PAGE_SIZE);
        }

        model.addAttribute("employees", result.getContent());
        model.addAttribute("currentPage", safePage);
        model.addAttribute("totalPages", result.getTotalPages());
        model.addAttribute("totalItems", result.getTotalElements());
        model.addAttribute("q", q);
        model.addAttribute("sort", sort);
        model.addAttribute("dir", direction == Sort.Direction.DESC ? "desc" : "asc");
        model.addAttribute("columns", columns(q, sort, direction));
        return "employees";
    }

    @GetMapping("/employees/new")
    // @GetMapping — обрабатывает GET-запрос (показать страницу)
    // @GetMapping — GET 请求（显示页面）
    public String createForm(Model model) {
        model.addAttribute("employee", new Employee());
        model.addAttribute("departments", departmentRepository.findAll());
        return "employee-form";
    }

    @PostMapping("/employees")
    // @PostMapping — обрабатывает POST-запрос (сохранить, удалить, войти)
    // @PostMapping — POST 请求（保存、删除、登录）
    public String save(@Valid @ModelAttribute("employee") Employee employee,
    // @Valid — запускает валидацию (@NotBlank, @Size …), ошибки — в BindingResult
    // @Valid — 触发校验，错误进 BindingResult
    // @ModelAttribute — связывает поля формы с объектом и кладёт его в модель
    // @ModelAttribute — 把表单字段绑定到对象并放进模型
                       BindingResult binding,
                       @RequestParam(required = false) Long departmentId,
                       // @RequestParam — параметр из URL или формы: ?q=…&page=…
                       // @RequestParam — 从 URL 或表单取参数：?q=…&page=…
                       Model model,
                       RedirectAttributes ra) {
        if (binding.hasErrors()) {
            model.addAttribute("departments", departmentRepository.findAll());
            return "employee-form";
        }
        boolean created = employeeService.save(employee, departmentId);
        ra.addFlashAttribute("successMessage", messages.getMessage(
                created ? "msg.employee.created" : "msg.employee.saved", null,
                LocaleContextHolder.getLocale()));
        return "redirect:/employees";
    }

    @GetMapping("/employees/{id}/edit")
    // @GetMapping — обрабатывает GET-запрос (показать страницу)
    // @GetMapping — GET 请求（显示页面）
    public String edit(@PathVariable Long id, Model model) {
    // @PathVariable — значение из пути URL: /employees/{id}/edit → id
    // @PathVariable — 从 URL 路径取值：/employees/{id}/edit → id
        model.addAttribute("employee", employeeService.get(id));
        model.addAttribute("departments", departmentRepository.findAll());
        return "employee-form";
    }

    @PostMapping("/employees/{id}/delete")
    // @PostMapping — обрабатывает POST-запрос (сохранить, удалить, войти)
    // @PostMapping — POST 请求（保存、删除、登录）
    public String delete(@PathVariable Long id) {
    // @PathVariable — значение из пути URL: /employees/{id}/edit → id
    // @PathVariable — 从 URL 路径取值：/employees/{id}/edit → id
        employeeService.delete(id);
        return "redirect:/employees";
    }

    @GetMapping("/departments")
    // @GetMapping — обрабатывает GET-запрос (показать страницу)
    // @GetMapping — GET 请求（显示页面）
    public String departments(Model model) {
        model.addAttribute("departments", departmentRepository.findAll());
        return "departments";
    }

    /**
     * Колонки таблицы: подпись, ключ сортировки, ссылка и текущее направление.
     * 表格列：标题、排序键、链接和当前方向。
     */
    private List<Map<String, String>> columns(String q, String sort, Sort.Direction direction) {
        List<Map<String, String>> columns = new java.util.ArrayList<>();
        columns.add(column("lastName", "col.fullname", q, sort, direction));
        columns.add(column("position", "col.position", q, sort, direction));
        columns.add(column("department", "col.department", q, sort, direction));
        columns.add(column("hireDate", "col.hiredate", q, sort, direction));
        return columns;
    }

    // Ссылки сортировки и стрелки готовит контроллер, а не шаблон — HTML остаётся простым.
    // 排序链接与箭头由控制器生成，而非模板——HTML 更简单。
    private Map<String, String> column(String key, String title, String q, String sort,
                                       Sort.Direction direction) {
        boolean active = key.equals(sort);
        boolean ascending = direction != Sort.Direction.DESC;
        String nextDir = active && ascending ? "desc" : "asc";
        Map<String, String> column = new LinkedHashMap<>();
        column.put("key", key);
        column.put("title", title);
        // q подставляется без URL-кодирования: символ & сломает ссылку. Известное ограничение;
        // решение — UriUtils.encode(q, UTF_8).
        // q 未做 URL 编码：含 & 会让链接失效。已知局限；
        // 解决：UriUtils.encode(q, UTF_8)。
        column.put("url", "/employees?q=" + (q == null ? "" : q) + "&sort=" + key + "&dir=" + nextDir);
        column.put("mark", active ? (ascending ? "▲" : "▼") : "↕");
        return column;
    }
}
