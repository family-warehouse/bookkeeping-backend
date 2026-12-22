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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.maeteno.bookkeeping.backend.core.dto.CreateTransactionRequest;
import com.maeteno.bookkeeping.backend.core.dto.ResponseData;
import com.maeteno.bookkeeping.backend.core.entity.Transaction;
import com.maeteno.bookkeeping.backend.core.entity.TransactionType;
import com.maeteno.bookkeeping.backend.core.service.TransactionService;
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
@RequiredArgsConstructor
@Validated
@Tag(name = "交易管理", description = "交易记录相关操作接口")
@SecurityRequirement(name = "Bearer Authentication")
public class TransactionController {
    
    private final TransactionService transactionService;

    @GetMapping("/api/v1/account-books/{accountBookId}/transactions")
    @Operation(summary = "获取账本交易记录列表", description = "获取指定账本的交易记录")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "获取成功"),
            @ApiResponse(responseCode = "403", description = "无权限访问", content = @Content(schema = @Schema(implementation = ResponseData.class)))
    })
    public Mono<ResponseEntity<ResponseData<java.util.List<Transaction>>>> getAccountBookTransactions(
            @PathVariable UUID accountBookId,
            @Parameter(description = "交易类型筛选") @RequestParam(required = false) TransactionType type,
            @Parameter(description = "页码") @RequestParam(required = false) Integer page,
            @Parameter(description = "页大小") @RequestParam(required = false) Integer size) {
        return AuthUtil.getCurrentUserId()
                .flatMap(userId -> {
                    if (type != null) {
                        return transactionService.getAccountBookTransactionsByType(accountBookId, userId, type).collectList();
                    } else {
                        return transactionService.getAccountBookTransactions(accountBookId, userId, page, size).collectList();
                    }
                })
                .map(transactions -> ResponseEntity.ok(ResponseData.success("获取交易记录列表成功", transactions)))
                .onErrorReturn(ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(ResponseData.error(403, "无权限访问该账本")));
    }

    @PostMapping("/api/v1/account-books/{accountBookId}/transactions")
    @Operation(summary = "创建交易记录", description = "在指定账本中创建新的交易记录")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "创建成功"),
            @ApiResponse(responseCode = "400", description = "请求参数错误", content = @Content(schema = @Schema(implementation = ResponseData.class))),
            @ApiResponse(responseCode = "403", description = "无权限操作", content = @Content(schema = @Schema(implementation = ResponseData.class)))
    })
    public Mono<ResponseEntity<ResponseData<Transaction>>> createTransaction(
            @PathVariable UUID accountBookId,
            @Valid @RequestBody CreateTransactionRequest request) {
        return AuthUtil.getCurrentUserId()
                .flatMap(userId -> transactionService.createTransaction(accountBookId, userId, request))
                .map(transaction -> ResponseEntity.ok(ResponseData.success("交易记录创建成功", transaction)))
                .onErrorReturn(ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(ResponseData.error(400, "交易记录创建失败")));
    }

    @GetMapping("/api/v1/transactions/{id}")
    @Operation(summary = "获取交易记录详情", description = "根据ID获取交易记录详细信息")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "获取成功"),
            @ApiResponse(responseCode = "403", description = "无权限访问", content = @Content(schema = @Schema(implementation = ResponseData.class))),
            @ApiResponse(responseCode = "404", description = "交易记录不存在", content = @Content(schema = @Schema(implementation = ResponseData.class)))
    })
    public Mono<ResponseEntity<ResponseData<Transaction>>> getTransactionById(@PathVariable UUID id) {
        return AuthUtil.getCurrentUserId()
                .flatMap(userId -> transactionService.getTransactionById(id, userId))
                .map(transaction -> ResponseEntity.ok(ResponseData.success("获取交易记录详情成功", transaction)))
                .onErrorReturn(ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(ResponseData.error(403, "无权限访问该交易记录")));
    }

    @PutMapping("/api/v1/transactions/{id}")
    @Operation(summary = "更新交易记录", description = "更新交易记录信息")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "更新成功"),
            @ApiResponse(responseCode = "400", description = "请求参数错误", content = @Content(schema = @Schema(implementation = ResponseData.class))),
            @ApiResponse(responseCode = "403", description = "无权限操作", content = @Content(schema = @Schema(implementation = ResponseData.class))),
            @ApiResponse(responseCode = "404", description = "交易记录不存在", content = @Content(schema = @Schema(implementation = ResponseData.class)))
    })
    public Mono<ResponseEntity<ResponseData<Transaction>>> updateTransaction(
            @PathVariable UUID id,
            @Valid @RequestBody CreateTransactionRequest request) {
        return AuthUtil.getCurrentUserId()
                .flatMap(userId -> transactionService.updateTransaction(id, userId, request))
                .map(transaction -> ResponseEntity.ok(ResponseData.success("交易记录更新成功", transaction)))
                .onErrorReturn(ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(ResponseData.error(403, "无权限更新该交易记录")));
    }

    @DeleteMapping("/api/v1/transactions/{id}")
    @Operation(summary = "删除交易记录", description = "删除交易记录")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "删除成功"),
            @ApiResponse(responseCode = "403", description = "无权限操作", content = @Content(schema = @Schema(implementation = ResponseData.class))),
            @ApiResponse(responseCode = "404", description = "交易记录不存在", content = @Content(schema = @Schema(implementation = ResponseData.class)))
    })
    public Mono<ResponseEntity<ResponseData<String>>> deleteTransaction(@PathVariable UUID id) {
        return AuthUtil.getCurrentUserId()
                .flatMap(userId -> transactionService.deleteTransaction(id, userId)
                        .thenReturn(ResponseEntity.ok(ResponseData.success("交易记录删除成功", "ok"))))
                .onErrorReturn(ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(ResponseData.error(403, "无权限删除该交易记录")));
    }
}