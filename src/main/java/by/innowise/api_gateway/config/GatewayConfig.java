package by.innowise.api_gateway.config;

import by.innowise.api_gateway.filter.JwtFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class GatewayConfig {
    private final JwtFilter filter;

    @Value("${service-url.user}")
    private String userServiceUrl;
    @Value("${service-url.auth}")
    private String authServiceUrl;
    @Value("${service-url.order}")
    private String orderServiceUrl;

    @Bean
    public RouteLocator routeLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("user-service", r -> r
                        .path("/users/**", "/cards/**")
                        .filters(f ->
                                f.filter(filter))
                        .uri(userServiceUrl))
                .route("order-service", r -> r
                        .path("/orders/**", "/items/**")
                        .filters(f ->
                                f.filter(filter))
                        .uri(orderServiceUrl))
                .route("authentication-service", r -> r
                        .path("/auth/**")
                        .and()
                        .not(p -> p.path("/auth/register"))
                        .filters(f ->
                                f.filter(filter))
                        .uri(authServiceUrl))
                .build();
    }
}
