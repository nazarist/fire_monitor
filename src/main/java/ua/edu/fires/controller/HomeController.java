package ua.edu.fires.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import ua.edu.fires.service.FireDataService;
import ua.edu.fires.service.NewsService;
import ua.edu.fires.service.VideoService;

import java.time.LocalDate;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final FireDataService fireDataService;
    private final VideoService videoService;
    private final NewsService newsService;

    @GetMapping({"/", "/home"})
    public String home(Model model) {
        model.addAttribute("todayFires", fireDataService.getTodayFiresCount());
        model.addAttribute("totalFires", fireDataService.getTotalFiresCount());

        LocalDate today = LocalDate.now();
        model.addAttribute("weekStats", fireDataService.getStatistics(today.minusDays(7), today));
        model.addAttribute("latestNews", newsService.getFireNews(4));

        return "public/home";
    }

    @GetMapping("/about")
    public String about() {
        return "public/about";
    }

    @GetMapping("/videos")
    public String videos(Model model) {
        model.addAttribute("videos", videoService.getPublicVideos());
        return "public/videos";
    }

    @GetMapping("/statistics")
    public String publicStatistics(Model model) {
        LocalDate today = LocalDate.now();
        LocalDate startDate = today.minusDays(30);
        model.addAttribute("statistics", fireDataService.getStatistics(startDate, today));
        model.addAttribute("monthlyTrend", fireDataService.getMonthlyTrend(today.minusMonths(12), today));
        model.addAttribute("confidenceStats", fireDataService.getFiresByConfidence(startDate, today));
        return "public/statistics";
    }

    @GetMapping("/news")
    public String news(Model model) {
        model.addAttribute("news", newsService.getFireNews(30));
        return "public/news";
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "error/access-denied";
    }
}
