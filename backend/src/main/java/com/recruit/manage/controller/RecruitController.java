package com.recruit.manage.controller;

import com.recruit.manage.annotation.RequirePermission;
import com.recruit.manage.common.Result;
import com.recruit.manage.entity.RecruitData;
import com.recruit.manage.entity.RecruitDraft;
import com.recruit.manage.service.RecruitService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 招聘数据填报与草稿管理控制器
 * 
 * 对应API文档模块5、6，提供招聘数据的草稿管理和正式提交功能：
 * 
 * 草稿管理：
 * 1. 保存草稿 - POST /api/recruit/draft/save
 * 2. 按岗位查询草稿 - GET /api/recruit/draft/getByJob
 * 3. 删除草稿 - DELETE /api/recruit/draft/delete
 * 
 * 正式提交：
 * 4. 提交招聘数据 - POST /api/recruit/submit
 * 
 * 数据查询：
 * 5. 查询当期数据列表 - GET /api/recruit/list
 * 6. 查询数据详情 - GET /api/recruit/detail
 * 
 * 快捷筛选：
 * 7. 近30天数据 - GET /api/recruit/quickFilter/last30Days
 * 8. 未入场岗位 - GET /api/recruit/quickFilter/noEntry
 * 9. 信创岗位 - GET /api/recruit/quickFilter/xinchuang
 * 
 * 业务规则：
 * 1. 同一供应商同一岗位仅一条草稿
 * 2. 提交前强制数值校验：简历投递量 ≥ 企划初筛通过量 ≥ 用人复筛通过量 ≥ 面试通过人数 ≥ 实际入场人数
 * 3. 提交后数据写入recruit_data表，供应商不可修改删除（通过重提交实现更新）
 * 4. 自动应用行级隔离，供应商仅能查询自身数据
 * 5. 支持同一岗位多家供应商分别填报
 * 
 * @author recruit
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/recruit")
public class RecruitController {

    private final RecruitService recruitService;

    public RecruitController(RecruitService recruitService) {
        this.recruitService = recruitService;
    }

    /**
     * 保存草稿
     * 
     * 同一供应商同一岗位仅一条草稿，已存在则更新，不存在则新增
     * 
     * @param draft 草稿数据（必须包含jobId）
     * @return 操作结果
     */
    @RequirePermission("draft:save")
    @PostMapping("/draft/save")
    public Result<Object> saveDraft(@RequestBody RecruitDraft draft) {
        return recruitService.saveDraft(draft);
    }

    /**
     * 按岗位查询草稿
     * 
     * 获取当前供应商指定岗位的草稿数据
     * 
     * @param jobId 岗位ID
     * @return 草稿数据
     */
    @RequirePermission("draft:getByJob")
    @GetMapping("/draft/getByJob")
    public Result<Object> getDraftByJob(@RequestParam Long jobId) {
        return recruitService.getDraftByJob(jobId);
    }

    /**
     * 删除草稿
     * 
     * 删除指定ID的草稿
     * 
     * @param draftId 草稿ID
     * @return 操作结果
     */
    @RequirePermission("draft:delete")
    @DeleteMapping("/draft/delete")
    public Result<Object> deleteDraft(@RequestParam Long draftId) {
        return recruitService.deleteDraft(draftId);
    }

    /**
     * 正式提交招聘数据
     * 
     * 提交前强制数值校验：简历投递量 ≥ 企划初筛通过量 ≥ 用人复筛通过量 ≥ 面试通过人数 ≥ 实际入场人数
     * 校验通过后写入recruit_data表并删除对应草稿
     * 
     * @param data 招聘数据（必须包含jobId）
     * @return 提交结果（包含dataId）
     */
    @RequirePermission("recruit:submit")
    @PostMapping("/submit")
    public Result<Object> submit(@RequestBody RecruitData data) {
        return recruitService.submit(data);
    }

    /**
     * 查询当期数据列表
     * 
     * 自动应用行级隔离，供应商仅能查询自身数据
     * 
     * @param params 查询参数（pageNum, pageSize, jobCode, poolId, isXinchuang, contractId, startDate, endDate）
     * @return 数据列表
     */
    @RequirePermission("recruit:list")
    @GetMapping("/list")
    public Result<Object> list(@RequestParam Map<String, Object> params) {
        return recruitService.list(params);
    }

    /**
     * 查询数据详情
     * 
     * 自动应用行级隔离，供应商仅能查询自身数据
     * 
     * @param dataId 数据ID
     * @return 数据详情
     */
    @RequirePermission("recruit:detail")
    @GetMapping("/detail")
    public Result<Object> detail(@RequestParam Long dataId) {
        return recruitService.detail(dataId);
    }

    /**
     * 快捷筛选：近30天数据
     * 
     * 查询近30天内提交的招聘数据，自动应用行级隔离
     * 
     * @return 近30天数据列表
     */
    @RequirePermission("recruit:quickFilter")
    @GetMapping("/quickFilter/last30Days")
    public Result<Object> quickFilterLast30Days() {
        return recruitService.quickFilterLast30Days();
    }

    /**
     * 快捷筛选：未入场岗位
     * 
     * 查询实际入场人数为0的岗位数据，自动应用行级隔离
     * 
     * @return 未入场岗位数据列表
     */
    @RequirePermission("recruit:quickFilter")
    @GetMapping("/quickFilter/noEntry")
    public Result<Object> quickFilterNoEntry() {
        return recruitService.quickFilterNoEntry();
    }

    /**
     * 快捷筛选：信创岗位
     * 
     * 查询信创岗位的招聘数据，自动应用行级隔离
     * 
     * @return 信创岗位数据列表
     */
    @RequirePermission("recruit:quickFilter")
    @GetMapping("/quickFilter/xinchuang")
    public Result<Object> quickFilterXinchuang() {
        return recruitService.quickFilterXinchuang();
    }
}