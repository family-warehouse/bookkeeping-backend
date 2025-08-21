package com.maeteno.bookkeeping.backend.core.repository;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;

import com.maeteno.bookkeeping.backend.core.entity.Transaction;
import com.maeteno.bookkeeping.backend.core.entity.TransactionType;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface TransactionRepository extends R2dbcRepository<Transaction, UUID> {
    
    Flux<Transaction> findByAccountBookIdOrderByTransactionDateDesc(UUID accountBookId);
    
    Flux<Transaction> findByAccountBookIdOrderByTransactionDateDesc(UUID accountBookId, Pageable pageable);
    
    Flux<Transaction> findByAccountBookIdAndTypeOrderByTransactionDateDesc(UUID accountBookId, TransactionType type);
    
    Flux<Transaction> findByAccountBookIdAndCategoryIdOrderByTransactionDateDesc(UUID accountBookId, UUID categoryId);
    
    Flux<Transaction> findByAccountBookIdAndUserIdOrderByTransactionDateDesc(UUID accountBookId, UUID userId);
    
    @Query("SELECT * FROM transactions WHERE account_book_id = :accountBookId " +
           "AND transaction_date >= :startDate AND transaction_date <= :endDate " +
           "ORDER BY transaction_date DESC")
    Flux<Transaction> findByAccountBookIdAndTransactionDateBetween(UUID accountBookId, LocalDateTime startDate, LocalDateTime endDate);
    
    @Query("SELECT SUM(amount) FROM transactions WHERE account_book_id = :accountBookId AND type = :type")
    Mono<Double> sumAmountByAccountBookIdAndType(UUID accountBookId, TransactionType type);
    
    @Query("SELECT COUNT(*) FROM transactions WHERE account_book_id = :accountBookId")
    Mono<Long> countByAccountBookId(UUID accountBookId);
    
    Mono<Void> deleteByAccountBookId(UUID accountBookId);
}