package com.recruit.manage.service;

import com.recruit.manage.common.Result;

import java.util.Map;

/**
 * 招聘数据归档服务接口
 * 对应API文档模块11，提供招聘数据归档和归档数据查询功能
 * 
 * 核心功能：
 * 1. 执行招聘数据归档（支持按月/年度）
 * 2. 查询归档数据列表
 * 3. 查询归档数据详情
 * 4. 归档操作自动写入操作日志
 */
public interface ArchiveService {

    /**
     * 执行招聘数据归档
     * 
     * 归档逻辑：
     * 1. 查询指定周期内未归档的招聘数据
     * 2. 批量迁移至archive_recruit_data归档表
     * 3. 标记当期表数据为已归档(archive_tag=1)
     * 4. 归档操作写入操作日志
     * 
     * 支持归档周期：
     * - monthly: 按月归档，归档指定月份的数据
     * - yearly: 按年归档，归档指定年份的数据
     * 
     * @param params 参数（periodType: monthly/yearly, year: 年份, month: 月份）
     * @return 归档结果（归档数量）
     */
    Result<Object> executeRecruitArchive(Map<String, Object> params);

    /**
     * 查询归档招聘数据列表
     * 
     * 支持筛选条件：
     * - supplierId: 供应商ID
     * - jobId: 岗位ID
     * - startTime: 开始时间
     * - endTime: 结束时间
     * 
     * @param params 查询参数（page, size, 筛选条件）
     * @return 归档数据列表
     */
    Result<Object> queryArchiveRecruitData(Map<String, Object> params);

    /**
     * 查询归档数据详情
     * 
     * @param dataId 数据ID
     * @return 归档数据详情
     */
    Result<Object> getArchiveRecruitData(Long dataId);

    /**
     * 获取归档统计信息
     * 
     * @return 归档统计（总归档数、各供应商归档数等）
     */
    Result<Object> getArchiveStats();
}