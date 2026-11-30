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
 * а показывает пользователю понятное сообщение и страницу с кодом ошибки.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** Запрошенная сущность отсутствует — 404 со страницей «не найдено». */
    @ExceptionHandler({NoSuchElementException.class,
            org.springframework.web.servlet.resource.NoResourceFoundException.class})
    public ModelAndView notFound(Exception ex, HttpServletRequest request) {
        log.warn("Запрошенный объект не найден: {} ({})", ex.getMessage(), request.getRequestURI());
        ModelAndView mav = new ModelAndView("error/404");
        mav.setStatus(HttpStatus.NOT_FOUND);
        mav.addObject("message", "Запрошенная запись не найдена. Возможно, она была удалена.");
        return mav;
    }

    /** Недостаточно прав — 403. */
    @ExceptionHandler(AccessDeniedException.class)
    public ModelAndView accessDenied(AccessDeniedException ex, HttpServletRequest request) {
        log.warn("Отказано в доступе: {}", request.getRequestURI());
        ModelAndView mav = new ModelAndView("error/403");
        mav.setStatus(HttpStatus.FORBIDDEN);
        mav.addObject("message", "У вашей роли нет прав на выполнение этой операции.");
        return mav;
    }

    /** Любая непредвиденная ошибка — 500 с общим сообщением, без стека в браузере. */
    @ExceptionHandler(Exception.class)
    public ModelAndView serverError(Exception ex, HttpServletRequest request) {
        log.error("Необработанная ошибка при обработке {}", request.getRequestURI(), ex);
        ModelAndView mav = new ModelAndView("error/500");
        mav.setStatus(HttpStatus.INTERNAL_SERVER_ERROR);
        mav.addObject("message", "При обработке запроса произошла внутренняя ошибка. "
                + "Попробуйте повторить действие или обратитесь к администратору.");
        return mav;
    }
}
