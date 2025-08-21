package com.maeteno.bookkeeping.backend.core.service;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.maeteno.bookkeeping.backend.core.dto.CreateCategoryRequest;
import com.maeteno.bookkeeping.backend.core.entity.Category;
import com.maeteno.bookkeeping.backend.core.entity.TransactionType;
import com.maeteno.bookkeeping.backend.core.repository.CategoryRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final AccountBookService accountBookService;

    public Flux<Category> getAccountBookCategories(UUID accountBookId, UUID userId) {
        log.info("获取账本分类列表，账本ID: {}, 用户ID: {}", accountBookId, userId);
        
        return accountBookService.hasAccountBookAccess(accountBookId, userId)
                .flatMapMany(hasAccess -> {
                    if (!hasAccess) {
                        log.warn("用户无权访问账本分类，账本ID: {}, 用户ID: {}", accountBookId, userId);
                        return Flux.error(new RuntimeException("无权访问该账本"));
                    }
                    
                    return categoryRepository.findByAccountBookIdOrderBySortOrder(accountBookId)
                            .doOnNext(category -> log.debug("找到分类: {} - {} ({})", 
                                    category.getId(), category.getName(), category.getType()));
                });
    }

    public Flux<Category> getAccountBookCategoriesByType(UUID accountBookId, UUID userId, TransactionType type) {
        log.info("获取账本特定类型分类列表，账本ID: {}, 用户ID: {}, 类型: {}", accountBookId, userId, type);
        
        return accountBookService.hasAccountBookAccess(accountBookId, userId)
                .flatMapMany(hasAccess -> {
                    if (!hasAccess) {
                        log.warn("用户无权访问账本分类，账本ID: {}, 用户ID: {}", accountBookId, userId);
                        return Flux.error(new RuntimeException("无权访问该账本"));
                    }
                    
                    return categoryRepository.findByAccountBookIdAndTypeOrderBySortOrder(accountBookId, type)
                            .doOnNext(category -> log.debug("找到{}分类: {} - {}", 
                                    type, category.getId(), category.getName()));
                });
    }

    public Mono<Category> createCategory(UUID accountBookId, UUID userId, CreateCategoryRequest request) {
        log.info("创建分类，账本ID: {}, 用户ID: {}, 分类名称: {}", accountBookId, userId, request.getName());
        
        return accountBookService.hasAccountBookAdminAccess(accountBookId, userId)
                .flatMap(hasAccess -> {
                    if (!hasAccess) {
                        log.warn("用户无权创建分类，账本ID: {}, 用户ID: {}", accountBookId, userId);
                        return Mono.error(new RuntimeException("无权限在该账本创建分类"));
                    }
                    
                    return categoryRepository.existsByAccountBookIdAndNameAndType(
                            accountBookId, request.getName(), request.getType())
                            .flatMap(exists -> {
                                if (exists) {
                                    log.warn("分类已存在，账本ID: {}, 分类名称: {}, 类型: {}", 
                                            accountBookId, request.getName(), request.getType());
                                    return Mono.error(new RuntimeException("该类型下分类名称已存在"));
                                }
                                
                                Category category = new Category();
                                category.setAccountBookId(accountBookId);
                                category.setName(request.getName());
                                category.setType(request.getType());
                                category.setIcon(request.getIcon());
                                category.setSortOrder(request.getSortOrder());
                                category.setCreatedAt(LocalDateTime.now());
                                
                                return categoryRepository.save(category)
                                        .doOnNext(saved -> log.info("分类创建成功，分类ID: {}, 名称: {}", 
                                                saved.getId(), saved.getName()));
                            });
                });
    }

    public Mono<Category> updateCategory(UUID categoryId, UUID userId, CreateCategoryRequest request) {
        log.info("更新分类，分类ID: {}, 用户ID: {}", categoryId, userId);
        
        return categoryRepository.findById(categoryId)
                .switchIfEmpty(Mono.error(new RuntimeException("分类不存在")))
                .flatMap(category -> 
                    accountBookService.hasAccountBookAdminAccess(category.getAccountBookId(), userId)
                            .flatMap(hasAccess -> {
                                if (!hasAccess) {
                                    log.warn("用户无权更新分类，分类ID: {}, 用户ID: {}", categoryId, userId);
                                    return Mono.error(new RuntimeException("无权限更新该分类"));
                                }
                                
                                // 检查新名称是否与其他分类冲突
                                return categoryRepository.existsByAccountBookIdAndNameAndType(
                                        category.getAccountBookId(), request.getName(), request.getType())
                                        .flatMap(exists -> {
                                            if (exists && !category.getName().equals(request.getName())) {
                                                return Mono.error(new RuntimeException("该类型下分类名称已存在"));
                                            }
                                            
                                            category.setName(request.getName());
                                            category.setType(request.getType());
                                            category.setIcon(request.getIcon());
                                            category.setSortOrder(request.getSortOrder());
                                            
                                            return categoryRepository.save(category)
                                                    .doOnNext(updated -> log.info("分类更新成功，分类ID: {}", updated.getId()));
                                        });
                            }));
    }

    public Mono<Void> deleteCategory(UUID categoryId, UUID userId) {
        log.info("删除分类，分类ID: {}, 用户ID: {}", categoryId, userId);
        
        return categoryRepository.findById(categoryId)
                .switchIfEmpty(Mono.error(new RuntimeException("分类不存在")))
                .flatMap(category -> 
                    accountBookService.hasAccountBookAdminAccess(category.getAccountBookId(), userId)
                            .flatMap(hasAccess -> {
                                if (!hasAccess) {
                                    log.warn("用户无权删除分类，分类ID: {}, 用户ID: {}", categoryId, userId);
                                    return Mono.error(new RuntimeException("无权限删除该分类"));
                                }
                                
                                return categoryRepository.deleteById(categoryId)
                                        .doOnSuccess(result -> log.info("分类删除成功，分类ID: {}", categoryId));
                            }));
    }

    public Mono<Category> getCategoryById(UUID categoryId, UUID userId) {
        log.info("获取分类详情，分类ID: {}, 用户ID: {}", categoryId, userId);
        
        return categoryRepository.findById(categoryId)
                .switchIfEmpty(Mono.error(new RuntimeException("分类不存在")))
                .flatMap(category -> 
                    accountBookService.hasAccountBookAccess(category.getAccountBookId(), userId)
                            .flatMap(hasAccess -> {
                                if (!hasAccess) {
                                    log.warn("用户无权访问分类，分类ID: {}, 用户ID: {}", categoryId, userId);
                                    return Mono.error(new RuntimeException("无权访问该分类"));
                                }
                                
                                return Mono.just(category);
                            }));
    }
}