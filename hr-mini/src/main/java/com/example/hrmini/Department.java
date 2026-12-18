package com.example.hrmini;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Подразделение (справочник отделов предприятия).
 * 部门（企业部门目录）。
 */
@Entity
// @Entity — класс = таблица базы данных
// @Entity — 类对应数据库表
@Table(name = "departments")
// @Table — имя таблицы в БД
// @Table — 数据库表名
public class Department {

    @Id
    // @Id — первичный ключ
    // @Id — 主键
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // @GeneratedValue — id генерирует БД (IDENTITY, автоинкремент)
    // @GeneratedValue — id 由数据库自增生成（IDENTITY）
    private Long id;

    @NotBlank(message = "{department.name.required}")
    // @NotBlank — строка не пустая и не из пробелов
    // @NotBlank — 字符串不能为空/不能全是空格
    @Size(max = 100, message = "{department.name.size}")
    // @Size — ограничение длины строки
    // @Size — 字符串长度限制
    @Column(nullable = false, unique = true, length = 100)
    // @Column — колонка БД: имя, nullable, length
    // @Column — 数据库列：列名、可空、长度
    private String name;

    public Department() {
    }

    public Department(String name) {
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    // @Override — проверка компилятором: переопределение метода интерфейса/родителя
    // @Override — 编译器检查：重写父类/接口方法
    public String toString() {
        return name;
    }
}
