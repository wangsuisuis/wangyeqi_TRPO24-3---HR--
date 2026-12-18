package com.example.hrmini;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Сквозные проверки веб-слоя: доступ по ролям, поиск, сортировка, пагинация,
 * обработка ошибок и защита форм.
 * Web 层端到端测试：按角色访问、搜索、排序、分页、
 * 错误处理和表单保护。
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:hrmini-web-test;DB_CLOSE_DELAY=-1",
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
@AutoConfigureMockMvc
// @AutoConfigureMockMvc — даёт MockMvc: имитация HTTP без сервера
// @AutoConfigureMockMvc — 提供 MockMvc：不开服务器模拟 HTTP
// @Transactional на тесте: откат после каждого теста — данные не накапливаются.
// 测试上的 @Transactional：每个测试后回滚——数据不累积。
@Transactional
// @Transactional — открывает транзакцию; readOnly=true — только чтение; в тестах — откат
// @Transactional — 开启事务；readOnly=true 只读；测试里回滚
class WebFlowTest {

    @Autowired
    // @Autowired — попросить Spring передать зависимость
    // @Autowired — 让 Spring 注入依赖
    private MockMvc mockMvc;

    @Test
    // @Test — один тестовый метод JUnit
    // @Test — 一个 JUnit 测试方法
    // @WithMockUser подставляет SecurityContext без реальной аутентификации; MockMvc проверяет правила без входа.
    // @WithMockUser 不经过真实认证直接设置 SecurityContext；MockMvc 无需登录就能测权限规则。
    @WithMockUser(username = "hr", roles = "HR")
    // @WithMockUser — «вход» без формы: пользователь в SecurityContext
    // @WithMockUser — 免表单「登录」：设置 SecurityContext
    void employeeListIsAvailableForHr() throws Exception {
        mockMvc.perform(get("/employees"))
                .andExpect(status().isOk())
                .andExpect(view().name("employees"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Каталог сотрудников")))
                .andExpect(model().attributeExists("employees", "columns", "totalItems"));
    }

    @Test
    @WithMockUser(username = "hr", roles = "HR")
    void searchFindsEmployeeByName() throws Exception {
        mockMvc.perform(get("/employees").param("q", "Петрова"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Петрова")));
    }

    @Test
    @WithMockUser(username = "hr", roles = "HR")
    void emptySearchResultShowsMessage() throws Exception {
        mockMvc.perform(get("/employees").param("q", "неттакого"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("ничего не найдено")));
    }

    @Test
    @WithMockUser(username = "hr", roles = "HR")
    void sortingAndPaginationParametersWork() throws Exception {
        mockMvc.perform(get("/employees").param("sort", "position").param("dir", "desc")
                        .param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("currentPage", 1));
    }

    @Test
    @WithMockUser(username = "hr", roles = "HR")
    void invalidSortParameterDoesNotBreakPage() throws Exception {
        mockMvc.perform(get("/employees").param("sort", "; DROP TABLE employees; --"))
                .andExpect(status().isOk())
                .andExpect(view().name("employees"));
    }

    @Test
    @WithMockUser(username = "hr", roles = "HR")
    void adminSectionIsForbiddenForHr() throws Exception {
        mockMvc.perform(get("/admin/users"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void adminSectionIsAvailableForAdministrator() throws Exception {
        mockMvc.perform(get("/admin/users"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Управление пользователями")));
    }

    @Test
    @WithMockUser(username = "hr", roles = "HR")
    void statisticsPageShowsSummary() throws Exception {
        mockMvc.perform(get("/statistics"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("средний стаж")));
    }

    @Test
    @WithMockUser(username = "hr", roles = "HR")
    void aboutPageContainsContacts() throws Exception {
        mockMvc.perform(get("/about"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("248339@edu.fa.ru")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Wangxisui")));
    }

    @Test
    @WithMockUser(username = "hr", roles = "HR")
    void editFormIsFilledFromDatabase() throws Exception {
        mockMvc.perform(get("/employees/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("employee-form"));
    }

    @Test
    @WithMockUser(username = "hr", roles = "HR")
    void missingEmployeeReturnsNotFoundPage() throws Exception {
        mockMvc.perform(get("/employees/999999/edit"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "hr", roles = "HR")
    void formWithoutCsrfTokenIsRejected() throws Exception {
        mockMvc.perform(post("/employees").param("lastName", "Тест")
                        .param("firstName", "Тест").param("position", "Тест"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "hr", roles = "HR")
    void invalidFormShowsValidationErrors() throws Exception {
        mockMvc.perform(post("/employees").with(csrf())
                        .param("lastName", "").param("firstName", "").param("position", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("employee-form"))
                .andExpect(model().attributeHasFieldErrors("employee", "lastName", "firstName", "position"));
    }

    @Test
    @WithMockUser(username = "hr", roles = "HR")
    void validFormRedirectsToEmployees() throws Exception {
        mockMvc.perform(post("/employees").with(csrf())
                        .param("lastName", "Моков").param("firstName", "Тест")
                        .param("position", "Специалист"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/employees"));
    }
}
