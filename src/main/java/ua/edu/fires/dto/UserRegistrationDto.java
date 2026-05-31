package ua.edu.fires.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserRegistrationDto {

    @NotBlank(message = "Логін обов'язковий")
    @Size(min = 3, max = 50, message = "Логін має містити від 3 до 50 символів")
    private String username;

    @NotBlank(message = "Пароль обов'язковий")
    @Size(min = 6, message = "Пароль має містити мінімум 6 символів")
    private String password;

    @NotBlank(message = "Підтвердження пароля обов'язкове")
    private String confirmPassword;

    @NotBlank(message = "Email обов'язковий")
    @Email(message = "Невірний формат email")
    private String email;

    @Size(max = 100, message = "Ім'я не може перевищувати 100 символів")
    private String fullName;

    @Size(max = 20, message = "Номер телефону не може перевищувати 20 символів")
    private String phone;

    public boolean isPasswordConfirmed() {
        return password != null && password.equals(confirmPassword);
    }
}
