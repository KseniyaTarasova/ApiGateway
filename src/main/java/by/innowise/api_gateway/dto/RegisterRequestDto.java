package by.innowise.api_gateway.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import org.hibernate.validator.constraints.Length;

import java.time.LocalDate;

public record RegisterRequestDto(
        @NotBlank(message = "Name should not be empty")
        @Length(min = 2, max = 20, message = "Name should be between 2 and 20 characters")
        String name,

        @NotBlank(message = "Surname should not be empty")
        @Length(min = 1, max = 30, message = "Surname should be between 1 and 30 characters")
        String surname,

        @NotNull(message = "Birth date should not be empty")
        @Past(message = "Birth date should be in the past")
        LocalDate birthDate,

        @NotBlank(message = "Email should not be empty")
        @Email(message = "Invalid email format")
        String email,

        @NotBlank(message = "Password is required")
        @Length(min = 8, message = "Password must be at least 8 characters long")
        String password
) {
}
