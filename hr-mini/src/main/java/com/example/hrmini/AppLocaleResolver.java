package com.example.hrmini;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.LocaleResolver;

import java.util.Locale;

/**
 * Выбор языка интерфейса: сначала cookie lang (её ставит переключатель ?lang=),
 * затем заголовок Accept-Language браузера, иначе русский по умолчанию.
 * 界面语言选择：先看 cookie lang（由 ?lang= 切换器写入），
 * 再看浏览器的 Accept-Language 请求头，否则默认俄语。
 */
// Свой резолвер (а не CookieLocaleResolver): нужен порядок cookie → Accept-Language → ru;
// стандартный CookieLocaleResolver с defaultLocale игнорирует заголовок браузера.
// 自写 resolver（不用 CookieLocaleResolver）：需要 cookie → Accept-Language → ru 的顺序；
// 标准实现设了 defaultLocale 就不看浏览器请求头。
public class AppLocaleResolver implements LocaleResolver {

    public static final String COOKIE_NAME = "lang";
    private static final Locale DEFAULT_LOCALE = Locale.forLanguageTag("ru");

    @Override
    // @Override — проверка компилятором: переопределение метода интерфейса/родителя
    // @Override — 编译器检查：重写父类/接口方法
    public Locale resolveLocale(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (COOKIE_NAME.equals(cookie.getName()) && supported(cookie.getValue())) {
                    return Locale.forLanguageTag(cookie.getValue());
                }
            }
        }
        String header = request.getHeader("Accept-Language");
        if (header != null) {
            for (String part : header.split(",")) {
                String tag = part.split(";")[0].trim().toLowerCase();
                if (tag.startsWith("zh")) {
                    return Locale.forLanguageTag("zh");
                }
                if (tag.startsWith("ru")) {
                    return Locale.forLanguageTag("ru");
                }
            }
        }
        return DEFAULT_LOCALE;
    }

    @Override
    // @Override — проверка компилятором: переопределение метода интерфейса/родителя
    // @Override — 编译器检查：重写父类/接口方法
    public void setLocale(HttpServletRequest request, HttpServletResponse response, Locale locale) {
        if (locale == null || !supported(locale.getLanguage())) {
            return;
        }
        Cookie cookie = new Cookie(COOKIE_NAME, locale.getLanguage());
        cookie.setPath("/");
        cookie.setMaxAge(60 * 60 * 24 * 365);
        // HttpOnly есть; Secure/SameSite не ставим: локальная демонстрация идёт по HTTP.
        // 设置了 HttpOnly；未设 Secure/SameSite：本地演示走 HTTP。
        cookie.setHttpOnly(true);
        response.addCookie(cookie);
    }

    private boolean supported(String language) {
        return "ru".equals(language) || "zh".equals(language);
    }
}
