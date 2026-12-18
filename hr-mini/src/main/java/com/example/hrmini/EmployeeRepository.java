package com.example.hrmini;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    /**
     * Поиск по отображаемым атрибутам сотрудника: ФИО (в том числе целиком),
     * должность, подразделение. Параметры передаются через :q (именованные),
     * поэтому SQL-инъекция невозможна.
     * 按员工显示属性搜索：姓名（含完整全名）、
     * 职位、部门。参数通过 :q（命名参数）传入，
     * 因此不可能发生 SQL 注入。
     */
    // LIKE-шаблоны % и _ в :q не экранируются — осознанное упрощение (это не инъекция).
    // :q 里的 LIKE 通配符 % 和 _ 未转义——有意的简化（不是注入）。
    @Query(value = """
            select e from Employee e left join e.department d
            where lower(e.lastName)  like lower(concat('%', :q, '%'))
               or lower(e.firstName) like lower(concat('%', :q, '%'))
               or lower(coalesce(e.middleName, '')) like lower(concat('%', :q, '%'))
               or lower(concat(concat(e.lastName, ' '), concat(e.firstName, concat(' ', coalesce(e.middleName, '')))))
                    like lower(concat('%', :q, '%'))
               or lower(e.position)  like lower(concat('%', :q, '%'))
               or lower(coalesce(d.name, '')) like lower(concat('%', :q, '%'))
            """,
            countQuery = """
            select count(e) from Employee e left join e.department d
            where lower(e.lastName)  like lower(concat('%', :q, '%'))
               or lower(e.firstName) like lower(concat('%', :q, '%'))
               or lower(coalesce(e.middleName, '')) like lower(concat('%', :q, '%'))
               or lower(concat(concat(e.lastName, ' '), concat(e.firstName, concat(' ', coalesce(e.middleName, '')))))
                    like lower(concat('%', :q, '%'))
               or lower(e.position)  like lower(concat('%', :q, '%'))
               or lower(coalesce(d.name, '')) like lower(concat('%', :q, '%'))
            """)
    // @Query — HQL-запрос; Hibernate переведёт его в SQL; :q — именованный параметр
    // @Query — HQL 查询，Hibernate 翻译成 SQL；:q 是命名参数
    Page<Employee> search(@Param("q") String q, Pageable pageable);
    // @Param — связывает параметр метода с именем :q в @Query
    // @Param — 把方法参数绑定到 @Query 里的 :q

    /**
     * Количество сотрудников по подразделениям — для страницы статистики.
     * 按部门统计员工数量——用于统计页。
     */
    @Query("""
            select d.name, count(e)
            from Department d left join Employee e on e.department = d
            group by d.name
            order by count(e) desc, d.name asc
            """)
    // @Query — HQL-запрос; Hibernate переведёт его в SQL; :q — именованный параметр
    // @Query — HQL 查询，Hibernate 翻译成 SQL；:q 是命名参数
    List<Object[]> countGroupedByDepartment();

    // Не используется — остаток ранней версии, можно удалить.
    // 未被使用——早期版本遗留，可以删除。
    long countByDepartmentId(Long departmentId);
}
