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
public class AppLocaleResolver implements LocaleResolver {

    public static final String COOKIE_NAME = "lang";
    private static final Locale DEFAULT_LOCALE = Locale.forLanguageTag("ru");

    @Override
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
    public void setLocale(HttpServletRequest request, HttpServletResponse response, Locale locale) {
        if (locale == null || !supported(locale.getLanguage())) {
            return;
        }
        Cookie cookie = new Cookie(COOKIE_NAME, locale.getLanguage());
        cookie.setPath("/");
        cookie.setMaxAge(60 * 60 * 24 * 365);
        cookie.setHttpOnly(true);
        response.addCookie(cookie);
    }

    private boolean supported(String language) {
        return "ru".equals(language) || "zh".equals(language);
    }
}
