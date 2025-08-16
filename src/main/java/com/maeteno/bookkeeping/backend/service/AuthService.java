package com.maeteno.bookkeeping.backend.service;

import com.maeteno.bookkeeping.backend.dto.AuthResponse;
import com.maeteno.bookkeeping.backend.dto.LoginRequest;
import com.maeteno.bookkeeping.backend.dto.RegisterRequest;
import com.maeteno.bookkeeping.backend.entity.User;
import com.maeteno.bookkeeping.backend.repository.UserRepository;
import com.maeteno.bookkeeping.backend.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    
    public Mono<AuthResponse> register(RegisterRequest request) {
        return userRepository.existsByUsername(request.getUsername())
                .flatMap(existsByUsername -> {
                    if (existsByUsername) {
                        return Mono.error(new RuntimeException("用户名已存在"));
                    }
                    return userRepository.existsByEmail(request.getEmail());
                })
                .flatMap(existsByEmail -> {
                    if (existsByEmail) {
                        return Mono.error(new RuntimeException("邮箱已被注册"));
                    }
                    
                    User user = new User();
                    user.setId(UUID.randomUUID());
                    user.setUsername(request.getUsername());
                    user.setEmail(request.getEmail());
                    user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
                    user.setCreatedAt(LocalDateTime.now());
                    user.setUpdatedAt(LocalDateTime.now());
                    
                    return userRepository.save(user);
                })
                .map(user -> {
                    String token = jwtUtil.generateToken(user.getId(), user.getUsername());
                    return new AuthResponse(token, user.getId(), user.getUsername(), user.getEmail());
                });
    }
    
    public Mono<AuthResponse> login(LoginRequest request) {
        return userRepository.findByUsername(request.getUsername())
                .switchIfEmpty(Mono.error(new RuntimeException("用户名或密码错误")))
                .flatMap(user -> {
                    if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
                        return Mono.error(new RuntimeException("用户名或密码错误"));
                    }
                    
                    String token = jwtUtil.generateToken(user.getId(), user.getUsername());
                    return Mono.just(new AuthResponse(token, user.getId(), user.getUsername(), user.getEmail()));
                });
    }
}