package com.maeteno.bookkeeping.backend.core.service;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.maeteno.bookkeeping.backend.core.dto.CreateAccountBookRequest;
import com.maeteno.bookkeeping.backend.core.entity.AccountBook;
import com.maeteno.bookkeeping.backend.core.entity.AccountBookUser;
import com.maeteno.bookkeeping.backend.core.entity.UserRole;
import com.maeteno.bookkeeping.backend.core.repository.AccountBookRepository;
import com.maeteno.bookkeeping.backend.core.repository.AccountBookUserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccountBookService {

    private final AccountBookRepository accountBookRepository;
    private final AccountBookUserRepository accountBookUserRepository;

    public Flux<AccountBook> getUserAccountBooks(UUID userId) {
        log.info("获取用户账本列表，用户ID: {}", userId);
        return accountBookRepository.findByUserId(userId)
                .doOnNext(accountBook -> log.debug("找到账本: {} - {}", accountBook.getId(), accountBook.getName()));
    }

    public Mono<AccountBook> createAccountBook(UUID userId, CreateAccountBookRequest request) {
        log.info("创建账本，用户ID: {}, 账本名称: {}", userId, request.getName());
        
        AccountBook accountBook = new AccountBook();
        accountBook.setName(request.getName());
        accountBook.setDescription(request.getDescription());
        accountBook.setCreatedAt(LocalDateTime.now());
        accountBook.setUpdatedAt(LocalDateTime.now());

        return accountBookRepository.save(accountBook)
                .doOnNext(savedBook -> log.debug("账本保存成功，账本ID: {}", savedBook.getId()))
                .flatMap(savedBook -> {
                    // 创建账本后，将创建者设置为OWNER
                    AccountBookUser accountBookUser = new AccountBookUser();
                    accountBookUser.setUserId(userId);
                    accountBookUser.setAccountBookId(savedBook.getId());
                    accountBookUser.setRole(UserRole.OWNER);
                    accountBookUser.setJoinedAt(LocalDateTime.now());

                    return accountBookUserRepository.save(accountBookUser)
                            .doOnNext(savedRelation -> log.debug("用户账本关联创建成功，关联ID: {}", savedRelation.getId()))
                            .thenReturn(savedBook);
                })
                .doOnSuccess(result -> log.info("账本创建成功，账本ID: {}, 账本名称: {}", result.getId(), result.getName()))
                .doOnError(error -> log.error("账本创建失败，用户ID: {}, 错误: {}", userId, error.getMessage(), error));
    }

    public Mono<AccountBook> getAccountBookById(UUID accountBookId, UUID userId) {
        log.info("获取账本详情，账本ID: {}, 用户ID: {}", accountBookId, userId);
        
        return hasAccountBookAccess(accountBookId, userId)
                .flatMap(hasAccess -> {
                    if (!hasAccess) {
                        log.warn("用户无权访问账本，账本ID: {}, 用户ID: {}", accountBookId, userId);
                        return Mono.error(new RuntimeException("无权访问该账本"));
                    }
                    
                    return accountBookRepository.findById(accountBookId)
                            .switchIfEmpty(Mono.error(new RuntimeException("账本不存在")))
                            .doOnNext(accountBook -> log.debug("找到账本: {} - {}", accountBook.getId(), accountBook.getName()));
                });
    }

    public Mono<AccountBook> updateAccountBook(UUID accountBookId, UUID userId, CreateAccountBookRequest request) {
        log.info("更新账本，账本ID: {}, 用户ID: {}", accountBookId, userId);
        
        return hasAccountBookAdminAccess(accountBookId, userId)
                .flatMap(hasAccess -> {
                    if (!hasAccess) {
                        log.warn("用户无权更新账本，账本ID: {}, 用户ID: {}", accountBookId, userId);
                        return Mono.error(new RuntimeException("无权限更新该账本"));
                    }
                    
                    return accountBookRepository.findById(accountBookId)
                            .switchIfEmpty(Mono.error(new RuntimeException("账本不存在")))
                            .flatMap(accountBook -> {
                                accountBook.setName(request.getName());
                                accountBook.setDescription(request.getDescription());
                                accountBook.setUpdatedAt(LocalDateTime.now());
                                
                                return accountBookRepository.save(accountBook);
                            })
                            .doOnNext(updated -> log.info("账本更新成功，账本ID: {}", updated.getId()));
                });
    }

    public Mono<Void> deleteAccountBook(UUID accountBookId, UUID userId) {
        log.info("删除账本，账本ID: {}, 用户ID: {}", accountBookId, userId);
        
        return isAccountBookOwner(accountBookId, userId)
                .flatMap(isOwner -> {
                    if (!isOwner) {
                        log.warn("用户无权删除账本，账本ID: {}, 用户ID: {}", accountBookId, userId);
                        return Mono.error(new RuntimeException("只有账本所有者可以删除账本"));
                    }
                    
                    return accountBookRepository.deleteById(accountBookId)
                            .doOnSuccess(result -> log.info("账本删除成功，账本ID: {}", accountBookId));
                });
    }

    public Mono<Boolean> hasAccountBookAccess(UUID accountBookId, UUID userId) {
        return accountBookUserRepository.existsByUserIdAndAccountBookId(userId, accountBookId);
    }

    public Mono<Boolean> hasAccountBookAdminAccess(UUID accountBookId, UUID userId) {
        return accountBookUserRepository.findByUserIdAndAccountBookId(userId, accountBookId)
                .map(relation -> relation.getRole() == UserRole.OWNER || relation.getRole() == UserRole.ADMIN)
                .defaultIfEmpty(false);
    }

    public Mono<Boolean> isAccountBookOwner(UUID accountBookId, UUID userId) {
        return accountBookUserRepository.findByUserIdAndAccountBookId(userId, accountBookId)
                .map(relation -> relation.getRole() == UserRole.OWNER)
                .defaultIfEmpty(false);
    }
}