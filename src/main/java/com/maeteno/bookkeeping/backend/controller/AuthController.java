package com.maeteno.bookkeeping.backend.controller;

import com.maeteno.bookkeeping.backend.dto.ApiResponse;
import com.maeteno.bookkeeping.backend.dto.AuthResponse;
import com.maeteno.bookkeeping.backend.dto.LoginRequest;
import com.maeteno.bookkeeping.backend.dto.RegisterRequest;
import com.maeteno.bookkeeping.backend.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Validated
public class AuthController {
    
    private final AuthService authService;
    
    @PostMapping("/register")
    public Mono<ResponseEntity<ApiResponse<AuthResponse>>> register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request)
                .map(authResponse -> ResponseEntity.ok(ApiResponse.success("注册成功", authResponse)))
                .onErrorReturn(ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(ApiResponse.error(400, "注册失败")));
    }
    
    @PostMapping("/login")
    public Mono<ResponseEntity<ApiResponse<AuthResponse>>> login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request)
                .map(authResponse -> ResponseEntity.ok(ApiResponse.success("登录成功", authResponse)))
                .onErrorReturn(ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error(401, "登录失败")));
    }
    
    @PostMapping("/logout")
    public Mono<ResponseEntity<ApiResponse<String>>> logout() {
        return Mono.just(ResponseEntity.ok(ApiResponse.success("登出成功", "ok")));
    }
}