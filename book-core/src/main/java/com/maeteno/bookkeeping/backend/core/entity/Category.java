package com.maeteno.bookkeeping.backend.core.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import lombok.Data;

@Data
@Table("categories")
public class Category {
    @Id
    private UUID id;
    
    @Column("account_book_id")
    private UUID accountBookId;
    
    @Column("name")
    private String name;
    
    @Column("type")
    private TransactionType type;
    
    @Column("icon")
    private String icon;
    
    @Column("sort_order")
    private Integer sortOrder;
    
    @Column("created_at")
    private LocalDateTime createdAt;
}