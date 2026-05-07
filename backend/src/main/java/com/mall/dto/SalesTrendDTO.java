package com.mall.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SalesTrendDTO {
    
    private LocalDate date;
    private Integer salesCount;
    private BigDecimal salesAmount;
}
