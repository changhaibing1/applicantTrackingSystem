package com.recruit.manage.controller;

import com.recruit.manage.common.Result;
import com.recruit.manage.service.DashboardService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/overview")
    public Result<Object> overview(@RequestParam Map<String, Object> params) {
        return dashboardService.overview(params);
    }

    @GetMapping("/supplierCv")
    public Result<Object> supplierCv(@RequestParam Map<String, Object> params) {
        return dashboardService.supplierCv(params);
    }

    @GetMapping("/conversionRate")
    public Result<Object> conversionRate(@RequestParam Map<String, Object> params) {
        return dashboardService.conversionRate(params);
    }

    @GetMapping("/poolRatio")
    public Result<Object> poolRatio(@RequestParam Map<String, Object> params) {
        return dashboardService.poolRatio(params);
    }

    @GetMapping("/monthTrend")
    public Result<Object> monthTrend(@RequestParam Map<String, Object> params) {
        return dashboardService.monthTrend(params);
    }
}