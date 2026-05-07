package com.mall.repository;

import com.mall.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    
    List<OrderItem> findByOrderId(Long orderId);
    
    @Query("SELECT oi.product.id, oi.productName, SUM(oi.quantity) as totalQty, SUM(oi.subtotal) as totalAmount " +
           "FROM OrderItem oi JOIN oi.order o " +
           "WHERE o.status IN (2, 3) AND o.createdAt BETWEEN :startTime AND :endTime " +
           "GROUP BY oi.product.id, oi.productName " +
           "ORDER BY totalQty DESC")
    List<Object[]> findTopSellingProducts(@Param("startTime") LocalDateTime startTime, 
                                          @Param("endTime") LocalDateTime endTime);
}
