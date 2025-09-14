package by.innowise.api_gateway.service;

import by.innowise.api_gateway.dto.AuthRequestDto;
import by.innowise.api_gateway.dto.AuthResponseDto;
import by.innowise.api_gateway.dto.RegisterRequestDto;
import by.innowise.api_gateway.dto.RegisterResponseDto;
import by.innowise.api_gateway.dto.UserRequestDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthenticationService {
    private final WebClient authServiceWebClient;
    private final UserService userService;

    public Mono<Boolean> validateToken(String token) {
        return authServiceWebClient.get()
                .uri("/auth/validate")
                .header(HttpHeaders.AUTHORIZATION, token)
                .retrieve()
                .toBodilessEntity()
                .map(response -> true)
                .onErrorResume(WebClientResponseException.Unauthorized.class,
                        e -> Mono.just(false))
                .onErrorResume(WebClientResponseException.Forbidden.class,
                        e -> Mono.just(false));
    }

    public Mono<ResponseEntity<RegisterResponseDto>> register(RegisterRequestDto request) {
        AuthRequestDto authRequest = new AuthRequestDto(request.email(),
                request.password());
        UserRequestDto userRequest = new UserRequestDto(request.name(),
                request.surname(),
                request.birthDate(),
                request.email());

        return registerInAuthService(authRequest)
                .flatMap(authResponse ->
                        userService.createUser(userRequest, authResponse.accessToken())
                        .map(userResponse -> ResponseEntity
                                .status(HttpStatus.CREATED)
                                .body(new RegisterResponseDto(authResponse, userResponse)))
                        .onErrorResume(e -> deleteUserInAuthService(request.email(), authResponse.accessToken())
                                .then(Mono.error(new RuntimeException(
                                        "Failed to create user in User Service. Roll back Auth Service.", e
                                )))
                        )
                );
    }

    private Mono<AuthResponseDto> registerInAuthService(AuthRequestDto request) {
        return authServiceWebClient.post()
                .uri("/auth/register")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(AuthResponseDto.class)
                .doOnSuccess(res ->
                        log.info("User registered successfully"))
                .doOnError(e ->
                        log.error("Failed to register user: {}", e.getMessage()));
    }

    private Mono<Void> deleteUserInAuthService(String login, String token) {
        return authServiceWebClient.delete()
                .uri("/auth/{login}", login)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .retrieve()
                .toBodilessEntity()
                .doOnSuccess(res ->
                        log.info("User deleted successfully"))
                .doOnError(e ->
                        log.error("Failed to delete user: {}", e.getMessage()))
                .then();
    }
}
