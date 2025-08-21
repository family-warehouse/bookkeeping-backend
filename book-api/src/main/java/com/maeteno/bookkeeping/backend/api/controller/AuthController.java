package com.maeteno.bookkeeping.backend.api.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.maeteno.bookkeeping.backend.core.dto.AuthResponse;
import com.maeteno.bookkeeping.backend.core.dto.LoginRequest;
import com.maeteno.bookkeeping.backend.core.dto.RegisterRequest;
import com.maeteno.bookkeeping.backend.core.dto.ResponseData;
import com.maeteno.bookkeeping.backend.core.service.AuthService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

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
            @ApiResponse(responseCode = "200", description = "注册成功", content = @Content(schema = @Schema(implementation = AuthResponse.class))),
            @ApiResponse(responseCode = "400", description = "注册失败，请求参数无效", content = @Content(schema = @Schema(implementation = ResponseData.class)))
    })
    public Mono<ResponseEntity<ResponseData<AuthResponse>>> register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request)
                .map(authResponse -> ResponseEntity.ok(ResponseData.success("注册成功", authResponse)))
                .onErrorReturn(ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(ResponseData.error(400, "注册失败")));
    }

    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "用户账户登录，成功后返回JWT令牌")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "登录成功", content = @Content(schema = @Schema(implementation = AuthResponse.class))),
            @ApiResponse(responseCode = "401", description = "登录失败，用户名或密码错误", content = @Content(schema = @Schema(implementation = ResponseData.class)))
    })
    public Mono<ResponseEntity<ResponseData<AuthResponse>>> login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request)
                .map(authResponse -> ResponseEntity.ok(ResponseData.success("登录成功", authResponse)))
                .onErrorReturn(ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ResponseData.error(401, "登录失败")));
    }

    @PostMapping("/logout")
    @Operation(summary = "用户登出", description = "用户登出当前会话")
    @SecurityRequirement(name = "Bearer Authentication")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "登出成功", content = @Content(schema = @Schema(implementation = ResponseData.class)))
    })
    public Mono<ResponseEntity<ResponseData<String>>> logout() {
        return Mono.just(ResponseEntity.ok(ResponseData.success("登出成功", "ok")));
    }
}