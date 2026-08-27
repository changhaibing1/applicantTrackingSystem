package com.recruit.manage.service;

import com.recruit.manage.common.Result;
import com.recruit.manage.entity.JobInfo;
import com.recruit.manage.entity.ResourcePool;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * 资源池与岗位基础信息管理服务接口
 * 对应API文档模块3，提供资源池分类和岗位信息的完整管理功能
 * 
 * 权限控制：
 * - 甲方管理员（ADMIN/SUPER_ADMIN）：可执行所有操作
 * - 供应商（SUPPLIER）：仅可查询岗位列表，不可编辑
 */
public interface ResourcePoolService {

    /**
     * 获取资源池列表
     * 
     * @return 资源池列表
     */
    Result<Object> getResourcePoolList();

    /**
     * 获取资源池详情
     * 
     * @param resourcePoolId 资源池ID
     * @return 资源池详情
     */
    Result<Object> getResourcePoolById(Long resourcePoolId);

    /**
     * 新增资源池
     * 
     * @param resourcePool 资源池信息
     * @return 操作结果
     */
    Result<Object> addResourcePool(ResourcePool resourcePool);

    /**
     * 修改资源池
     * 
     * @param resourcePool 资源池信息
     * @return 操作结果
     */
    Result<Object> updateResourcePool(ResourcePool resourcePool);

    /**
     * 删除资源池
     * 
     * @param resourcePoolId 资源池ID
     * @return 操作结果
     */
    Result<Object> deleteResourcePool(Long resourcePoolId);

    /**
     * 获取岗位列表
     * 支持按资源池、是否信创、发布时间、岗位编码筛选
     * 
     * @param params 查询参数（pageNum, pageSize, resourcePoolId, isXinchuang, publishTimeStart, publishTimeEnd, jobCode）
     * @return 岗位列表
     */
    Result<Object> getJobList(Map<String, Object> params);

    /**
     * 获取岗位详情
     * 
     * @param jobId 岗位ID
     * @return 岗位详情
     */
    Result<Object> getJobById(Long jobId);

    /**
     * 新增岗位
     * 
     * @param jobInfo 岗位信息
     * @return 操作结果
     */
    Result<Object> addJob(JobInfo jobInfo);

    /**
     * 修改岗位
     * 
     * @param jobInfo 岗位信息
     * @return 操作结果
     */
    Result<Object> updateJob(JobInfo jobInfo);

    /**
     * 删除岗位
     * 
     * @param jobId 岗位ID
     * @return 操作结果
     */
    Result<Object> deleteJob(Long jobId);

    /**
     * 批量编辑岗位
     * 
     * @param jobList 岗位列表
     * @return 操作结果
     */
    Result<Object> batchEditJob(List<JobInfo> jobList);

    /**
     * 批量导入岗位
     * 支持Excel导入，校验岗位编码唯一性
     * 
     * @param file Excel文件
     * @return 导入结果
     */
    Result<Object> batchImportJob(MultipartFile file);

    /**
     * 下载岗位导入模板
     * 
     * @return Excel模板文件
     */
    Result<Object> downloadJobImportTemplate();
}