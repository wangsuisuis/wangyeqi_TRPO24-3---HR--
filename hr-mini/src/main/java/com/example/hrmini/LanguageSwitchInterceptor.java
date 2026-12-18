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
 * 语言切换器：链接 ?lang=ru 和 ?lang=zh（菜单和登录页）。
 * 语言存入 cookie lang，然后 GET 请求重定向到同一
 * 地址（去掉参数），使页面立即按所选语言渲染。
 */
public class LanguageSwitchInterceptor implements HandlerInterceptor {

    private final LocaleResolver localeResolver;

    public LanguageSwitchInterceptor(LocaleResolver localeResolver) {
        this.localeResolver = localeResolver;
    }

    @Override
    // @Override — проверка компилятором: переопределение метода интерфейса/родителя
    // @Override — 编译器检查：重写父类/接口方法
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
        // 302 обязателен: DispatcherServlet определил локаль до перехватчика — без редиректа
        // текущая страница осталась бы на старом языке.
        // 必须 302：DispatcherServlet 在拦截器之前已确定 locale——不重定向的话当前页还是旧语言。
        response.sendRedirect(target);
        return false;
    }
}
