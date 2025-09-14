package by.innowise.api_gateway.dto;

import java.time.LocalDate;

public record RegisterResponseDto(
        String accessToken,

        Long id,
        String name,
        String surname,
        LocalDate birthDate,
        String email
) {
    public RegisterResponseDto(AuthResponseDto authResponse, UserResponseDto userResponse) {
        this(authResponse.accessToken(),
                userResponse.id(),
                userResponse.name(),
                userResponse.surname(),
                userResponse.birthDate(),
                userResponse.email());
    }
}
