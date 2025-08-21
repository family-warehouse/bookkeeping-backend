package com.maeteno.bookkeeping.backend.core.service;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.maeteno.bookkeeping.backend.core.dto.CreateTransactionRequest;
import com.maeteno.bookkeeping.backend.core.entity.Transaction;
import com.maeteno.bookkeeping.backend.core.entity.TransactionType;
import com.maeteno.bookkeeping.backend.core.repository.TransactionRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountBookService accountBookService;
    private final CategoryService categoryService;

    public Flux<Transaction> getAccountBookTransactions(UUID accountBookId, UUID userId, Integer page, Integer size) {
        log.info("获取账本交易记录，账本ID: {}, 用户ID: {}, 页码: {}, 页大小: {}", accountBookId, userId, page, size);
        
        return accountBookService.hasAccountBookAccess(accountBookId, userId)
                .flatMapMany(hasAccess -> {
                    if (!hasAccess) {
                        log.warn("用户无权访问账本交易记录，账本ID: {}, 用户ID: {}", accountBookId, userId);
                        return Flux.error(new RuntimeException("无权访问该账本"));
                    }
                    
                    if (page != null && size != null) {
                        Pageable pageable = PageRequest.of(page, size);
                        return transactionRepository.findByAccountBookIdOrderByTransactionDateDesc(accountBookId, pageable)
                                .doOnNext(transaction -> log.debug("找到交易记录: {} - {}", 
                                        transaction.getId(), transaction.getAmount()));
                    } else {
                        return transactionRepository.findByAccountBookIdOrderByTransactionDateDesc(accountBookId)
                                .doOnNext(transaction -> log.debug("找到交易记录: {} - {}", 
                                        transaction.getId(), transaction.getAmount()));
                    }
                });
    }

    public Flux<Transaction> getAccountBookTransactionsByType(UUID accountBookId, UUID userId, TransactionType type) {
        log.info("获取账本特定类型交易记录，账本ID: {}, 用户ID: {}, 类型: {}", accountBookId, userId, type);
        
        return accountBookService.hasAccountBookAccess(accountBookId, userId)
                .flatMapMany(hasAccess -> {
                    if (!hasAccess) {
                        log.warn("用户无权访问账本交易记录，账本ID: {}, 用户ID: {}", accountBookId, userId);
                        return Flux.error(new RuntimeException("无权访问该账本"));
                    }
                    
                    return transactionRepository.findByAccountBookIdAndTypeOrderByTransactionDateDesc(accountBookId, type)
                            .doOnNext(transaction -> log.debug("找到{}交易记录: {} - {}", 
                                    type, transaction.getId(), transaction.getAmount()));
                });
    }

    public Mono<Transaction> createTransaction(UUID accountBookId, UUID userId, CreateTransactionRequest request) {
        log.info("创建交易记录，账本ID: {}, 用户ID: {}, 金额: {}", accountBookId, userId, request.getAmount());
        
        return accountBookService.hasAccountBookAccess(accountBookId, userId)
                .flatMap(hasAccess -> {
                    if (!hasAccess) {
                        log.warn("用户无权在账本创建交易记录，账本ID: {}, 用户ID: {}", accountBookId, userId);
                        return Mono.error(new RuntimeException("无权限在该账本创建交易记录"));
                    }
                    
                    // 验证分类是否属于该账本且类型匹配
                    return categoryService.getCategoryById(request.getCategoryId(), userId)
                            .flatMap(category -> {
                                if (!category.getAccountBookId().equals(accountBookId)) {
                                    log.warn("分类不属于该账本，账本ID: {}, 分类ID: {}", accountBookId, request.getCategoryId());
                                    return Mono.error(new RuntimeException("分类不属于该账本"));
                                }
                                
                                if (!category.getType().equals(request.getType())) {
                                    log.warn("交易类型与分类类型不匹配，请求类型: {}, 分类类型: {}", 
                                            request.getType(), category.getType());
                                    return Mono.error(new RuntimeException("交易类型与分类类型不匹配"));
                                }
                                
                                Transaction transaction = new Transaction();
                                transaction.setAccountBookId(accountBookId);
                                transaction.setUserId(userId);
                                transaction.setCategoryId(request.getCategoryId());
                                transaction.setAmount(request.getAmount());
                                transaction.setType(request.getType());
                                transaction.setDescription(request.getDescription());
                                transaction.setTransactionDate(request.getTransactionDate());
                                transaction.setCreatedAt(LocalDateTime.now());
                                transaction.setUpdatedAt(LocalDateTime.now());
                                
                                return transactionRepository.save(transaction)
                                        .doOnNext(saved -> log.info("交易记录创建成功，交易ID: {}, 金额: {}", 
                                                saved.getId(), saved.getAmount()));
                            });
                });
    }

    public Mono<Transaction> getTransactionById(UUID transactionId, UUID userId) {
        log.info("获取交易记录详情，交易ID: {}, 用户ID: {}", transactionId, userId);
        
        return transactionRepository.findById(transactionId)
                .switchIfEmpty(Mono.error(new RuntimeException("交易记录不存在")))
                .flatMap(transaction -> 
                    accountBookService.hasAccountBookAccess(transaction.getAccountBookId(), userId)
                            .flatMap(hasAccess -> {
                                if (!hasAccess) {
                                    log.warn("用户无权访问交易记录，交易ID: {}, 用户ID: {}", transactionId, userId);
                                    return Mono.error(new RuntimeException("无权访问该交易记录"));
                                }
                                
                                return Mono.just(transaction);
                            }));
    }

    public Mono<Transaction> updateTransaction(UUID transactionId, UUID userId, CreateTransactionRequest request) {
        log.info("更新交易记录，交易ID: {}, 用户ID: {}", transactionId, userId);
        
        return transactionRepository.findById(transactionId)
                .switchIfEmpty(Mono.error(new RuntimeException("交易记录不存在")))
                .flatMap(transaction -> 
                    accountBookService.hasAccountBookAccess(transaction.getAccountBookId(), userId)
                            .flatMap(hasAccess -> {
                                if (!hasAccess) {
                                    log.warn("用户无权更新交易记录，交易ID: {}, 用户ID: {}", transactionId, userId);
                                    return Mono.error(new RuntimeException("无权限更新该交易记录"));
                                }
                                
                                // 验证分类是否属于该账本且类型匹配
                                return categoryService.getCategoryById(request.getCategoryId(), userId)
                                        .flatMap(category -> {
                                            if (!category.getAccountBookId().equals(transaction.getAccountBookId())) {
                                                return Mono.error(new RuntimeException("分类不属于该账本"));
                                            }
                                            
                                            if (!category.getType().equals(request.getType())) {
                                                return Mono.error(new RuntimeException("交易类型与分类类型不匹配"));
                                            }
                                            
                                            transaction.setCategoryId(request.getCategoryId());
                                            transaction.setAmount(request.getAmount());
                                            transaction.setType(request.getType());
                                            transaction.setDescription(request.getDescription());
                                            transaction.setTransactionDate(request.getTransactionDate());
                                            transaction.setUpdatedAt(LocalDateTime.now());
                                            
                                            return transactionRepository.save(transaction)
                                                    .doOnNext(updated -> log.info("交易记录更新成功，交易ID: {}", updated.getId()));
                                        });
                            }));
    }

    public Mono<Void> deleteTransaction(UUID transactionId, UUID userId) {
        log.info("删除交易记录，交易ID: {}, 用户ID: {}", transactionId, userId);
        
        return transactionRepository.findById(transactionId)
                .switchIfEmpty(Mono.error(new RuntimeException("交易记录不存在")))
                .flatMap(transaction -> 
                    accountBookService.hasAccountBookAccess(transaction.getAccountBookId(), userId)
                            .flatMap(hasAccess -> {
                                if (!hasAccess) {
                                    log.warn("用户无权删除交易记录，交易ID: {}, 用户ID: {}", transactionId, userId);
                                    return Mono.error(new RuntimeException("无权限删除该交易记录"));
                                }
                                
                                return transactionRepository.deleteById(transactionId)
                                        .doOnSuccess(result -> log.info("交易记录删除成功，交易ID: {}", transactionId));
                            }));
    }
}