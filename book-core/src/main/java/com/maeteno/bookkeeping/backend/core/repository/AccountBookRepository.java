package com.maeteno.bookkeeping.backend.core.repository;

import java.util.UUID;

import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;

import com.maeteno.bookkeeping.backend.core.entity.AccountBook;

import reactor.core.publisher.Flux;

@Repository
public interface AccountBookRepository extends R2dbcRepository<AccountBook, UUID> {
    
    @Query("SELECT ab.* FROM account_books ab " +
           "JOIN account_book_users abu ON ab.id = abu.account_book_id " +
           "WHERE abu.user_id = :userId " +
           "ORDER BY ab.created_at DESC")
    Flux<AccountBook> findByUserId(UUID userId);
}