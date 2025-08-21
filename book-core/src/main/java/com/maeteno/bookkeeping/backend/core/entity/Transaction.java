package com.maeteno.bookkeeping.backend.core.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import lombok.Data;

@Data
@Table("transactions")
public class Transaction {
    @Id
    private UUID id;
    
    @Column("account_book_id")
    private UUID accountBookId;
    
    @Column("user_id")
    private UUID userId;
    
    @Column("category_id")
    private UUID categoryId;
    
    @Column("amount")
    private BigDecimal amount;
    
    @Column("type")
    private TransactionType type;
    
    @Column("description")
    private String description;
    
    @Column("transaction_date")
    private LocalDateTime transactionDate;
    
    @Column("created_at")
    private LocalDateTime createdAt;
    
    @Column("updated_at")
    private LocalDateTime updatedAt;
}