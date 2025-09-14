package by.innowise.api_gateway.filter;

import by.innowise.api_gateway.service.AuthenticationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtFilter implements GatewayFilter {
    private final AuthenticationService authenticationService;
    private final List<String> publicRoutes = List.of(
            "/auth/register",
            "/auth/login",
            "/auth/refresh",
            "/auth/validate"
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        if (!requiresAuthentication(exchange)) {
            return chain.filter(exchange);
        }

        String token = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);

        if (token == null || !token.startsWith("Bearer ")) {
            return prepareResponse(exchange);
        }

        return authenticationService.validateToken(token)
                .flatMap(valid -> {
                    if (!valid) {
                        log.error("Token validation failed for path: {}", exchange.getRequest().getURI());
                        return prepareResponse(exchange);
                    }
                    return chain.filter(exchange);
                })
                .onErrorResume(e -> {
                    log.error("Error while validating token: {}", e.getMessage());
                    return prepareResponse(exchange);
                });
    }

    private Mono<Void> prepareResponse(ServerWebExchange exchange) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        return exchange.getResponse().setComplete();
    }

    private boolean requiresAuthentication(ServerWebExchange exchange) {
        return !publicRoutes.contains(exchange.getRequest().getURI().getPath());
    }
}
