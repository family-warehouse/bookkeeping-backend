package com.maeteno.bookkeeping.backend.controller;

import com.maeteno.bookkeeping.backend.dto.ApiResponse;
import com.maeteno.bookkeeping.backend.dto.AuthResponse;
import com.maeteno.bookkeeping.backend.dto.LoginRequest;
import com.maeteno.bookkeeping.backend.dto.RegisterRequest;
import com.maeteno.bookkeeping.backend.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "认证管理", description = "用户注册、登录、登出等认证相关接口")
public class AuthController {
    
    private final AuthService authService;
    
    @PostMapping("/register")
    @Operation(summary = "用户注册", description = "创建新用户账户")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "注册成功",
                    content = @Content(schema = @Schema(implementation = AuthResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "注册失败，请求参数无效",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class))
            )
    })
    public Mono<ResponseEntity<ApiResponse<AuthResponse>>> register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request)
                .map(authResponse -> ResponseEntity.ok(ApiResponse.success("注册成功", authResponse)))
                .onErrorReturn(ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(ApiResponse.error(400, "注册失败")));
    }
    
    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "用户账户登录，成功后返回JWT令牌")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "登录成功",
                    content = @Content(schema = @Schema(implementation = AuthResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "登录失败，用户名或密码错误",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class))
            )
    })
    public Mono<ResponseEntity<ApiResponse<AuthResponse>>> login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request)
                .map(authResponse -> ResponseEntity.ok(ApiResponse.success("登录成功", authResponse)))
                .onErrorReturn(ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error(401, "登录失败")));
    }
    
    @PostMapping("/logout")
    @Operation(summary = "用户登出", description = "用户登出当前会话")
    @SecurityRequirement(name = "Bearer Authentication")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "登出成功",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class))
            )
    })
    public Mono<ResponseEntity<ApiResponse<String>>> logout() {
        return Mono.just(ResponseEntity.ok(ApiResponse.success("登出成功", "ok")));
    }
}