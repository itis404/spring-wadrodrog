package ru.itis.hungryfeed.web.form;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegistrationForm {

    @NotBlank(message = "Введите адрес электронной почты")
    @Email(message = "Некорректный адрес электронной почты")
    private String username;

    @NotBlank(message = "Введите пароль")
    @Size(min = 8, max = 256, message = "Пароль должен быть не короче 8 символов")
    private String password;

    @NotBlank(message = "Повторите пароль")
    private String confirmPassword;

    @AssertTrue(message = "Пароли не совпадают")
    public boolean isMatchPasswords() {
        return password != null && password.equals(confirmPassword);
    }
}
