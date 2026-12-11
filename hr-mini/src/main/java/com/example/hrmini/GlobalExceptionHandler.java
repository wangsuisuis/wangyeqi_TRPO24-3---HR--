package com.example.hrmini;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

import jakarta.servlet.http.HttpServletRequest;
import java.util.NoSuchElementException;

/**
 * Глобальная обработка исключений: приложение не завершается аварийно,
 * а показывает пользователю понятную страницу с кодом ошибки.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** Запрошенная сущность или адрес отсутствуют — 404. */
    @ExceptionHandler({NoSuchElementException.class,
            org.springframework.web.servlet.resource.NoResourceFoundException.class})
    public ModelAndView notFound(Exception ex, HttpServletRequest request) {
        log.warn("Запрошенный объект не найден: {} ({})", ex.getMessage(), request.getRequestURI());
        return page(HttpStatus.NOT_FOUND, "Страница или запись не найдена",
                "Запрошенная запись не найдена. Возможно, она была удалена.");
    }

    /** Недостаточно прав — 403. */
    @ExceptionHandler(AccessDeniedException.class)
    public ModelAndView accessDenied(AccessDeniedException ex, HttpServletRequest request) {
        log.warn("Отказано в доступе: {}", request.getRequestURI());
        return page(HttpStatus.FORBIDDEN, "Доступ запрещён",
                "У вашей роли нет прав на выполнение этой операции. Обратитесь к администратору.");
    }

    /** Любая непредвиденная ошибка — 500 без стека в браузере. */
    @ExceptionHandler(Exception.class)
    public ModelAndView serverError(Exception ex, HttpServletRequest request) {
        log.error("Необработанная ошибка при обработке {}", request.getRequestURI(), ex);
        return page(HttpStatus.INTERNAL_SERVER_ERROR, "Внутренняя ошибка сервера",
                "При обработке запроса произошла ошибка. Попробуйте повторить действие "
                        + "или обратитесь к администратору.");
    }

    /** Единый шаблон страницы ошибки. */
    private ModelAndView page(HttpStatus status, String title, String message) {
        ModelAndView mav = new ModelAndView("error/status");
        mav.setStatus(status);
        mav.addObject("code", status.value());
        mav.addObject("title", title);
        mav.addObject("message", message);
        return mav;
    }
}
