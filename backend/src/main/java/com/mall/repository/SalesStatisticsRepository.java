package com.mall.repository;

import com.mall.entity.SalesStatistics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface SalesStatisticsRepository extends JpaRepository<SalesStatistics, Long> {
    
    Optional<SalesStatistics> findByDateAndProductId(LocalDate date, Long productId);
    
    List<SalesStatistics> findByDateBetween(LocalDate startDate, LocalDate endDate);
    
    @Query("SELECT s.date, SUM(s.salesCount), SUM(s.salesAmount) FROM SalesStatistics s " +
           "WHERE s.date BETWEEN :startDate AND :endDate " +
           "GROUP BY s.date ORDER BY s.date")
    List<Object[]> findDailySalesSummary(@Param("startDate") LocalDate startDate, 
                                          @Param("endDate") LocalDate endDate);
    
    @Query("SELECT s.product.id, s.product.name, SUM(s.salesCount), SUM(s.salesAmount) " +
           "FROM SalesStatistics s WHERE s.date BETWEEN :startDate AND :endDate " +
           "GROUP BY s.product.id, s.product.name ORDER BY SUM(s.salesCount) DESC")
    List<Object[]> findTopProductsBySales(@Param("startDate") LocalDate startDate, 
                                           @Param("endDate") LocalDate endDate);
}
