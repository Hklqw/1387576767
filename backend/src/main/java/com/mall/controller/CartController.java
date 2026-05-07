package com.mall.controller;

import com.mall.dto.*;
import com.mall.service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
@Tag(name = "购物车接口", description = "购物车管理相关操作")
public class CartController {

    private final CartService cartService;

    @GetMapping
    @Operation(summary = "获取购物车", description = "获取当前用户的购物车列表")
    public Result<List<CartItemDTO>> getCartItems() {
        return Result.success(cartService.getCartItems());
    }

    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('ADMIN', 'MERCHANT')")
    @Operation(summary = "获取所有购物车(管理员)", description = "获取所有用户的购物车列表")
    public Result<List<CartItemDTO>> getAllCartItems() {
        // In a real app, add @PreAuthorize("hasRole('ADMIN')")
        return Result.success(cartService.getAllCartItems());
    }

    @PostMapping
    @Operation(summary = "添加到购物车", description = "添加商品到购物车")
    public Result<CartItemDTO> addToCart(@Valid @RequestBody CartItemRequest request) {
        try {
            return Result.success("添加成功", cartService.addToCart(request));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新购物车项", description = "更新购物车商品数量")
    public Result<CartItemDTO> updateCartItem(@PathVariable Long id,
            @RequestParam Integer quantity) {
        try {
            return Result.success("更新成功", cartService.updateCartItem(id, quantity));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除购物车项", description = "从购物车中删除商品")
    public Result<Void> removeFromCart(@PathVariable Long id) {
        try {
            cartService.removeFromCart(id);
            return Result.success("删除成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping
    @Operation(summary = "清空购物车", description = "清空当前用户的购物车")
    public Result<Void> clearCart() {
        try {
            cartService.clearCart();
            return Result.success("购物车已清空", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/count")
    @Operation(summary = "获取购物车数量", description = "获取购物车中的商品数量")
    public Result<Integer> getCartItemCount() {
        return Result.success(cartService.getCartItemCount());
    }
}
