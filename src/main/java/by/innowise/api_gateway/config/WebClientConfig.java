package by.innowise.api_gateway.config;

import io.netty.channel.ChannelOption;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;

@Slf4j
@Configuration
public class WebClientConfig {
    private static final int TIMEOUT = 5000;

    @Value("${service-url.auth}")
    private String authServiceUrl;

    @Value("${service-url.user}")
    private String userServiceUrl;

    @Bean
    public WebClient authServiceWebClient(WebClient.Builder webClientBuilder) {
        return createWebClient(webClientBuilder, authServiceUrl);
    }

    @Bean
    public WebClient userServiceWebClient(WebClient.Builder webClientBuilder) {
        return createWebClient(webClientBuilder, userServiceUrl);
    }

    private WebClient createWebClient(WebClient.Builder webClientBuilder, String baseUrl) {
        return webClientBuilder
                .baseUrl(baseUrl)
                .clientConnector(new ReactorClientHttpConnector(
                        HttpClient.create()
                                .responseTimeout(Duration.ofMillis(TIMEOUT))
                                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, TIMEOUT)
                ))
                .filter(ExchangeFilterFunction.ofRequestProcessor(
                        request -> {
                            log.info("Request: {} {}", request.method(), request.url());
                            return Mono.just(request);
                        }
                ))
                .build();
    }
}
