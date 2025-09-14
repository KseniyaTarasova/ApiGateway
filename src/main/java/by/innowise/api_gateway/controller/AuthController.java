package by.innowise.api_gateway.controller;

import by.innowise.api_gateway.dto.RegisterRequestDto;
import by.innowise.api_gateway.dto.RegisterResponseDto;
import by.innowise.api_gateway.service.AuthenticationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {
    private final AuthenticationService authenticationService;

    @PostMapping("/register")
    public Mono<ResponseEntity<RegisterResponseDto>> register(@RequestBody @Valid RegisterRequestDto request) {
        return authenticationService.register(request);
    }
}
