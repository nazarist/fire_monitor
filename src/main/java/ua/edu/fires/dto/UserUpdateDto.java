package ua.edu.fires.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserUpdateDto {

    @Size(max = 100, message = "Ім'я не може перевищувати 100 символів")
    private String fullName;

    @Email(message = "Невірний формат email")
    private String email;

    @Size(max = 20, message = "Номер телефону не може перевищувати 20 символів")
    private String phone;
}
