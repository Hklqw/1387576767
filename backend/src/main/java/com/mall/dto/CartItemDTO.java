package com.mall.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CartItemDTO {

    private Long id;
    private Long productId;
    private String productName;
    private String productImage;
    private BigDecimal productPrice;
    private Integer productStock;
    private Integer quantity;
    private BigDecimal subtotal;
    private LocalDateTime createdAt;

    // For Admin View
    private Long userId;
    private String username;
}
