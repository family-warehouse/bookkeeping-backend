package com.maeteno.bookkeeping.backend.app.security;

import java.util.Optional;

import org.springframework.http.HttpHeaders;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;

import com.maeteno.bookkeeping.backend.core.util.JwtUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationWebFilter implements WebFilter {

    private final JwtUtil jwtUtil;

    @Override
    public @NonNull Mono<Void> filter(@NonNull ServerWebExchange exchange, @NonNull WebFilterChain chain) {
        String path = exchange.getRequest().getPath().value();

        // 跳过认证接口和公开接口
        if (path.startsWith("/api/v1/auth/") ||
                path.startsWith("/v3/api-docs") ||
                path.startsWith("/swagger-ui") ||
                path.startsWith("/webjars/") ||
                path.equals("/swagger-ui.html")) {
            return chain.filter(exchange);
        }

        return extractToken(exchange)
                .cast(String.class)
                .flatMap(this::authenticateToken)
                .map(Optional::of)
                .defaultIfEmpty(Optional.empty())
                .flatMap(authentication -> authentication
                        .map(auth -> chain.filter(exchange)
                                .contextWrite(ReactiveSecurityContextHolder.withAuthentication(auth)))
                        .orElseGet(() -> chain.filter(exchange)));
    }

    private @NonNull Mono<String> extractToken(@NonNull ServerWebExchange exchange) {
        log.debug("开始提取JWT token, Headers: {}", exchange.getRequest().getHeaders());
        String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            log.debug("提取到JWT token: {}", token.substring(0, Math.min(token.length(), 20)) + "...");
            return Mono.just(token);
        }

        log.debug("未找到有效的Authorization header, path: {}", exchange.getRequest().getPath().value());
        return Mono.empty();
    }

    private @NonNull Mono<Authentication> authenticateToken(@NonNull String token) {
        try {
            if (jwtUtil.isTokenExpired(token)) {
                log.warn("JWT token已过期");
                return Mono.empty();
            }

            String userId = jwtUtil.getUserIdFromToken(token);
            String username = jwtUtil.getUsernameFromToken(token);

            log.debug("JWT token验证成功，用户ID: {}, 用户名: {}", userId, username);

            // 创建认证对象，principal为userId，便于在服务中使用
            Authentication auth = new UsernamePasswordAuthenticationToken(userId, null, null);
            return Mono.just(auth);

        } catch (Exception e) {
            log.warn("JWT token验证失败: {}", e.getMessage());
            return Mono.empty();
        }
    }
}