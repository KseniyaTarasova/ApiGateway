package by.innowise.api_gateway.service;

import by.innowise.api_gateway.dto.UserRequestDto;
import by.innowise.api_gateway.dto.UserResponseDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    private final WebClient userServiceWebClient;

    public Mono<UserResponseDto> createUser(UserRequestDto user, String token) {
        return userServiceWebClient.post()
                .uri("/users")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .bodyValue(user)
                .retrieve()
                .bodyToMono(UserResponseDto.class)
                .doOnSuccess(res -> log.info("User created successfully: {}", res))
                .doOnError(e -> log.error("Error while creating user: {}", e.getMessage()));
    }
}
