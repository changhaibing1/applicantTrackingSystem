package com.recruit.manage.service;

import com.recruit.manage.common.Result;

import javax.servlet.http.HttpServletResponse;
import java.util.Map;

/**
 * 统计分析服务接口
 * 对应API文档模块7，提供多维度统计汇总与转化率自动计算功能
 * 
 * 功能列表：
 * 1. 全局大盘接口 - GET /api/stat/overview
 * 2. 按供应商汇总接口 - GET /api/stat/supplier
 * 3. 按资源池汇总接口 - GET /api/stat/pool
 * 4. 按信创汇总接口 - GET /api/stat/xinchuang
 * 5. 按合同汇总接口 - GET /api/stat/contract
 * 6. 按月度汇总接口 - GET /api/stat/month
 * 7. 按季度汇总接口 - GET /api/stat/quarter
 * 8. 按年度汇总接口 - GET /api/stat/year
 * 
 * 转化率计算：
 * 1. 岗位响应率 = 被响应岗位数 ÷ 岗位需求总数
 * 2. 初筛通过率 = 企划初筛通过量 ÷ 简历投递量
 * 3. 二筛通过率 = 用人复筛通过量 ÷ 企划初筛通过量
 * 4. 面试通过率 = 面试通过人数 ÷ 用人复筛通过量
 * 5. 招录成功率 = 实际入场人数 ÷ 面试通过人数
 * 6. 岗位满足率 = 实际入场人数 ÷ 岗位需求数
 */
public interface StatService {

    /**
     * 全局大盘统计
     * 
     * @param params 查询参数（startDate, endDate）
     * @return 全局统计数据（含各维度汇总和转化率）
     */
    Result<Object> overview(Map<String, Object> params);

    /**
     * 按供应商汇总统计
     * 
     * @param params 查询参数（startDate, endDate）
     * @return 供应商维度统计数据
     */
    Result<Object> supplierSummary(Map<String, Object> params);

    /**
     * 按资源池汇总统计
     * 
     * @param params 查询参数（startDate, endDate）
     * @return 资源池维度统计数据
     */
    Result<Object> poolSummary(Map<String, Object> params);

    /**
     * 按信创汇总统计
     * 
     * @param params 查询参数（startDate, endDate）
     * @return 信创维度统计数据（信创岗位 vs 非信创岗位）
     */
    Result<Object> xinchuangSummary(Map<String, Object> params);

    /**
     * 按合同汇总统计
     * 
     * @param params 查询参数（startDate, endDate）
     * @return 合同维度统计数据
     */
    Result<Object> contractSummary(Map<String, Object> params);

    /**
     * 按月度汇总统计
     * 
     * @param params 查询参数（year, startMonth, endMonth）
     * @return 月度维度统计数据
     */
    Result<Object> monthSummary(Map<String, Object> params);

    /**
     * 按季度汇总统计
     * 
     * @param params 查询参数（year, startQuarter, endQuarter）
     * @return 季度维度统计数据
     */
    Result<Object> quarterSummary(Map<String, Object> params);

    /**
     * 按年度汇总统计
     * 
     * @param params 查询参数（startYear, endYear）
     * @return 年度维度统计数据
     */
    Result<Object> yearSummary(Map<String, Object> params);

    Result<Object> resourcePoolSummary(Map<String, Object> params);

    void exportResourcePoolSummary(Map<String, Object> params, HttpServletResponse response);
}