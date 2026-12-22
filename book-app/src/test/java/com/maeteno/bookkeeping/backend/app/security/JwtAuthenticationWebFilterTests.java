package com.maeteno.bookkeeping.backend.app.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.web.server.WebFilterChain;

import com.maeteno.bookkeeping.backend.core.util.JwtUtil;

import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

class JwtAuthenticationWebFilterTests {

    private final JwtUtil jwtUtil = mock(JwtUtil.class);
    private final WebFilterChain chain = mock(WebFilterChain.class);
    private final JwtAuthenticationWebFilter filter = new JwtAuthenticationWebFilter(jwtUtil);

    @Test
    void authenticatedRequestExecutesChainOnlyOnce() {
        UUID userId = UUID.randomUUID();
        when(jwtUtil.isTokenExpired("valid-token")).thenReturn(false);
        when(jwtUtil.getUserIdFromToken("valid-token")).thenReturn(userId.toString());
        when(jwtUtil.getUsernameFromToken("valid-token")).thenReturn("smoke-user");

        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest
                .get("/api/v1/account-books")
                .header(HttpHeaders.AUTHORIZATION, "Bearer valid-token"));
        AtomicReference<Authentication> authentication = new AtomicReference<>();
        when(chain.filter(exchange)).thenReturn(ReactiveSecurityContextHolder.getContext()
                .doOnNext(context -> authentication.set(context.getAuthentication()))
                .then(Mono.empty()));

        StepVerifier.create(filter.filter(exchange, chain)).verifyComplete();

        verify(chain, times(1)).filter(exchange);
        assertEquals(userId.toString(), authentication.get().getName());
    }

    @Test
    void anonymousRequestExecutesChainOnlyOnceWithoutAuthentication() {
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/v1/account-books"));
        when(chain.filter(exchange)).thenReturn(Mono.empty());

        StepVerifier.create(filter.filter(exchange, chain)).verifyComplete();

        verify(chain, times(1)).filter(exchange);
        verifyNoInteractions(jwtUtil);
    }

    @Test
    void rejectedTokenFallsBackToAnonymousChainOnlyOnce() {
        when(jwtUtil.isTokenExpired(anyString())).thenReturn(true);
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest
                .get("/api/v1/account-books")
                .header(HttpHeaders.AUTHORIZATION, "Bearer expired-token"));
        when(chain.filter(exchange)).thenReturn(Mono.empty());

        StepVerifier.create(filter.filter(exchange, chain)).verifyComplete();

        verify(chain, times(1)).filter(exchange);
    }
}
