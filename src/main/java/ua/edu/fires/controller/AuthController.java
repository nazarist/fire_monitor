package ua.edu.fires.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ua.edu.fires.dto.UserRegistrationDto;
import ua.edu.fires.service.UserService;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("user", new UserRegistrationDto());
        return "auth/register";
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("user") UserRegistrationDto dto,
                                BindingResult result,
                                RedirectAttributes redirectAttributes) {
        if (!dto.isPasswordConfirmed()) {
            result.rejectValue("confirmPassword", "error.user", "Паролі не співпадають");
        }

        if (result.hasErrors()) {
            return "auth/register";
        }

        try {
            userService.registerUser(dto);
            redirectAttributes.addFlashAttribute("success", "Реєстрація успішна! Тепер ви можете увійти.");
            return "redirect:/login";
        } catch (IllegalArgumentException e) {
            String message = e.getMessage();
            if (message != null && message.contains(":")) {
                String[] parts = message.split(":", 2);
                result.rejectValue(parts[0], "error.user", parts[1]);
            } else {
                result.rejectValue("username", "error.user", message);
            }
            return "auth/register";
        }
    }
}
