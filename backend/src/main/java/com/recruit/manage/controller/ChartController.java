package com.recruit.manage.controller;

import com.recruit.manage.annotation.RequirePermission;
import com.recruit.manage.common.Result;
import com.recruit.manage.service.ChartService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 图表数据控制器
 * 对应API文档模块7，提供图表数据查询接口，数据格式适配ECharts组件
 * 
 * 接口列表：
 * 1. GET /api/chart/supplierCv - 供应商投递量柱状图
 * 2. GET /api/chart/rateLine - 转化率折线图
 * 3. GET /api/chart/poolEntryPie - 资源池入场人数饼图
 * 4. GET /api/chart/monthTrend - 月度趋势图
 * 5. GET /api/chart/drillDown - 图表下钻明细
 * 
 * 数据格式说明（适配ECharts）：
 * - 柱状图/折线图：返回{xAxis: [], series: [{name: '', data: []}]}
 * - 饼图：返回{legend: [], series: [{data: [{name: '', value: ''}]}]}
 * 
 * 权限适配：所有接口自动应用行级数据隔离，供应商仅查看自身数据
 */
@RestController
@RequestMapping("/api/chart")
public class ChartController {

    private final ChartService chartService;

    public ChartController(ChartService chartService) {
        this.chartService = chartService;
    }

    /**
     * 供应商投递量柱状图
     * 
     * 返回各供应商的简历投递量统计数据，用于ECharts柱状图展示
     * 
     * @param params 查询参数（startDate, endDate）
     * @return 柱状图数据，格式：{xAxis: 供应商名称数组, series: [{name: '简历投递量', data: 数值数组}]}
     */
    @RequirePermission("chart:supplierCv")
    @GetMapping("/supplierCv")
    public Result<Object> supplierCvBar(@RequestParam Map<String, Object> params) {
        return chartService.supplierCvBar(params);
    }

    /**
     * 转化率折线图
     * 
     * 返回各阶段转化率随时间变化的数据，用于ECharts折线图展示
     * 
     * @param params 查询参数（startDate, endDate, period: month/quarter/year）
     * @return 折线图数据，格式：{xAxis: 时间数组, series: [{name: '初筛通过率', data: []}, ...]}
     */
    @RequirePermission("chart:rateLine")
    @GetMapping("/rateLine")
    public Result<Object> rateLineChart(@RequestParam Map<String, Object> params) {
        return chartService.rateLineChart(params);
    }

    /**
     * 资源池入场人数饼图
     * 
     * 返回各资源池的实际入场人数分布，用于ECharts饼图展示
     * 
     * @param params 查询参数（startDate, endDate）
     * @return 饼图数据，格式：{legend: 资源池名称数组, series: [{data: [{name: '', value: ''}]}]}
     */
    @RequirePermission("chart:poolEntryPie")
    @GetMapping("/poolEntryPie")
    public Result<Object> poolEntryPie(@RequestParam Map<String, Object> params) {
        return chartService.poolEntryPie(params);
    }

    /**
     * 月度趋势图
     * 
     * 返回各指标的月度趋势数据，用于ECharts多维度趋势图展示
     * 
     * @param params 查询参数（year, startMonth, endMonth）
     * @return 趋势图数据，格式：{xAxis: 月份数组, series: [{name: '简历投递量', data: []}, ...]}
     */
    @RequirePermission("chart:monthTrend")
    @GetMapping("/monthTrend")
    public Result<Object> monthTrendChart(@RequestParam Map<String, Object> params) {
        return chartService.monthTrendChart(params);
    }

    /**
     * 图表下钻明细
     * 
     * 点击图表维度时，查看对应岗位级别的详细数据
     * 
     * @param params 查询参数（dimension: supplier/pool/xinchuang/contract/month, dimensionValue: 维度值, startDate, endDate）
     * @return 岗位明细数据列表，包含各阶段数量和转化率
     */
    @RequirePermission("chart:drillDown")
    @GetMapping("/drillDown")
    public Result<Object> drillDown(@RequestParam Map<String, Object> params) {
        return chartService.drillDown(params);
    }
}