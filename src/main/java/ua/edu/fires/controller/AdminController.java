package ua.edu.fires.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ua.edu.fires.dto.SyncResult;
import ua.edu.fires.entity.User;
import ua.edu.fires.service.*;

import java.time.LocalDate;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;
    private final FireDataService fireDataService;
    private final NasaFirmsService nasaFirmsService;
    private final AuditService auditService;

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User admin = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Користувача не знайдено"));

        model.addAttribute("user", admin);
        model.addAttribute("todayFires", fireDataService.getTodayFiresCount());
        model.addAttribute("totalFires", fireDataService.getTotalFiresCount());
        model.addAttribute("totalUsers", userService.findAllUsers().size());

        LocalDate today = LocalDate.now();
        model.addAttribute("weekStats", fireDataService.getStatistics(today.minusDays(7), today));
        model.addAttribute("monthlyTrend", fireDataService.getMonthlyTrend(today.minusMonths(6), today));

        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String users(Model model) {
        model.addAttribute("users", userService.findAllUsers());
        return "admin/users";
    }

    @PostMapping("/users/{id}/toggle-active")
    public String toggleUserActive(@PathVariable Long id,
                                   @AuthenticationPrincipal UserDetails userDetails,
                                   RedirectAttributes redirectAttributes) {
        User admin = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Користувача не знайдено"));
        try {
            userService.toggleUserActive(id, admin);
            redirectAttributes.addFlashAttribute("success", "Статус користувача змінено");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/add-role")
    public String addRole(@PathVariable Long id,
                          @RequestParam String roleName,
                          @AuthenticationPrincipal UserDetails userDetails,
                          RedirectAttributes redirectAttributes) {
        User admin = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Користувача не знайдeno"));
        try {
            userService.addRoleToUser(id, roleName, admin);
            redirectAttributes.addFlashAttribute("success", "Роль додано");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/remove-role")
    public String removeRole(@PathVariable Long id,
                             @RequestParam String roleName,
                             @AuthenticationPrincipal UserDetails userDetails,
                             RedirectAttributes redirectAttributes) {
        User admin = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Користувача не знайдено"));
        try {
            userService.removeRoleFromUser(id, roleName, admin);
            redirectAttributes.addFlashAttribute("success", "Роль видалено");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @GetMapping("/analytics")
    public String analytics(Model model) {
        LocalDate today = LocalDate.now();
        model.addAttribute("monthStats", fireDataService.getStatistics(today.minusDays(30), today));
        model.addAttribute("monthlyTrend", fireDataService.getMonthlyTrend(today.minusMonths(12), today));
        model.addAttribute("auditLogs", auditService.getAuditLogs(org.springframework.data.domain.PageRequest.of(0, 50)));
        return "admin/analytics";
    }

    @PostMapping("/sync-fires")
    public String syncFires(@RequestParam(defaultValue = "1") int days,
                            RedirectAttributes redirectAttributes) {
        try {
            SyncResult result = nasaFirmsService.syncFireData(days);
            redirectAttributes.addFlashAttribute("success",
                    String.format("Синхронізація завершена: отримано %d, збережено %d, дублікатів %d",
                            result.getTotalFetched(), result.getSaved(), result.getDuplicates()));
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Помилка синхронізації: " + e.getMessage());
        }
        return "redirect:/admin/dashboard";
    }
}
