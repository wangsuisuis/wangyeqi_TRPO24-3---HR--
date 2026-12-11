package com.example.hrmini;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Страница статистики: показатели считает {@link StatisticsService},
 * контроллер только передаёт их шаблону.
 */
@Controller
public class StatisticsController {

    private final StatisticsService statisticsService;

    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    @GetMapping("/statistics")
    public String statistics(Model model) {
        StatisticsService.Summary summary = statisticsService.collect();
        model.addAttribute("summary", summary);
        return "statistics";
    }
}
