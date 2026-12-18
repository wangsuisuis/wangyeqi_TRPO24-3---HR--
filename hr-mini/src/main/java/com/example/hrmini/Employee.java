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
@Table(name = "employees")
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "{employee.lastName.required}")
    @Size(max = 50, message = "{employee.lastName.size}")
    @Column(name = "last_name", nullable = false, length = 50)
    private String lastName;

    @NotBlank(message = "{employee.firstName.required}")
    @Size(max = 50, message = "{employee.firstName.size}")
    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName;

    @Size(max = 50, message = "{employee.middleName.size}")
    @Column(name = "middle_name", length = 50)
    private String middleName;

    @NotBlank(message = "{employee.position.required}")
    @Size(max = 100, message = "{employee.position.size}")
    @Column(nullable = false, length = 100)
    private String position;

    @Email(message = "{employee.email.invalid}")
    @Size(max = 100, message = "{employee.email.size}")
    @Column(length = 100)
    private String email;

    @Pattern(regexp = "^$|^\\+?[0-9\\-() ]{6,20}$", message = "{employee.phone.invalid}")
    @Column(length = 20)
    private String phone;

    // @PastOrPresent допускает null: правило работает, только если дата заполнена.
    // @PastOrPresent 允许 null：只有填了日期才校验。
    @PastOrPresent(message = "{employee.hireDate.future}")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(name = "hire_date")
    private LocalDate hireDate;

    // Почему EAGER: подразделение нужно в таблице и шаблоне; при LAZY на каждую строку
    // шёл бы отдельный запрос (N+1). Для больших списков лучше LAZY + join fetch.
    // 为什么用 EAGER：部门和列表一起显示；改 LAZY 会每行多一次查询（N+1）。
    // 数据量大时应改为 LAZY + join fetch。
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "department_id")
    private Department department;

    public Employee() {
    }

    /**
     * ФИО одной строкой — используется в таблице и при поиске.
     * 一行显示的全名——用于表格和搜索。
     */
    @Transient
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
