package com.recruit.manage.controller;

import com.recruit.manage.annotation.RequirePermission;
import com.recruit.manage.common.Result;
import com.recruit.manage.service.StatService;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.Map;

/**
 * 统计分析控制器
 * 对应API文档模块7，提供多维度统计汇总与转化率自动计算功能
 * 
 * 接口列表：
 * 1. GET /api/stat/overview - 全局大盘统计
 * 2. GET /api/stat/supplier - 按供应商汇总统计
 * 3. GET /api/stat/pool - 按资源池汇总统计
 * 4. GET /api/stat/xinchuang - 按信创汇总统计
 * 5. GET /api/stat/contract - 按合同汇总统计
 * 6. GET /api/stat/month - 按月度汇总统计
 * 7. GET /api/stat/quarter - 按季度汇总统计
 * 8. GET /api/stat/year - 按年度汇总统计
 * 
 * 业务规则：
 * 1. 所有统计接口自动应用行级数据隔离，供应商仅查看自身数据
 * 2. 支持按时间范围筛选统计（startDate, endDate）
 * 3. 自动计算6类转化率，分母为0返回0，结果保留两位小数
 */
@RestController
@RequestMapping("/api/stat")
public class StatController {

    private final StatService statService;

    public StatController(StatService statService) {
        this.statService = statService;
    }

    /**
     * 全局大盘统计
     * 
     * 返回全局汇总数据，包含：
     * - 岗位总数、被响应岗位数、记录总数、供应商数、合同数
     * - 各阶段数量汇总（简历投递量、企划初筛通过量、用人复筛通过量、面试通过人数、实际入场人数）
     * - 6类转化率（岗位响应率、初筛通过率、二筛通过率、面试通过率、招录成功率、岗位满足率）
     * 
     * @param params 查询参数（startDate, endDate）
     * @return 全局统计数据
     */
    @RequirePermission("stat:overview")
    @GetMapping("/overview")
    public Result<Object> overview(@RequestParam Map<String, Object> params) {
        return statService.overview(params);
    }

    /**
     * 按供应商汇总统计
     * 
     * 按供应商维度分组汇总招聘数据，包含各阶段数量和转化率
     * 
     * @param params 查询参数（startDate, endDate）
     * @return 供应商维度统计数据列表
     */
    @RequirePermission("stat:supplier")
    @GetMapping("/supplier")
    public Result<Object> supplierSummary(@RequestParam Map<String, Object> params) {
        return statService.supplierSummary(params);
    }

    /**
     * 按资源池汇总统计
     * 
     * 按资源池维度分组汇总招聘数据，包含各阶段数量和转化率
     * 
     * @param params 查询参数（startDate, endDate）
     * @return 资源池维度统计数据列表
     */
    @RequirePermission("stat:pool")
    @GetMapping("/pool")
    public Result<Object> poolSummary(@RequestParam Map<String, Object> params) {
        return statService.poolSummary(params);
    }

    /**
     * 按信创汇总统计
     * 
     * 按信创/非信创岗位维度分组汇总招聘数据，包含各阶段数量和转化率
     * 
     * @param params 查询参数（startDate, endDate）
     * @return 信创维度统计数据列表（信创岗位、非信创岗位）
     */
    @RequirePermission("stat:xinchuang")
    @GetMapping("/xinchuang")
    public Result<Object> xinchuangSummary(@RequestParam Map<String, Object> params) {
        return statService.xinchuangSummary(params);
    }

    /**
     * 按合同汇总统计
     * 
     * 按合同维度分组汇总招聘数据，包含各阶段数量和转化率
     * 
     * @param params 查询参数（startDate, endDate）
     * @return 合同维度统计数据列表
     */
    @RequirePermission("stat:contract")
    @GetMapping("/contract")
    public Result<Object> contractSummary(@RequestParam Map<String, Object> params) {
        return statService.contractSummary(params);
    }

    /**
     * 按月度汇总统计
     * 
     * 按月度维度分组汇总招聘数据，支持指定年份和月份范围
     * 
     * @param params 查询参数（year, startMonth, endMonth, startDate, endDate）
     * @return 月度维度统计数据列表
     */
    @RequirePermission("stat:month")
    @GetMapping("/month")
    public Result<Object> monthSummary(@RequestParam Map<String, Object> params) {
        return statService.monthSummary(params);
    }

    /**
     * 按季度汇总统计
     * 
     * 按季度维度分组汇总招聘数据，支持指定年份和季度范围
     * 
     * @param params 查询参数（year, startQuarter, endQuarter, startDate, endDate）
     * @return 季度维度统计数据列表
     */
    @RequirePermission("stat:quarter")
    @GetMapping("/quarter")
    public Result<Object> quarterSummary(@RequestParam Map<String, Object> params) {
        return statService.quarterSummary(params);
    }

    /**
     * 按年度汇总统计
     * 
     * 按年度维度分组汇总招聘数据，支持指定年份范围
     * 
     * @param params 查询参数（startYear, endYear, startDate, endDate）
     * @return 年度维度统计数据列表
     */
    @RequirePermission("stat:year")
    @GetMapping("/year")
    public Result<Object> yearSummary(@RequestParam Map<String, Object> params) {
        return statService.yearSummary(params);
    }

    @RequirePermission("stat:pool")
    @GetMapping("/poolSummary")
    public Result<Object> resourcePoolSummary(@RequestParam Map<String, Object> params) {
        return statService.resourcePoolSummary(params);
    }

    @RequirePermission("stat:pool")
    @GetMapping("/poolSummary/export")
    public void exportResourcePoolSummary(@RequestParam Map<String, Object> params, HttpServletResponse response) {
        statService.exportResourcePoolSummary(params, response);
    }
}