package com.recruit.manage.service;

import com.recruit.manage.common.Result;
import com.recruit.manage.entity.RecruitData;

import java.util.List;
import java.util.Map;

/**
 * 甲方管理员全局数据维护服务接口
 * 对应API文档模块13，提供超级管理员对招聘数据的全局维护能力
 * 
 * 核心功能：
 * 1. 全局修改填报数据 - 可修改任意供应商的已提交数据
 * 2. 删除填报数据 - 删除指定的填报数据
 * 3. 批量修正数据 - 批量修改多条填报数据
 * 
 * 特性：
 * - 仅超级管理员可访问
 * - 绕过行级数据隔离，可操作所有供应商数据
 * - 所有操作完整记录操作日志，留存变更前后数据
 * - 修改前执行数值校验：简历投递量 ≥ 企划初筛通过量 ≥ 用人复筛通过量 ≥ 面试通过人数 ≥ 实际入场人数
 */
public interface AdminRecruitService {

    /**
     * 全局修改填报数据
     * 
     * 超级管理员可修改任意供应商的已提交数据，绕过行级隔离
     * 修改前执行数值校验，修改后记录完整操作日志
     * 
     * @param dataId 数据ID
     * @param data 修改的数据
     * @return 修改结果
     */
    Result<Object> updateRecruitData(Long dataId, RecruitData data);

    /**
     * 删除填报数据
     * 
     * 超级管理员可删除任意供应商的填报数据，绕过行级隔离
     * 删除前记录完整操作日志，留存被删除的数据
     * 
     * @param dataId 数据ID
     * @return 删除结果
     */
    Result<Object> deleteRecruitData(Long dataId);

    /**
     * 批量修正数据
     * 
     * 超级管理员可批量修改多条填报数据，绕过行级隔离
     * 每条数据修改前执行数值校验，所有修改记录完整操作日志
     * 
     * @param batchData 批量修改数据（包含dataId和要修改的字段）
     * @return 批量修改结果（成功数量、失败数量、失败详情）
     */
    Result<Object> batchUpdateRecruitData(List<Map<String, Object>> batchData);

    /**
     * 新增招聘数据（超级管理员专用）
     * 
     * 绕过行级隔离，可新增任意供应商的招聘数据
     * 
     * @param data 招聘数据
     * @return 新增结果（包含dataId）
     */
    Result<Object> createRecruitData(RecruitData data);

    /**
     * 查询所有填报数据（超级管理员专用）
     * 
     * 绕过行级隔离，返回所有供应商的招聘数据
     * 
     * @param params 查询参数（page, size, supplierId, jobId, startTime, endTime）
     * @return 数据列表
     */
    Result<Object> queryAllRecruitData(Map<String, Object> params);
}