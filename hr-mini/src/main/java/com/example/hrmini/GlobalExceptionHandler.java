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
 * 全局异常处理：应用不会异常终止，
 * 而是向用户显示带错误码的友好页面。
 */
@ControllerAdvice
// @ControllerAdvice — обработчик исключений для всех контроллеров
// @ControllerAdvice — 所有控制器共用的异常处理
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Запрошенная сущность или адрес отсутствуют — 404.
     * 请求的实体或地址不存在——404。
     */
    @ExceptionHandler({NoSuchElementException.class,
            org.springframework.web.servlet.resource.NoResourceFoundException.class})
    // @ExceptionHandler — какой метод ловит какое исключение (404 / 403 / 500)
    // @ExceptionHandler — 指定方法捕获哪种异常
    public ModelAndView notFound(Exception ex, HttpServletRequest request) {
        log.warn("Запрошенный объект не найден: {} ({})", ex.getMessage(), request.getRequestURI());
        return page(HttpStatus.NOT_FOUND, "error.404.title", "error.404.message");
    }

    /**
     * Недостаточно прав — 403.
     * 权限不足——403。
     */
    @ExceptionHandler(AccessDeniedException.class)
    // @ExceptionHandler — какой метод ловит какое исключение (404 / 403 / 500)
    // @ExceptionHandler — 指定方法捕获哪种异常
    public ModelAndView accessDenied(AccessDeniedException ex, HttpServletRequest request) {
        log.warn("Отказано в доступе: {}", request.getRequestURI());
        return page(HttpStatus.FORBIDDEN, "error.403.title", "error.403.message");
    }

    /**
     * Любая непредвиденная ошибка — 500 без стека в браузере.
     * 任何未预料的错误——500，浏览器中不显示堆栈。
     */
    @ExceptionHandler(Exception.class)
    // @ExceptionHandler — какой метод ловит какое исключение (404 / 403 / 500)
    // @ExceptionHandler — 指定方法捕获哪种异常
    public ModelAndView serverError(Exception ex, HttpServletRequest request) {
        log.error("Необработанная ошибка при обработке {}", request.getRequestURI(), ex);
        return page(HttpStatus.INTERNAL_SERVER_ERROR, "error.500.title", "error.500.message");
    }

    /**
     * Единый шаблон страницы ошибки.
     * 统一的错误页面模板。
     */
    private ModelAndView page(HttpStatus status, String titleKey, String messageKey) {
        ModelAndView mav = new ModelAndView("error/status");
        mav.setStatus(status);
        mav.addObject("code", status.value());
        mav.addObject("titleKey", titleKey);
        mav.addObject("messageKey", messageKey);
        return mav;
    }
}
