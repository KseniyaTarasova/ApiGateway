package by.innowise.api_gateway.dto;

import java.time.LocalDate;

public record UserRequestDto(
        String name,
        String surname,
        LocalDate birthDate,
        String email
) {
}
