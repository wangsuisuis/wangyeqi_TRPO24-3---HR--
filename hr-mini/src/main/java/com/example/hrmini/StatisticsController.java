package com.example.hrmini;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Страница статистики: показатели считает {@link StatisticsService},
 * контроллер только передаёт их шаблону.
 * 统计页：指标由 {@link StatisticsService} 计算，
 * 控制器只把它们交给模板。
 */
@Controller
// @Controller — принимает HTTP-запросы и возвращает имя шаблона
// @Controller — 控制器：接收 HTTP 请求并返回模板名
public class StatisticsController {

    private final StatisticsService statisticsService;

    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    @GetMapping("/statistics")
    // @GetMapping — обрабатывает GET-запрос (показать страницу)
    // @GetMapping — GET 请求（显示页面）
    public String statistics(Model model) {
        StatisticsService.Summary summary = statisticsService.collect();
        model.addAttribute("summary", summary);
        return "statistics";
    }
}
