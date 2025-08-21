package com.maeteno.bookkeeping.backend.core.repository;

import java.util.UUID;

import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;

import com.maeteno.bookkeeping.backend.core.entity.Category;
import com.maeteno.bookkeeping.backend.core.entity.TransactionType;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface CategoryRepository extends R2dbcRepository<Category, UUID> {
    
    Flux<Category> findByAccountBookIdOrderBySortOrder(UUID accountBookId);
    
    Flux<Category> findByAccountBookIdAndTypeOrderBySortOrder(UUID accountBookId, TransactionType type);
    
    Mono<Boolean> existsByAccountBookIdAndNameAndType(UUID accountBookId, String name, TransactionType type);
    
    Mono<Void> deleteByAccountBookId(UUID accountBookId);
}