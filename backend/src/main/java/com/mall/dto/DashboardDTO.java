package com.mall.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardDTO {
    
    private Long totalUsers;
    private Long totalProducts;
    private Long totalOrders;
    private BigDecimal totalSales;
    private Long todayOrders;
    private BigDecimal todaySales;
    private Long pendingOrders;
    private Long lowStockProducts;
}
