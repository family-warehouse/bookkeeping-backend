package com.maeteno.bookkeeping.backend.core.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import lombok.Data;

@Data
@Table("account_book_users")
public class AccountBookUser {
    @Id
    private UUID id;
    
    @Column("user_id")
    private UUID userId;
    
    @Column("account_book_id")
    private UUID accountBookId;
    
    @Column("role")
    private UserRole role;
    
    @Column("joined_at")
    private LocalDateTime joinedAt;
}