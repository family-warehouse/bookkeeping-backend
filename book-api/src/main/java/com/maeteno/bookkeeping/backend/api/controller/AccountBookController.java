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
import org.springframework.web.bind.annotation.RestController;

import com.maeteno.bookkeeping.backend.core.dto.CreateAccountBookRequest;
import com.maeteno.bookkeeping.backend.core.dto.ResponseData;
import com.maeteno.bookkeeping.backend.core.entity.AccountBook;
import com.maeteno.bookkeeping.backend.core.service.AccountBookService;
import com.maeteno.bookkeeping.backend.core.util.AuthUtil;

import io.swagger.v3.oas.annotations.Operation;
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
@RequestMapping("/api/v1/account-books")
@RequiredArgsConstructor
@Validated
@Tag(name = "账本管理", description = "账本相关操作接口")
@SecurityRequirement(name = "Bearer Authentication")
public class AccountBookController {

    private final AccountBookService accountBookService;

    @GetMapping
    @Operation(summary = "获取用户账本列表", description = "获取当前用户的所有账本")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "获取成功"),
            @ApiResponse(responseCode = "401", description = "未授权", content = @Content(schema = @Schema(implementation = ResponseData.class)))
    })
    public Mono<ResponseEntity<ResponseData<java.util.List<AccountBook>>>> getUserAccountBooks() {
        return AuthUtil.getCurrentUserId()
                .flatMap(userId -> accountBookService.getUserAccountBooks(userId).collectList())
                .map(accountBooks -> ResponseEntity.ok(ResponseData.success("获取账本列表成功", accountBooks)))
                .onErrorReturn(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(ResponseData.error(500, "获取账本列表失败")));
    }

    @PostMapping
    @Operation(summary = "创建账本", description = "创建新的账本")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "创建成功"),
            @ApiResponse(responseCode = "400", description = "请求参数错误", content = @Content(schema = @Schema(implementation = ResponseData.class))),
            @ApiResponse(responseCode = "401", description = "未授权", content = @Content(schema = @Schema(implementation = ResponseData.class)))
    })
    public Mono<ResponseEntity<ResponseData<AccountBook>>> createAccountBook(
            @Valid @RequestBody CreateAccountBookRequest request) {
        return AuthUtil.getCurrentUserId()
                .flatMap(userId -> accountBookService.createAccountBook(userId, request))
                .map(accountBook -> ResponseEntity.ok(ResponseData.success("账本创建成功", accountBook)))
                .onErrorReturn(ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(ResponseData.error(400, "账本创建失败")));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取账本详情", description = "根据ID获取账本详细信息")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "获取成功"),
            @ApiResponse(responseCode = "403", description = "无权限访问", content = @Content(schema = @Schema(implementation = ResponseData.class))),
            @ApiResponse(responseCode = "404", description = "账本不存在", content = @Content(schema = @Schema(implementation = ResponseData.class)))
    })
    public Mono<ResponseEntity<ResponseData<AccountBook>>> getAccountBookById(@PathVariable UUID id) {
        return AuthUtil.getCurrentUserId()
                .flatMap(userId -> accountBookService.getAccountBookById(id, userId))
                .map(accountBook -> ResponseEntity.ok(ResponseData.success("获取账本详情成功", accountBook)))
                .onErrorReturn(ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(ResponseData.error(403, "无权限访问该账本")));
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新账本", description = "更新账本信息")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "更新成功"),
            @ApiResponse(responseCode = "400", description = "请求参数错误", content = @Content(schema = @Schema(implementation = ResponseData.class))),
            @ApiResponse(responseCode = "403", description = "无权限操作", content = @Content(schema = @Schema(implementation = ResponseData.class))),
            @ApiResponse(responseCode = "404", description = "账本不存在", content = @Content(schema = @Schema(implementation = ResponseData.class)))
    })
    public Mono<ResponseEntity<ResponseData<AccountBook>>> updateAccountBook(@PathVariable UUID id,
            @Valid @RequestBody CreateAccountBookRequest request) {
        return AuthUtil.getCurrentUserId()
                .flatMap(userId -> accountBookService.updateAccountBook(id, userId, request))
                .map(accountBook -> ResponseEntity.ok(ResponseData.success("账本更新成功", accountBook)))
                .onErrorReturn(ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(ResponseData.error(403, "无权限更新该账本")));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除账本", description = "删除账本（仅限所有者）")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "删除成功"),
            @ApiResponse(responseCode = "403", description = "无权限操作", content = @Content(schema = @Schema(implementation = ResponseData.class))),
            @ApiResponse(responseCode = "404", description = "账本不存在", content = @Content(schema = @Schema(implementation = ResponseData.class)))
    })
    public Mono<ResponseEntity<ResponseData<String>>> deleteAccountBook(@PathVariable UUID id) {
        return AuthUtil.getCurrentUserId()
                .flatMap(userId -> accountBookService.deleteAccountBook(id, userId)
                        .thenReturn(ResponseEntity.ok(ResponseData.success("账本删除成功", "ok"))))
                .onErrorReturn(ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(ResponseData.error(403, "无权限删除该账本")));
    }
}