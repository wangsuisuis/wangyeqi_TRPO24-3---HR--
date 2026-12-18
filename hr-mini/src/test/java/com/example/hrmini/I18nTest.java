package com.example.hrmini;

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Проверки двуязычного интерфейса: русский по умолчанию, китайский по ?lang=zh
 * или по заголовку Accept-Language; выбор запоминается в cookie lang.
 * 双语界面测试：默认俄语，?lang=zh 或
 * Accept-Language 切换为中文；选择记入 cookie lang。
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:hrmini-i18n-test;DB_CLOSE_DELAY=-1",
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
class I18nTest {

    @Autowired
    // @Autowired — попросить Spring передать зависимость
    // @Autowired — 让 Spring 注入依赖
    private MockMvc mockMvc;

    @Test
    // @Test — один тестовый метод JUnit
    // @Test — 一个 JUnit 测试方法
    void russianIsDefault() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Вход в систему")));
    }

    @Test
    // @Test — один тестовый метод JUnit
    // @Test — 一个 JUnit 测试方法
    void chineseByLangParameterSetsCookieAndRedirects() throws Exception {
        mockMvc.perform(get("/login").param("lang", "zh"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"))
                .andExpect(cookie().value("lang", "zh"));
    }

    @Test
    // @Test — один тестовый метод JUnit
    // @Test — 一个 JUnit 测试方法
    void cookieKeepsChosenLanguage() throws Exception {
        mockMvc.perform(get("/login").cookie(new Cookie("lang", "zh")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("登录系统")));
    }

    @Test
    // @Test — один тестовый метод JUnit
    // @Test — 一个 JUnit 测试方法
    void acceptLanguageIsRespectedWithoutCookie() throws Exception {
        mockMvc.perform(get("/login").header("Accept-Language", "zh-CN,zh;q=0.9"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("登录系统")));
    }

    @Test
    // @Test — один тестовый метод JUnit
    // @Test — 一个 JUnit 测试方法
    void switchBackToRussian() throws Exception {
        mockMvc.perform(get("/login").cookie(new Cookie("lang", "zh")).param("lang", "ru"))
                .andExpect(status().is3xxRedirection())
                .andExpect(cookie().value("lang", "ru"));
    }

    @Test
    // @Test — один тестовый метод JUnit
    // @Test — 一个 JUnit 测试方法
    @WithMockUser(username = "hr", roles = "HR")
    // @WithMockUser — «вход» без формы: пользователь в SecurityContext
    // @WithMockUser — 免表单「登录」：设置 SecurityContext
    void employeesPageIsTranslated() throws Exception {
        mockMvc.perform(get("/employees").cookie(new Cookie("lang", "zh")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("员工目录")))
                .andExpect(content().string(containsString("搜索")));
    }

    @Test
    // @Test — один тестовый метод JUnit
    // @Test — 一个 JUnit 测试方法
    @WithMockUser(username = "hr", roles = "HR")
    // @WithMockUser — «вход» без формы: пользователь в SecurityContext
    // @WithMockUser — 免表单「登录」：设置 SecurityContext
    void validationMessagesAreTranslated() throws Exception {
        mockMvc.perform(post("/employees").with(csrf()).cookie(new Cookie("lang", "zh"))
                        .param("lastName", "").param("firstName", "").param("position", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("请填写姓")));
    }

    @Test
    // @Test — один тестовый метод JUnit
    // @Test — 一个 JUnit 测试方法
    @WithMockUser(username = "hr", roles = "HR")
    // @WithMockUser — «вход» без формы: пользователь в SecurityContext
    // @WithMockUser — 免表单「登录」：设置 SecurityContext
    void validationMessagesStayRussianByDefault() throws Exception {
        mockMvc.perform(post("/employees").with(csrf())
                        .param("lastName", "").param("firstName", "").param("position", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Укажите фамилию")));
    }
}
