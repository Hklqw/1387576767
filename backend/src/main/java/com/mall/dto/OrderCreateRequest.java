package com.mall.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class OrderCreateRequest {
    
    @NotEmpty(message = "购物车商品不能为空")
    private List<Long> cartItemIds;
}
