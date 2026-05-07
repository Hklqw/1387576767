package com.mall.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ProductDTO {

    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private Integer stock;
    private Long categoryId;
    private String categoryName;
    private String imageUrl;
    private Integer status;
    private String statusText;
    private Long sellerId;
    private String sellerType;
    private String sellerTypeText; // "官网直营" 或 "商家自营"
    private String sellerName; // 商家名称
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
