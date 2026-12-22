package com.maeteno.bookkeeping.backend.api.controller;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.maeteno.bookkeeping.backend.core.dto.CreateCategoryRequest;
import com.maeteno.bookkeeping.backend.core.dto.ResponseData;
import com.maeteno.bookkeeping.backend.core.entity.Category;
import com.maeteno.bookkeeping.backend.core.entity.TransactionType;
import com.maeteno.bookkeeping.backend.core.service.CategoryService;
import com.maeteno.bookkeeping.backend.core.util.AuthUtil;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/account-books/{accountBookId}/categories")
@RequiredArgsConstructor
@Validated
@Tag(name = "分类管理", description = "账本分类相关操作接口")
@SecurityRequirement(name = "Bearer Authentication")
public class CategoryController {
    
    private final CategoryService categoryService;

    @GetMapping
    @Operation(summary = "获取账本分类列表", description = "获取指定账本的所有分类")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "获取成功"),
            @ApiResponse(responseCode = "403", description = "无权限访问", content = @Content(schema = @Schema(implementation = ResponseData.class)))
    })
    public Mono<ResponseEntity<ResponseData<java.util.List<Category>>>> getAccountBookCategories(
            @PathVariable UUID accountBookId,
            @Parameter(description = "分类类型筛选") @RequestParam(required = false) TransactionType type) {
        return AuthUtil.getCurrentUserId()
                .flatMap(userId -> {
                    if (type != null) {
                        return categoryService.getAccountBookCategoriesByType(accountBookId, userId, type).collectList();
                    } else {
                        return categoryService.getAccountBookCategories(accountBookId, userId).collectList();
                    }
                })
                .map(categories -> ResponseEntity.ok(ResponseData.success("获取分类列表成功", categories)))
                .onErrorReturn(ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(ResponseData.error(403, "无权限访问该账本")));
    }

    @PostMapping
    @Operation(summary = "创建分类", description = "在指定账本中创建新分类")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "创建成功"),
            @ApiResponse(responseCode = "400", description = "请求参数错误", content = @Content(schema = @Schema(implementation = ResponseData.class))),
            @ApiResponse(responseCode = "403", description = "无权限操作", content = @Content(schema = @Schema(implementation = ResponseData.class)))
    })
    public Mono<ResponseEntity<ResponseData<Category>>> createCategory(
            @PathVariable UUID accountBookId,
            @Valid @RequestBody CreateCategoryRequest request) {
        return AuthUtil.getCurrentUserId()
                .flatMap(userId -> categoryService.createCategory(accountBookId, userId, request))
                .map(category -> ResponseEntity.ok(ResponseData.success("分类创建成功", category)))
                .onErrorReturn(ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(ResponseData.error(400, "分类创建失败")));
    }

    @PutMapping("/{categoryId}")
    @Operation(summary = "更新分类", description = "更新分类信息")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "更新成功"),
            @ApiResponse(responseCode = "400", description = "请求参数错误", content = @Content(schema = @Schema(implementation = ResponseData.class))),
            @ApiResponse(responseCode = "403", description = "无权限操作", content = @Content(schema = @Schema(implementation = ResponseData.class))),
            @ApiResponse(responseCode = "404", description = "分类不存在", content = @Content(schema = @Schema(implementation = ResponseData.class)))
    })
    public Mono<ResponseEntity<ResponseData<Category>>> updateCategory(
            @PathVariable UUID accountBookId,
            @PathVariable UUID categoryId,
            @Valid @RequestBody CreateCategoryRequest request) {
        return AuthUtil.getCurrentUserId()
                .flatMap(userId -> categoryService.updateCategory(categoryId, userId, request))
                .map(category -> ResponseEntity.ok(ResponseData.success("分类更新成功", category)))
                .onErrorReturn(ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(ResponseData.error(403, "无权限更新该分类")));
    }

    @DeleteMapping("/{categoryId}")
    @Operation(summary = "删除分类", description = "删除分类")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "删除成功"),
            @ApiResponse(responseCode = "403", description = "无权限操作", content = @Content(schema = @Schema(implementation = ResponseData.class))),
            @ApiResponse(responseCode = "404", description = "分类不存在", content = @Content(schema = @Schema(implementation = ResponseData.class)))
    })
    public Mono<ResponseEntity<ResponseData<String>>> deleteCategory(
            @PathVariable UUID accountBookId,
            @PathVariable UUID categoryId) {
        return AuthUtil.getCurrentUserId()
                .flatMap(userId -> categoryService.deleteCategory(categoryId, userId)
                        .thenReturn(ResponseEntity.ok(ResponseData.success("分类删除成功", "ok"))))
                .onErrorReturn(ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(ResponseData.error(403, "无权限删除该分类")));
    }
}