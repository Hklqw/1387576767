package com.mall.controller;

import com.mall.dto.*;
import com.mall.entity.User;
import com.mall.service.ProductService;
import com.mall.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Tag(name = "商品接口", description = "商品管理相关操作")
public class ProductController {

    private final ProductService productService;
    private final UserService userService;

    @GetMapping
    @Operation(summary = "获取商品列表", description = "分页获取商品列表，支持搜索和筛选")
    public Result<PageDTO<ProductDTO>> getProducts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return Result.success(productService.getProducts(keyword, categoryId, status, pageable));
    }

    @GetMapping("/my")
    @PreAuthorize("hasAnyRole('ADMIN', 'MERCHANT')")
    @Operation(summary = "获取我的商品", description = "商家获取自己发布的商品列表")
    public Result<PageDTO<ProductDTO>> getMyProducts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String sellerType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        User currentUser = userService.getCurrentUserEntity();

        // Admin can filter by sellerType, Merchant sees only their own
        Long sellerId = null;
        String filterType = null;

        if ("MERCHANT".equals(currentUser.getRole())) {
            sellerId = currentUser.getId();
        } else if ("ADMIN".equals(currentUser.getRole())) {
            filterType = sellerType; // Allow admin to filter by type
        }

        return Result.success(productService.getProducts(keyword, null, null, sellerId, filterType, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取商品详情", description = "根据ID获取商品详情")
    public Result<ProductDTO> getProductById(@PathVariable Long id) {
        try {
            return Result.success(productService.getProductById(id));
        } catch (Exception e) {
            return Result.notFound(e.getMessage());
        }
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MERCHANT')")
    @Operation(summary = "创建商品", description = "创建新商品（仅管理员）")
    public Result<ProductDTO> createProduct(@Valid @RequestBody ProductRequest request) {
        try {
            return Result.success("创建成功", productService.createProduct(request));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MERCHANT')")
    @Operation(summary = "更新商品", description = "更新商品信息（仅管理员）")
    public Result<ProductDTO> updateProduct(@PathVariable Long id,
            @Valid @RequestBody ProductRequest request) {
        try {
            return Result.success("更新成功", productService.updateProduct(id, request));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MERCHANT')")
    @Operation(summary = "删除商品", description = "删除商品（仅管理员）")
    public Result<Void> deleteProduct(@PathVariable Long id) {
        try {
            productService.deleteProduct(id);
            return Result.success("删除成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/stock")
    @PreAuthorize("hasAnyRole('ADMIN', 'MERCHANT')")
    @Operation(summary = "更新库存", description = "更新商品库存（仅管理员）")
    public Result<ProductDTO> updateStock(@PathVariable Long id,
            @Valid @RequestBody StockUpdateRequest request) {
        try {
            return Result.success("库存更新成功", productService.updateStock(id, request.getStock()));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/low-stock")
    @PreAuthorize("hasAnyRole('ADMIN', 'MERCHANT')")
    @Operation(summary = "获取低库存商品", description = "获取库存低于阈值的商品列表（仅管理员）")
    public Result<List<ProductDTO>> getLowStockProducts(
            @RequestParam(defaultValue = "10") Integer threshold) {
        return Result.success(productService.getLowStockProducts(threshold));
    }
}
