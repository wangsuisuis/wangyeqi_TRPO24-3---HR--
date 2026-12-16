package com.example.hrmini;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.LocaleResolver;

import java.util.Locale;

/**
 * Переключатель языка: ссылки ?lang=ru и ?lang=zh (в меню и на странице входа).
 * Язык сохраняется в cookie lang, после чего GET-запрос перенаправляется на тот же
 * адрес без параметра, чтобы страница сразу отрисовалась на выбранном языке.
 */
public class LanguageSwitchInterceptor implements HandlerInterceptor {

    private final LocaleResolver localeResolver;

    public LanguageSwitchInterceptor(LocaleResolver localeResolver) {
        this.localeResolver = localeResolver;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        String lang = request.getParameter("lang");
        if (lang == null || !("ru".equals(lang) || "zh".equals(lang))) {
            return true;
        }
        Locale locale = Locale.forLanguageTag(lang);
        localeResolver.setLocale(request, response, locale);
        LocaleContextHolder.setLocale(locale);

        if (!"GET".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String target = request.getRequestURI();
        String query = request.getQueryString();
        if (query != null) {
            StringBuilder rest = new StringBuilder();
            for (String pair : query.split("&")) {
                if (!pair.startsWith("lang=") && !pair.isEmpty()) {
                    rest.append(rest.length() == 0 ? "?" : "&").append(pair);
                }
            }
            target += rest;
        }
        response.sendRedirect(target);
        return false;
    }
}
