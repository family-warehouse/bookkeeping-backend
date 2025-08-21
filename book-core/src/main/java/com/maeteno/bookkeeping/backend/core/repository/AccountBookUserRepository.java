package com.maeteno.bookkeeping.backend.core.repository;

import java.util.UUID;

import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;

import com.maeteno.bookkeeping.backend.core.entity.AccountBookUser;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface AccountBookUserRepository extends R2dbcRepository<AccountBookUser, UUID> {
    
    Flux<AccountBookUser> findByAccountBookId(UUID accountBookId);
    
    Flux<AccountBookUser> findByUserId(UUID userId);
    
    Mono<AccountBookUser> findByUserIdAndAccountBookId(UUID userId, UUID accountBookId);
    
    Mono<Boolean> existsByUserIdAndAccountBookId(UUID userId, UUID accountBookId);
    
    Mono<Void> deleteByUserIdAndAccountBookId(UUID userId, UUID accountBookId);
}