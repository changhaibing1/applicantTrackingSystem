package com.recruit.manage.controller;

import com.recruit.manage.annotation.RequirePermission;
import com.recruit.manage.common.Result;
import com.recruit.manage.service.ArchiveService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 招聘数据归档控制器
 * 对应API文档模块11，提供招聘数据归档和归档数据查询接口
 * 
 * 接口列表：
 * 1. POST /api/archive/recruit - 执行招聘数据归档（超级管理员）
 * 2. GET /api/archive/recruit/list - 查询归档招聘数据列表（与当期数据分离）
 * 3. GET /api/archive/recruit/{dataId} - 查询归档数据详情
 * 4. GET /api/archive/recruit/stats - 获取归档统计信息
 * 
 * 归档规则：
 * - 支持按月/年度归档
 * - 归档数据迁移至archive_recruit_data表
 * - 当期表数据标记为已归档(archive_tag=1)
 * - 归档数据仅可查询，不可修改删除
 * - 归档操作写入操作日志
 */
@RestController
@RequestMapping("/api/archive")
public class ArchiveController {

    private final ArchiveService archiveService;

    public ArchiveController(ArchiveService archiveService) {
        this.archiveService = archiveService;
    }

    /**
     * 执行招聘数据归档
     * 
     * 仅超级管理员可访问
     * 
     * 参数说明：
     * - periodType: 归档类型，monthly(按月)/yearly(按年)，默认monthly
     * - year: 年份，默认当前年份
     * - month: 月份（按月归档时必填），默认当前月份
     * 
     * 归档逻辑：
     * 1. 查询指定周期内未归档的招聘数据
     * 2. 批量迁移至archive_recruit_data归档表
     * 3. 标记当期表数据为已归档(archive_tag=1)
     * 4. 归档操作写入操作日志
     * 
     * @param params 归档参数
     * @return 归档结果
     */
    @RequirePermission("archive:recruit:execute")
    @PostMapping("/recruit")
    public Result<Object> executeRecruitArchive(@RequestBody Map<String, Object> params) {
        return archiveService.executeRecruitArchive(params);
    }

    /**
     * 查询归档招聘数据列表
     * 
     * 归档数据与当期数据分离，独立查询
     * 
     * 支持筛选条件：
     * - supplierId: 供应商ID
     * - jobId: 岗位ID
     * - startTime: 开始时间（格式：yyyy-MM-dd HH:mm:ss）
     * - endTime: 结束时间（格式：yyyy-MM-dd HH:mm:ss）
     * 
     * @param params 查询参数（page, size, 筛选条件）
     * @return 归档数据列表
     */
    @RequirePermission("archive:recruit:list")
    @GetMapping("/recruit/list")
    public Result<Object> queryArchiveRecruitData(@RequestParam Map<String, Object> params) {
        return archiveService.queryArchiveRecruitData(params);
    }

    /**
     * 查询归档数据详情
     * 
     * @param dataId 数据ID
     * @return 归档数据详情
     */
    @RequirePermission("archive:recruit:view")
    @GetMapping("/recruit/{dataId}")
    public Result<Object> getArchiveRecruitData(@PathVariable Long dataId) {
        return archiveService.getArchiveRecruitData(dataId);
    }

    /**
     * 获取归档统计信息
     * 
     * @return 归档统计（总归档数、本月归档数等）
     */
    @RequirePermission("archive:recruit:stats")
    @GetMapping("/recruit/stats")
    public Result<Object> getArchiveStats() {
        return archiveService.getArchiveStats();
    }
}