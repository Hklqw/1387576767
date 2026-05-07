package com.mall.repository;

import com.mall.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query("SELECT o FROM Order o LEFT JOIN FETCH o.user LEFT JOIN FETCH o.orderItems WHERE o.orderNo = :orderNo")
    Optional<Order> findByOrderNo(@Param("orderNo") String orderNo);

    @Query("SELECT o FROM Order o LEFT JOIN FETCH o.user WHERE o.user.id = :userId")
    Page<Order> findByUserId(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT o FROM Order o LEFT JOIN FETCH o.user WHERE o.status = :status")
    Page<Order> findByStatus(@Param("status") Integer status, Pageable pageable);

    @Query("SELECT o FROM Order o LEFT JOIN FETCH o.user WHERE o.user.id = :userId AND o.status = :status")
    Page<Order> findByUserIdAndStatus(@Param("userId") Long userId, @Param("status") Integer status, Pageable pageable);

    @Query("SELECT o FROM Order o LEFT JOIN FETCH o.user LEFT JOIN FETCH o.orderItems WHERE o.id = :id")
    Optional<Order> findByIdWithDetails(@Param("id") Long id);

    @Query("SELECT o FROM Order o LEFT JOIN FETCH o.user")
    Page<Order> findAllWithUser(Pageable pageable);

    @Query("SELECT o FROM Order o WHERE o.createdAt BETWEEN :startTime AND :endTime")
    List<Order> findByCreatedAtBetween(@Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    @Query("SELECT COUNT(o) FROM Order o WHERE o.status = :status")
    Long countByStatus(@Param("status") Integer status);

    @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.status IN (2, 3)")
    java.math.BigDecimal sumTotalAmountForPaidOrders();

    @Query("SELECT COUNT(o) FROM Order o WHERE o.createdAt >= :startOfDay")
    Long countTodayOrders(@Param("startOfDay") LocalDateTime startOfDay);

    @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.status IN (2, 3) AND o.createdAt >= :startOfDay")
    java.math.BigDecimal sumTodaySales(@Param("startOfDay") LocalDateTime startOfDay);
}
