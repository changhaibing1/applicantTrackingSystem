package com.recruit.manage.controller;

import com.recruit.manage.annotation.RequirePermission;
import com.recruit.manage.common.Result;
import com.recruit.manage.entity.RecruitData;
import com.recruit.manage.service.AdminRecruitService;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 甲方管理员全局数据维护控制器
 * 对应API文档模块13，提供超级管理员对招聘数据的全局维护能力
 * 
 * 接口列表：
 * 1. PUT /api/admin/recruit/{dataId} - 全局修改填报数据（仅超级管理员）
 * 2. DELETE /api/admin/recruit/{dataId} - 删除填报数据（仅超级管理员）
 * 3. PUT /api/admin/recruit/batch - 批量修正数据（仅超级管理员）
 * 4. GET /api/admin/recruit/list - 查询所有填报数据（仅超级管理员）
 * 
 * 特性：
 * - 仅超级管理员可访问
 * - 绕过行级数据隔离，可操作所有供应商数据
 * - 所有操作完整记录操作日志，留存变更前后数据
 * - 修改前执行数值校验：简历投递量 ≥ 企划初筛通过量 ≥ 用人复筛通过量 ≥ 面试通过人数 ≥ 实际入场人数
 * - 已归档数据不允许修改或删除
 */
@RestController
@RequestMapping("/api/admin/recruit")
public class AdminRecruitController {

    private final AdminRecruitService adminRecruitService;

    public AdminRecruitController(AdminRecruitService adminRecruitService) {
        this.adminRecruitService = adminRecruitService;
    }

    /**
     * 全局修改填报数据
     * 
     * 超级管理员可修改任意供应商的已提交数据，绕过行级隔离
     * 修改前执行数值校验，修改后记录完整操作日志
     * 
     * 参数说明：
     * - supplierId: 供应商ID（可选）
     * - jobId: 岗位ID（可选）
     * - contractId: 合同ID（可选）
     * - sendCvNum: 简历投递量（可选）
     * - planPassNum: 企划初筛通过量（可选）
     * - deptPassNum: 用人复筛通过量（可选）
     * - interviewDay: 平均耗时(天)（可选）
     * - interviewPassNum: 面试通过人数（可选）
     * - entryNum: 实际入场人数（可选）
     * - remark: 备注说明（可选）
     * 
     * @param dataId 数据ID
     * @param data 修改的数据
     * @return 修改结果
     */
    @RequirePermission("admin:recruit:update")
    @PutMapping("/{dataId}")
    public Result<Object> updateRecruitData(@PathVariable Long dataId, @RequestBody RecruitData data) {
        return adminRecruitService.updateRecruitData(dataId, data);
    }

    /**
     * 删除填报数据
     * 
     * 超级管理员可删除任意供应商的填报数据，绕过行级隔离
     * 删除前记录完整操作日志，留存被删除的数据
     * 
     * @param dataId 数据ID
     * @return 删除结果
     */
    @RequirePermission("admin:recruit:delete")
    @DeleteMapping("/{dataId}")
    public Result<Object> deleteRecruitData(@PathVariable Long dataId) {
        return adminRecruitService.deleteRecruitData(dataId);
    }

    /**
     * 批量修正数据
     * 
     * 超级管理员可批量修改多条填报数据，绕过行级隔离
     * 每条数据修改前执行数值校验，所有修改记录完整操作日志
     * 
     * 请求体格式：
     * [
     *   {"dataId": 1, "sendCvNum": 100, "planPassNum": 50, ...},
     *   {"dataId": 2, "entryNum": 20, "remark": "修正"}
     * ]
     * 
     * 支持修改的字段：sendCvNum, planPassNum, deptPassNum, interviewDay, interviewPassNum, entryNum, remark
     * 
     * @param batchData 批量修改数据
     * @return 批量修改结果（总数、成功数、失败数、失败详情）
     */
    @RequirePermission("admin:recruit:batchEdit")
    @PutMapping("/batch")
    public Result<Object> batchUpdateRecruitData(@RequestBody List<Map<String, Object>> batchData) {
        return adminRecruitService.batchUpdateRecruitData(batchData);
    }

    /**
     * 批量修正（简化版）
     * 
     * 将选中的多条数据的指定字段统一修正为相同的值
     * 
     * 请求体格式：
     * {
     *   "ids": [1, 2, 3],
     *   "field": "sendCvNum",
     *   "value": 100
     * }
     * 
     * 支持修改的字段：sendCvNum, planPassNum, deptPassNum, interviewDay, interviewPassNum, entryNum
     * 
     * @param params 批量修正参数（ids: 数据ID列表, field: 字段名, value: 修正值）
     * @return 批量修改结果（总数、成功数、失败数、失败详情）
     */
    @RequirePermission("admin:recruit:batchEdit")
    @PutMapping("/batch-correct")
    public Result<Object> batchCorrect(@RequestBody Map<String, Object> params) {
        List<?> idList = (List<?>) params.get("ids");
        String field = (String) params.get("field");
        Object value = params.get("value");

        if (idList == null || idList.isEmpty()) {
            return Result.fail("请选择要修正的数据");
        }
        if (field == null || field.trim().isEmpty()) {
            return Result.fail("请选择要修正的字段");
        }

        List<Map<String, Object>> batchData = new ArrayList<>();
        for (Object idObj : idList) {
            Long dataId;
            if (idObj instanceof Long) {
                dataId = (Long) idObj;
            } else if (idObj instanceof Integer) {
                dataId = ((Integer) idObj).longValue();
            } else {
                dataId = Long.parseLong(idObj.toString());
            }

            Map<String, Object> item = new HashMap<>();
            item.put("dataId", dataId);
            item.put(field, value);
            batchData.add(item);
        }

        return adminRecruitService.batchUpdateRecruitData(batchData);
    }

    /**
     * 新增招聘数据（超级管理员专用）
     * 
     * 绕过行级隔离，可新增任意供应商的招聘数据
     * 
     * @param data 招聘数据
     * @return 新增结果（包含dataId）
     */
    @RequirePermission("admin:recruit:update")
    @PostMapping("/")
    public Result<Object> createRecruitData(@RequestBody RecruitData data) {
        return adminRecruitService.createRecruitData(data);
    }

    /**
     * 查询所有填报数据（超级管理员专用）
     * 
     * 绕过行级隔离，返回所有供应商的招聘数据
     * 
     * 支持筛选条件：
     * - supplierId: 供应商ID（可选）
     * - jobId: 岗位ID（可选）
     * - startTime: 开始时间（可选）
     * - endTime: 结束时间（可选）
     * 
     * @param params 查询参数（page, size, 筛选条件）
     * @return 数据列表
     */
    @RequirePermission("admin:recruit:list")
    @GetMapping("/list")
    public Result<Object> queryAllRecruitData(@RequestParam Map<String, Object> params) {
        return adminRecruitService.queryAllRecruitData(params);
    }
}