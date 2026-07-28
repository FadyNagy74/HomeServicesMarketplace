package com.homeservices.gateway;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class AuthenticationFilter implements GlobalFilter, Ordered {

    private final WebClient.Builder webClientBuilder;

    public AuthenticationFilter(WebClient.Builder webClientBuilder) {
        this.webClientBuilder = webClientBuilder;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();
        if (path.contains("/users/login") || path.contains("/users/register")) {
            return chain.filter(exchange);
        }
        if (!request.getHeaders().containsKey(HttpHeaders.AUTHORIZATION)) {
            return onError(exchange, "Missing Authorization Header", HttpStatus.UNAUTHORIZED);
        }
        String sessionId = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        return webClientBuilder.build()
                .get()
                .uri("http://localhost:8084/api/users/validate-session")
                .header(HttpHeaders.AUTHORIZATION, sessionId)
                .retrieve()
                .bodyToMono(Session.class)
                .flatMap(session -> {
                    ServerHttpRequest mutatedRequest = exchange.getRequest().mutate()
                            .header("X-User-Id", String.valueOf(session.userId))
                            .header("X-User-Username", session.username)
                            .header("X-User-Profession", session.professionType != null ? session.professionType : "")
                            .header("X-User-Roles", session.roles)
                            .headers(headers -> headers.remove(HttpHeaders.AUTHORIZATION))
                            .build();
                    return chain.filter(exchange.mutate().request(mutatedRequest).build());
                })
                .onErrorResume(e -> {
                    e.printStackTrace();
                    return onError(exchange, "Invalid Session", HttpStatus.UNAUTHORIZED);
                });
    }

    public static class Session {
        public Integer userId;
        public String username;
        public String professionType;
        public String roles;
    }

    private Mono<Void> onError(ServerWebExchange exchange, String err, HttpStatus httpStatus) {
        exchange.getResponse().setStatusCode(httpStatus);
        return exchange.getResponse().setComplete();
    }

    @Override
    public int getOrder() {
        return -1;
    }
}