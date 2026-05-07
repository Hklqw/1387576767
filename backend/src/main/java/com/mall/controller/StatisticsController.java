package com.mall.controller;

import com.mall.dto.*;
import com.mall.service.StatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'MERCHANT')")
@Tag(name = "统计接口", description = "销售统计和数据分析")
public class StatisticsController {

    private final StatisticsService statisticsService;

    @GetMapping("/overview")
    @Operation(summary = "获取仪表盘数据", description = "获取仪表盘概览数据")
    public Result<DashboardDTO> getDashboardOverview() {
        return Result.success(statisticsService.getDashboardOverview());
    }

    @GetMapping("/sales")
    @Operation(summary = "获取销售趋势", description = "获取指定时间范围内的销售趋势数据")
    public Result<List<SalesTrendDTO>> getSalesTrend(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return Result.success(statisticsService.getSalesTrend(startDate, endDate));
    }

    @GetMapping("/top-products")
    @Operation(summary = "获取热销商品", description = "获取指定时间范围内的热销商品排行")
    public Result<List<TopProductDTO>> getTopProducts(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(statisticsService.getTopProducts(startDate, endDate, limit));
    }
}
