package com.maeteno.bookkeeping.backend.core.dto;

import com.maeteno.bookkeeping.backend.core.entity.TransactionType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateCategoryRequest {
    
    @NotBlank(message = "分类名称不能为空")
    @Size(max = 50, message = "分类名称长度不能超过50个字符")
    private String name;
    
    @NotNull(message = "分类类型不能为空")
    private TransactionType type;
    
    @Size(max = 50, message = "图标长度不能超过50个字符")
    private String icon;
    
    private Integer sortOrder = 0;
}