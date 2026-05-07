package com.mall.controller;

import com.mall.dto.*;
import com.mall.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
@Tag(name = "分类接口", description = "商品分类管理")
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    @Operation(summary = "获取所有分类", description = "获取所有商品分类列表")
    public Result<List<CategoryDTO>> getAllCategories() {
        return Result.success(categoryService.getAllCategories());
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取分类详情", description = "根据ID获取分类详情")
    public Result<CategoryDTO> getCategoryById(@PathVariable Long id) {
        try {
            return Result.success(categoryService.getCategoryById(id));
        } catch (Exception e) {
            return Result.notFound(e.getMessage());
        }
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "创建分类", description = "创建新的商品分类（仅管理员）")
    public Result<CategoryDTO> createCategory(@Valid @RequestBody CategoryRequest request) {
        try {
            return Result.success("创建成功", categoryService.createCategory(request));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "更新分类", description = "更新商品分类（仅管理员）")
    public Result<CategoryDTO> updateCategory(@PathVariable Long id, 
                                               @Valid @RequestBody CategoryRequest request) {
        try {
            return Result.success("更新成功", categoryService.updateCategory(id, request));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "删除分类", description = "删除商品分类（仅管理员）")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        try {
            categoryService.deleteCategory(id);
            return Result.success("删除成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
