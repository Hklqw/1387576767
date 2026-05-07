package com.mall.controller;

import com.mall.dto.*;
import com.mall.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "订单接口", description = "订单管理相关操作")
public class OrderController {

    private final OrderService orderService;

    @GetMapping
    @Operation(summary = "获取订单列表", description = "分页获取订单列表")
    public Result<PageDTO<OrderDTO>> getOrders(
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return Result.success(orderService.getOrders(status, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取订单详情", description = "根据ID获取订单详情")
    public Result<OrderDTO> getOrderById(@PathVariable Long id) {
        try {
            return Result.success(orderService.getOrderById(id));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/no/{orderNo}")
    @Operation(summary = "根据订单号获取订单", description = "根据订单号获取订单详情")
    public Result<OrderDTO> getOrderByOrderNo(@PathVariable String orderNo) {
        try {
            return Result.success(orderService.getOrderByOrderNo(orderNo));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping
    @Operation(summary = "创建订单", description = "从购物车创建订单")
    public Result<OrderDTO> createOrder(@Valid @RequestBody OrderCreateRequest request) {
        try {
            return Result.success("订单创建成功", orderService.createOrder(request));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/pay")
    @Operation(summary = "支付订单", description = "支付指定订单")
    public Result<OrderDTO> payOrder(@PathVariable Long id) {
        try {
            return Result.success("支付成功", orderService.payOrder(id));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/cancel")
    @Operation(summary = "取消订单", description = "取消指定订单")
    public Result<OrderDTO> cancelOrder(@PathVariable Long id) {
        try {
            return Result.success("订单已取消", orderService.cancelOrder(id));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('ADMIN', 'MERCHANT')")
    @Operation(summary = "完成订单", description = "标记订单为已完成（仅管理员）")
    public Result<OrderDTO> completeOrder(@PathVariable Long id) {
        try {
            return Result.success("订单已完成", orderService.completeOrder(id));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
