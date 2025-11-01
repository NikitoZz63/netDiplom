package ru.netology.apigateway.filter;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import ru.netology.apigateway.client.TokenValidation;
import ru.netology.tokencontract.event.TokenValidationResponseEvent;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor

public class AuthValidationFilter implements GlobalFilter, Ordered {

    private final TokenValidation validation;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();
    @Value("#{'${auth.protected-paths}'.split(',')}")
    private List<String> protectedPaths = new ArrayList<>();

    @Override
    public int getOrder() {
        return 0;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        final String path = exchange.getRequest().getURI().getPath();

        boolean isProtected = protectedPaths.stream()
                .anyMatch(pattern -> pathMatcher.match(pattern, path));

        if (!isProtected) {
            return chain.filter(exchange);
        }

        // Получаем токен
        final String token = exchange.getRequest().getHeaders().getFirst("auth-token");

        if (token == null || token.isBlank()) {
            return unauthorized(exchange);
        }

        // Отправляем токен на валидацию
        Mono<TokenValidationResponseEvent> validationMono = Mono.fromCallable(() -> {
            TokenValidationResponseEvent response = validation.validateToken(token);
            return response;
        }).subscribeOn(Schedulers.boundedElastic());

        return validationMono.flatMap(resp -> {
            if (resp == null) {
                return unauthorized(exchange);
            }

            if (!resp.isValid()) {
                return unauthorized(exchange);
            }

            ServerWebExchange mutatedExchange = exchange.mutate()
                    .request(builder -> builder.headers(httpHeaders -> {
                        httpHeaders.set("x-user-id", String.valueOf(resp.userId()));
                        httpHeaders.set("auth-token", token);
                    }))
                    .build();

            return chain.filter(mutatedExchange);
        });
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        return exchange.getResponse().setComplete();
    }
}
