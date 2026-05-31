package ua.edu.fires.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import ua.edu.fires.dto.UserUpdateDto;
import ua.edu.fires.entity.User;
import ua.edu.fires.service.FireDataService;
import ua.edu.fires.service.UserService;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

@Controller
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final FireDataService fireDataService;

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Користувача не знайдено"));

        model.addAttribute("user", user);

        LocalDate today = LocalDate.now();
        model.addAttribute("weekStats", fireDataService.getStatistics(today.minusDays(7), today));
        model.addAttribute("todayFires", fireDataService.getTodayFiresCount());
        model.addAttribute("totalFires", fireDataService.getTotalFiresCount());

        return "user/dashboard";
    }

    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Користувача не знайдено"));

        model.addAttribute("user", user);
        model.addAttribute("updateDto", new UserUpdateDto(user.getFullName(), user.getEmail(), user.getPhone()));

        return "user/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@AuthenticationPrincipal UserDetails userDetails,
                                @Valid @ModelAttribute("updateDto") UserUpdateDto dto,
                                BindingResult result,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            User user = userService.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Користувача не знайдено"));
            model.addAttribute("user", user);
            return "user/profile";
        }

        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Користувача не знайдено"));

        try {
            userService.updateUser(user.getId(), dto);
            redirectAttributes.addFlashAttribute("success", "Профіль оновлено успішно");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/user/profile";
    }

    @PostMapping("/change-password")
    public String changePassword(@AuthenticationPrincipal UserDetails userDetails,
                                 @RequestParam String currentPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam String confirmPassword,
                                 RedirectAttributes redirectAttributes) {
        if (!newPassword.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("error", "Нові паролі не співпадають");
            return "redirect:/user/profile";
        }

        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Користувача не знайдено"));

        try {
            userService.changePassword(user.getId(), currentPassword, newPassword);
            redirectAttributes.addFlashAttribute("success", "Пароль змінено успішно");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/user/profile";
    }

    @GetMapping("/history")
    public String fireHistory(@RequestParam(defaultValue = "0") int page,
                              @RequestParam(required = false) String startDate,
                              @RequestParam(required = false) String endDate,
                              Model model) {
        LocalDate start;
        LocalDate end;
        try {
            start = startDate != null ? LocalDate.parse(startDate) : LocalDate.now().minusDays(30);
            end = endDate != null ? LocalDate.parse(endDate) : LocalDate.now();
        } catch (DateTimeParseException e) {
            start = LocalDate.now().minusDays(30);
            end = LocalDate.now();
        }

        model.addAttribute("fires", fireDataService.getFilteredFires(start, end, null, null, PageRequest.of(page, 20)));
        model.addAttribute("startDate", start);
        model.addAttribute("endDate", end);
        model.addAttribute("statistics", fireDataService.getStatistics(start, end));

        return "user/history";
    }
}
