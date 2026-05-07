package com.mall.service;

import cn.hutool.core.util.IdUtil;
import com.mall.dto.*;
import com.mall.entity.*;
import com.mall.repository.OrderRepository;
import com.mall.repository.ProductRepository;
import com.mall.repository.SalesStatisticsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final SalesStatisticsRepository salesStatisticsRepository;
    private final CartService cartService;
    private final UserService userService;

    @Transactional(readOnly = true)
    public PageDTO<OrderDTO> getOrders(Integer status, Pageable pageable) {
        User user = userService.getCurrentUserEntity();
        Page<Order> orders;

        boolean isAdmin = user.getRole().equals("ADMIN");

        if (isAdmin) {
            if (status != null) {
                orders = orderRepository.findByStatus(status, pageable);
            } else {
                orders = orderRepository.findAllWithUser(pageable);
            }
        } else {
            if (status != null) {
                orders = orderRepository.findByUserIdAndStatus(user.getId(), status, pageable);
            } else {
                orders = orderRepository.findByUserId(user.getId(), pageable);
            }
        }

        return PageDTO.of(orders, orders.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList()));
    }

    @Transactional(readOnly = true)
    public OrderDTO getOrderById(Long id) {
        User user = userService.getCurrentUserEntity();
        Order order = orderRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new RuntimeException("订单不存在"));

        // Check permission
        if (!user.getRole().equals("ADMIN") && !order.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("无权查看此订单");
        }

        return convertToDTO(order);
    }

    @Transactional(readOnly = true)
    public OrderDTO getOrderByOrderNo(String orderNo) {
        User user = userService.getCurrentUserEntity();
        Order order = orderRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new RuntimeException("订单不存在"));

        // Check permission
        if (!user.getRole().equals("ADMIN") && !order.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("无权查看此订单");
        }

        return convertToDTO(order);
    }

    @Transactional
    public OrderDTO createOrder(OrderCreateRequest request) {
        User user = userService.getCurrentUserEntity();
        List<CartItem> cartItems = cartService.getCartItemsByIds(request.getCartItemIds());

        if (cartItems.isEmpty()) {
            throw new RuntimeException("购物车为空");
        }

        // Validate stock
        for (CartItem item : cartItems) {
            Product product = item.getProduct();
            if (product.getStatus() != 1) {
                throw new RuntimeException("商品 " + product.getName() + " 已下架");
            }
            if (product.getStock() < item.getQuantity()) {
                throw new RuntimeException("商品 " + product.getName() + " 库存不足");
            }
        }

        // Create order
        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUser(user);
        order.setStatus(Order.STATUS_PENDING);

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (CartItem item : cartItems) {
            Product product = item.getProduct();

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setProductName(product.getName());
            orderItem.setProductPrice(product.getPrice());
            orderItem.setQuantity(item.getQuantity());
            orderItem.setSubtotal(product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));

            order.getOrderItems().add(orderItem);
            totalAmount = totalAmount.add(orderItem.getSubtotal());

            // Decrease stock
            product.setStock(product.getStock() - item.getQuantity());
            productRepository.save(product);
        }

        order.setTotalAmount(totalAmount);
        order = orderRepository.save(order);

        // Remove cart items
        List<Long> productIds = cartItems.stream()
                .map(item -> item.getProduct().getId())
                .collect(Collectors.toList());
        cartService.removeCartItems(productIds);

        return convertToDTO(order);
    }

    @Transactional
    public OrderDTO payOrder(Long id) {
        User user = userService.getCurrentUserEntity();
        Order order = orderRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new RuntimeException("订单不存在"));

        if (!order.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("无权操作此订单");
        }

        if (order.getStatus() != Order.STATUS_PENDING) {
            throw new RuntimeException("订单状态不正确，无法支付");
        }

        order.setStatus(Order.STATUS_PAID);
        order.setPaymentTime(LocalDateTime.now());
        order = orderRepository.save(order);

        // Update sales statistics
        updateSalesStatistics(order);

        return convertToDTO(order);
    }

    @Transactional
    public OrderDTO cancelOrder(Long id) {
        User user = userService.getCurrentUserEntity();
        Order order = orderRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new RuntimeException("订单不存在"));

        if (!user.getRole().equals("ADMIN") && !order.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("无权操作此订单");
        }

        if (order.getStatus() != Order.STATUS_PENDING) {
            throw new RuntimeException("只能取消待支付订单");
        }

        order.setStatus(Order.STATUS_CANCELLED);

        // Restore stock
        for (OrderItem item : order.getOrderItems()) {
            Product product = item.getProduct();
            product.setStock(product.getStock() + item.getQuantity());
            productRepository.save(product);
        }

        order = orderRepository.save(order);
        return convertToDTO(order);
    }

    @Transactional
    public OrderDTO completeOrder(Long id) {
        Order order = orderRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new RuntimeException("订单不存在"));

        if (order.getStatus() != Order.STATUS_PAID) {
            throw new RuntimeException("只能完成已支付订单");
        }

        order.setStatus(Order.STATUS_COMPLETED);
        order = orderRepository.save(order);
        return convertToDTO(order);
    }

    private String generateOrderNo() {
        return "ORD" + IdUtil.getSnowflakeNextIdStr();
    }

    private void updateSalesStatistics(Order order) {
        LocalDate today = LocalDate.now();

        for (OrderItem item : order.getOrderItems()) {
            SalesStatistics stats = salesStatisticsRepository
                    .findByDateAndProductId(today, item.getProduct().getId())
                    .orElse(null);

            if (stats == null) {
                stats = new SalesStatistics();
                stats.setDate(today);
                stats.setProduct(item.getProduct());
                stats.setSalesCount(0);
                stats.setSalesAmount(BigDecimal.ZERO);
            }

            stats.setSalesCount(stats.getSalesCount() + item.getQuantity());
            stats.setSalesAmount(stats.getSalesAmount().add(item.getSubtotal()));
            salesStatisticsRepository.save(stats);
        }
    }

    private OrderDTO convertToDTO(Order order) {
        OrderDTO dto = new OrderDTO();
        dto.setId(order.getId());
        dto.setOrderNo(order.getOrderNo());
        dto.setUserId(order.getUser().getId());
        dto.setUsername(order.getUser().getUsername());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setStatus(order.getStatus());
        dto.setStatusText(order.getStatusText());
        dto.setPaymentTime(order.getPaymentTime());
        dto.setCreatedAt(order.getCreatedAt());
        dto.setUpdatedAt(order.getUpdatedAt());

        dto.setItems(order.getOrderItems().stream()
                .map(this::convertToItemDTO)
                .collect(Collectors.toList()));

        return dto;
    }

    private OrderItemDTO convertToItemDTO(OrderItem item) {
        OrderItemDTO dto = new OrderItemDTO();
        dto.setId(item.getId());
        dto.setProductId(item.getProduct().getId());
        dto.setProductName(item.getProductName());
        dto.setProductPrice(item.getProductPrice());
        dto.setQuantity(item.getQuantity());
        dto.setSubtotal(item.getSubtotal());
        return dto;
    }
}
