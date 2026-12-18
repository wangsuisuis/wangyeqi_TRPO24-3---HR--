package com.example.hrmini;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Настройка переключения языка интерфейса (русский / китайский).
 * Выбранный язык хранится в cookie lang; переключатель — ссылки ?lang=ru и ?lang=zh.
 * По умолчанию — русский.
 * 界面语言切换配置（俄语 / 中文）。
 * 所选语言存在 cookie lang；切换器是 ?lang=ru 和 ?lang=zh 链接。
 * 默认俄语。
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Bean
    public LocaleResolver localeResolver() {
        return new AppLocaleResolver();
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new LanguageSwitchInterceptor(localeResolver()));
    }
}
