package com.example.hrmini;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Дымовые тесты приложения: контекст поднимается, страница входа отдаётся,
 * закрытые разделы перенаправляют неавторизованного пользователя на вход.
 * Запускаются на встроенной H2 с теми же миграциями Flyway.
 * 应用冒烟测试：上下文启动、登录页可访问、
 * 未登录用户访问受保护区被重定向到登录页。
 * 在内嵌 H2 上用同样的 Flyway 迁移运行。
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:hrmini-test;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=validate",
        "spring.flyway.enabled=true",
        "spring.flyway.locations=classpath:db/migration"
})
// @SpringBootTest — поднимает весь контекст приложения
// @SpringBootTest — 启动完整应用上下文
@ActiveProfiles("test")
// @ActiveProfiles — включает профиль test
// @ActiveProfiles — 启用 test profile
@AutoConfigureMockMvc
// @AutoConfigureMockMvc — даёт MockMvc: имитация HTTP без сервера
// @AutoConfigureMockMvc — 提供 MockMvc：不开服务器模拟 HTTP
class HrMiniApplicationTests {

    @Autowired
    // @Autowired — попросить Spring передать зависимость
    // @Autowired — 让 Spring 注入依赖
    private MockMvc mockMvc;

    @Test
    // @Test — один тестовый метод JUnit
    // @Test — 一个 JUnit 测试方法
    void contextLoads() {
        // контекст поднимается, миграции применяются
        // 上下文启动，迁移已应用
    }

    @Test
    void loginPageIsAvailable() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Вход в систему")));
    }

    @Test
    void employeesRedirectsAnonymousUserToLogin() throws Exception {
        mockMvc.perform(get("/employees"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("http://localhost/login"));
    }

    @Test
    void adminSectionIsClosedForAnonymousUser() throws Exception {
        mockMvc.perform(get("/admin/users"))
                .andExpect(status().is3xxRedirection());
    }
}
