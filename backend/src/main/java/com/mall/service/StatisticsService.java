package com.mall.service;

import com.mall.dto.DashboardDTO;
import com.mall.dto.SalesTrendDTO;
import com.mall.dto.TopProductDTO;
import com.mall.entity.Order;
import com.mall.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StatisticsService {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final SalesStatisticsRepository salesStatisticsRepository;
    private final OrderItemRepository orderItemRepository;

    public DashboardDTO getDashboardOverview() {
        DashboardDTO dto = new DashboardDTO();

        // Total counts
        dto.setTotalUsers(userRepository.count());
        dto.setTotalProducts(productRepository.count());
        dto.setTotalOrders(orderRepository.count());

        // Total sales (paid and completed orders)
        BigDecimal totalSales = orderRepository.sumTotalAmountForPaidOrders();
        dto.setTotalSales(totalSales != null ? totalSales : BigDecimal.ZERO);

        // Today's statistics
        LocalDateTime startOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        dto.setTodayOrders(orderRepository.countTodayOrders(startOfDay));
        BigDecimal todaySales = orderRepository.sumTodaySales(startOfDay);
        dto.setTodaySales(todaySales != null ? todaySales : BigDecimal.ZERO);

        // Pending orders
        dto.setPendingOrders(orderRepository.countByStatus(Order.STATUS_PENDING));

        // Low stock products (threshold: 10)
        dto.setLowStockProducts((long) productRepository.findLowStockProducts(10).size());

        return dto;
    }

    public List<SalesTrendDTO> getSalesTrend(LocalDate startDate, LocalDate endDate) {
        if (startDate == null) {
            startDate = LocalDate.now().minusDays(30);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }

        List<Object[]> results = salesStatisticsRepository.findDailySalesSummary(startDate, endDate);
        List<SalesTrendDTO> trends = new ArrayList<>();

        for (Object[] row : results) {
            LocalDate date = (LocalDate) row[0];
            Long salesCount = (Long) row[1];
            BigDecimal salesAmount = (BigDecimal) row[2];

            trends.add(new SalesTrendDTO(
                    date,
                    salesCount != null ? salesCount.intValue() : 0,
                    salesAmount != null ? salesAmount : BigDecimal.ZERO
            ));
        }

        return trends;
    }

    public List<TopProductDTO> getTopProducts(LocalDate startDate, LocalDate endDate, Integer limit) {
        if (startDate == null) {
            startDate = LocalDate.now().minusDays(30);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }
        if (limit == null || limit <= 0) {
            limit = 10;
        }

        LocalDateTime startTime = startDate.atStartOfDay();
        LocalDateTime endTime = endDate.atTime(23, 59, 59);

        List<Object[]> results = orderItemRepository.findTopSellingProducts(startTime, endTime);
        List<TopProductDTO> topProducts = new ArrayList<>();

        int count = 0;
        for (Object[] row : results) {
            if (count >= limit) break;

            Long productId = (Long) row[0];
            String productName = (String) row[1];
            Long salesCount = (Long) row[2];
            BigDecimal salesAmount = (BigDecimal) row[3];

            topProducts.add(new TopProductDTO(
                    productId,
                    productName,
                    salesCount != null ? salesCount.intValue() : 0,
                    salesAmount != null ? salesAmount : BigDecimal.ZERO
            ));

            count++;
        }

        return topProducts;
    }
}
