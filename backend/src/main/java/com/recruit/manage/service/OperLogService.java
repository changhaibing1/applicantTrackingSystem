package com.recruit.manage.service;

import com.recruit.manage.common.Result;

import java.util.Map;

/**
 * 操作日志服务接口
 * 对应API文档模块10，提供日志查询、导出和归档功能
 * 
 * 核心功能：
 * 1. 查询当期日志列表
 * 2. 查询归档日志列表
 * 3. 查询单条日志详情
 * 4. 导出当期日志Excel
 * 5. 导出归档日志Excel
 * 6. 执行日志归档（定时任务调用）
 */
public interface OperLogService {

    /**
     * 查询当期日志列表
     * 
     * @param params 查询参数（page, size, operUsername, operModule, operType, operResult, startTime, endTime）
     * @return 日志列表
     */
    Result<Object> queryCurrentLogs(Map<String, Object> params);

    /**
     * 查询归档日志列表
     * 
     * @param params 查询参数（page, size, operUsername, operModule, operType, operResult, startTime, endTime）
     * @return 归档日志列表
     */
    Result<Object> queryArchiveLogs(Map<String, Object> params);

    /**
     * 查询单条日志详情
     * 
     * @param logId 日志ID
     * @return 日志详情
     */
    Result<Object> getLogById(Long logId);

    /**
     * 导出当期日志Excel
     * 
     * @param params 查询参数（operUsername, operModule, operType, operResult, startTime, endTime）
     * @return Excel文件字节数组
     */
    byte[] exportCurrentLogs(Map<String, Object> params);

    /**
     * 导出归档日志Excel
     * 
     * @param params 查询参数（operUsername, operModule, operType, operResult, startTime, endTime）
     * @return Excel文件字节数组
     */
    byte[] exportArchiveLogs(Map<String, Object> params);

    /**
     * 执行日志归档
     * 
     * 将满1年的日志迁移至归档表，并删除原表数据
     * 
     * @return 归档的日志数量
     */
    int executeArchive();
}