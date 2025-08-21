package com.maeteno.bookkeeping.backend.core.service;

import java.time.LocalDateTime;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.maeteno.bookkeeping.backend.core.dto.AuthResponse;
import com.maeteno.bookkeeping.backend.core.dto.LoginRequest;
import com.maeteno.bookkeeping.backend.core.dto.RegisterRequest;
import com.maeteno.bookkeeping.backend.core.entity.User;
import com.maeteno.bookkeeping.backend.core.repository.UserRepository;
import com.maeteno.bookkeeping.backend.core.util.JwtUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public Mono<AuthResponse> register(RegisterRequest request) {
        log.info("开始用户注册流程，用户名: {}, 邮箱: {}", request.getUsername(), request.getEmail());

        return userRepository.existsByUsername(request.getUsername())
                .doOnNext(exists -> log.debug(
                        "检查用户名是否存在 - SQL: SELECT COUNT(*) > 0 FROM users WHERE username = '{}', 结果: {}",
                        request.getUsername(), exists))
                .doOnError(error -> log.error("检查用户名存在性时发生错误，用户名: {}, 错误: {}",
                        request.getUsername(), error.getMessage(), error))
                .flatMap(existsByUsername -> {
                    if (existsByUsername) {
                        log.warn("用户注册失败，用户名已存在: {}", request.getUsername());
                        return Mono.error(new RuntimeException("用户名已存在"));
                    }
                    log.debug("用户名检查通过，开始检查邮箱: {}", request.getEmail());
                    return userRepository.existsByEmail(request.getEmail());
                })
                .doOnNext(exists -> log.debug(
                        "检查邮箱是否存在 - SQL: SELECT COUNT(*) > 0 FROM users WHERE email = '{}', 结果: {}",
                        request.getEmail(), exists))
                .doOnError(error -> log.error("检查邮箱存在性时发生错误，邮箱: {}, 错误: {}", request.getEmail(),
                        error.getMessage(), error))
                .flatMap(existsByEmail -> {
                    if (existsByEmail) {
                        log.warn("用户注册失败，邮箱已被注册: {}", request.getEmail());
                        return Mono.error(new RuntimeException("邮箱已被注册"));
                    }

                    log.debug("邮箱检查通过，开始创建用户");
                    User user = new User();
                    user.setUsername(request.getUsername());
                    user.setEmail(request.getEmail());
                    user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
                    user.setCreatedAt(LocalDateTime.now());
                    user.setUpdatedAt(LocalDateTime.now());

                    return userRepository.save(user);
                })
                .doOnNext(user -> log.info("用户注册成功，用户ID: {}, 用户名: {}", user.getId(),
                        user.getUsername()))
                .doOnError(error -> log.error("用户保存时发生错误，用户名: {}, 错误: {}", request.getUsername(),
                        error.getMessage(), error))
                .map(user -> {
                    String token = jwtUtil.generateToken(user.getId(), user.getUsername());
                    log.debug("为用户生成JWT令牌，用户ID: {}", user.getId());
                    return new AuthResponse(token, user.getId(), user.getUsername(),
                            user.getEmail());
                }).doOnError(error -> log.error("用户注册流程失败，用户名: {}, 最终错误: {}", request.getUsername(),
                        error.getMessage(), error));
    }

    public Mono<AuthResponse> login(LoginRequest request) {
        log.info("开始用户登录流程，用户名: {}", request.getUsername());

        return userRepository.findByUsername(request.getUsername())
                .doOnNext(user -> log.debug(
                        "查找用户 - SQL: SELECT * FROM users WHERE username = '{}', 找到用户ID: {}",
                        request.getUsername(), user.getId()))
                .doOnError(error -> log.error("查找用户时发生错误，用户名: {}, 错误: {}", request.getUsername(),
                        error.getMessage(), error))
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("用户登录失败，用户名不存在: {}", request.getUsername());
                    return Mono.error(new RuntimeException("用户名或密码错误"));
                }))
                .flatMap(user -> {
                    log.debug("验证用户密码，用户ID: {}", user.getId());
                    if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
                        log.warn("用户登录失败，密码错误，用户名: {}, 用户ID: {}", request.getUsername(),
                                user.getId());
                        return Mono.error(new RuntimeException("用户名或密码错误"));
                    }

                    log.info("用户登录成功，用户ID: {}, 用户名: {}", user.getId(), user.getUsername());
                    String token = jwtUtil.generateToken(user.getId(), user.getUsername());
                    log.debug("为用户生成JWT令牌，用户ID: {}", user.getId());
                    return Mono.just(new AuthResponse(token, user.getId(), user.getUsername(),
                            user.getEmail()));
                })
                .doOnError(error -> log.error("用户登录流程失败，用户名: {}, 最终错误: {}", request.getUsername(),
                        error.getMessage(), error));
    }
}
