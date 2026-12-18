package com.example.hrmini;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * Сотрудник предприятия — основная сущность предметной области.
 * 企业员工——业务领域的主要实体。
 */
@Entity
// @Entity — класс = таблица базы данных
// @Entity — 类对应数据库表
@Table(name = "employees")
// @Table — имя таблицы в БД
// @Table — 数据库表名
public class Employee {

    @Id
    // @Id — первичный ключ
    // @Id — 主键
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // @GeneratedValue — id генерирует БД (IDENTITY, автоинкремент)
    // @GeneratedValue — id 由数据库自增生成（IDENTITY）
    private Long id;

    @NotBlank(message = "{employee.lastName.required}")
    // @NotBlank — строка не пустая и не из пробелов
    // @NotBlank — 字符串不能为空/不能全是空格
    @Size(max = 50, message = "{employee.lastName.size}")
    // @Size — ограничение длины строки
    // @Size — 字符串长度限制
    @Column(name = "last_name", nullable = false, length = 50)
    // @Column — колонка БД: имя, nullable, length
    // @Column — 数据库列：列名、可空、长度
    private String lastName;

    @NotBlank(message = "{employee.firstName.required}")
    // @NotBlank — строка не пустая и не из пробелов
    // @NotBlank — 字符串不能为空/不能全是空格
    @Size(max = 50, message = "{employee.firstName.size}")
    // @Size — ограничение длины строки
    // @Size — 字符串长度限制
    @Column(name = "first_name", nullable = false, length = 50)
    // @Column — колонка БД: имя, nullable, length
    // @Column — 数据库列：列名、可空、长度
    private String firstName;

    @Size(max = 50, message = "{employee.middleName.size}")
    // @Size — ограничение длины строки
    // @Size — 字符串长度限制
    @Column(name = "middle_name", length = 50)
    // @Column — колонка БД: имя, nullable, length
    // @Column — 数据库列：列名、可空、长度
    private String middleName;

    @NotBlank(message = "{employee.position.required}")
    // @NotBlank — строка не пустая и не из пробелов
    // @NotBlank — 字符串不能为空/不能全是空格
    @Size(max = 100, message = "{employee.position.size}")
    // @Size — ограничение длины строки
    // @Size — 字符串长度限制
    @Column(nullable = false, length = 100)
    // @Column — колонка БД: имя, nullable, length
    // @Column — 数据库列：列名、可空、长度
    private String position;

    @Email(message = "{employee.email.invalid}")
    // @Email — проверка формата e-mail
    // @Email — 邮箱格式校验
    @Size(max = 100, message = "{employee.email.size}")
    // @Size — ограничение длины строки
    // @Size — 字符串长度限制
    @Column(length = 100)
    // @Column — колонка БД: имя, nullable, length
    // @Column — 数据库列：列名、可空、长度
    private String email;

    @Pattern(regexp = "^$|^\\+?[0-9\\-() ]{6,20}$", message = "{employee.phone.invalid}")
    // @Pattern — телефон: пусто или 6–20 символов (regexp)
    // @Pattern — 电话格式：空或 6–20 位（正则）
    @Column(length = 20)
    // @Column — колонка БД: имя, nullable, length
    // @Column — 数据库列：列名、可空、长度
    private String phone;

    // @PastOrPresent допускает null: правило работает, только если дата заполнена.
    // @PastOrPresent 允许 null：只有填了日期才校验。
    @PastOrPresent(message = "{employee.hireDate.future}")
    // @PastOrPresent — дата не в будущем (null допускается)
    // @PastOrPresent — 日期不能是未来（可为空）
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    // @DateTimeFormat — как разобрать дату из формы (ISO: 2024-09-01)
    // @DateTimeFormat — 表单日期解析格式（ISO：2024-09-01）
    @Column(name = "hire_date")
    // @Column — колонка БД: имя, nullable, length
    // @Column — 数据库列：列名、可空、长度
    private LocalDate hireDate;

    // Почему EAGER: подразделение нужно в таблице и шаблоне; при LAZY на каждую строку
    // шёл бы отдельный запрос (N+1). Для больших списков лучше LAZY + join fetch.
    // 为什么用 EAGER：部门和列表一起显示；改 LAZY 会每行多一次查询（N+1）。
    // 数据量大时应改为 LAZY + join fetch。
    @ManyToOne(fetch = FetchType.EAGER)
    // @ManyToOne — многие сотрудники → одно подразделение (FK department_id)
    // @ManyToOne — 多对一：多员工对一个部门
    @JoinColumn(name = "department_id")
    // @JoinColumn — имя внешнего ключа (department_id)
    // @JoinColumn — 外键列名（department_id）
    private Department department;

    public Employee() {
    }

    /**
     * ФИО одной строкой — используется в таблице и при поиске.
     * 一行显示的全名——用于表格和搜索。
     */
    @Transient
    // @Transient — не колонка БД — вычисляется в Java
    // @Transient — 不是数据库列，Java 里计算
    public String getFullName() {
        StringBuilder sb = new StringBuilder(lastName == null ? "" : lastName);
        if (firstName != null && !firstName.isBlank()) {
            sb.append(' ').append(firstName);
        }
        if (middleName != null && !middleName.isBlank()) {
            sb.append(' ').append(middleName);
        }
        return sb.toString().trim();
    }

    /**
     * Стаж в годах на текущую дату (для статистики).
     * 截至当天的工龄（年），用于统计。
     */
    @Transient
    // @Transient — не колонка БД — вычисляется в Java
    // @Transient — 不是数据库列，Java 里计算
    public Integer getYearsOfService() {
        if (hireDate == null) {
            return null;
        }
        return (int) java.time.temporal.ChronoUnit.YEARS.between(hireDate, LocalDate.now());
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getMiddleName() {
        return middleName;
    }

    public void setMiddleName(String middleName) {
        this.middleName = middleName;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public LocalDate getHireDate() {
        return hireDate;
    }

    public void setHireDate(LocalDate hireDate) {
        this.hireDate = hireDate;
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }
}
