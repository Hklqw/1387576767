package com.mall.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "sales_statistics", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"date", "product_id"})
})
public class SalesStatistics {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate date;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private Product product;

    @Column(name = "sales_count")
    private Integer salesCount = 0;

    @Column(name = "sales_amount", precision = 10, scale = 2)
    private BigDecimal salesAmount = BigDecimal.ZERO;
}
