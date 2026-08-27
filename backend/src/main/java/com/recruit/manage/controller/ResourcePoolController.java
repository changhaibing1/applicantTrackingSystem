package com.recruit.manage.controller;

import com.recruit.manage.annotation.RequirePermission;
import com.recruit.manage.common.Result;
import com.recruit.manage.entity.JobInfo;
import com.recruit.manage.entity.ResourcePool;
import com.recruit.manage.service.ResourcePoolService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

/**
 * 资源池与岗位基础信息管理控制器
 * 
 * 对应API文档模块3，提供资源池分类和岗位信息的完整管理接口：
 * 
 * 资源池管理：
 * 1. 获取资源池列表 - GET /api/resourcePool/list
 * 2. 获取资源池详情 - GET /api/resourcePool/{id}
 * 3. 新增资源池 - POST /api/resourcePool/add
 * 4. 修改资源池 - PUT /api/resourcePool/update
 * 5. 删除资源池 - DELETE /api/resourcePool/{id}
 * 
 * 岗位管理：
 * 6. 获取岗位列表 - GET /api/job/list
 * 7. 获取岗位详情 - GET /api/job/{id}
 * 8. 新增岗位 - POST /api/job/add
 * 9. 修改岗位 - PUT /api/job/update
 * 10. 删除岗位 - DELETE /api/job/{id}
 * 11. 批量编辑岗位 - POST /api/job/batchEdit
 * 12. 批量导入岗位 - POST /api/job/batchImport
 * 
 * 权限控制：
 * - 甲方管理员（ADMIN/SUPER_ADMIN）：可执行所有操作
 * - 供应商（SUPPLIER）：仅可查询岗位列表（/api/job/list）
 * 
 * @author recruit
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api")
public class ResourcePoolController {

    private final ResourcePoolService resourcePoolService;

    public ResourcePoolController(ResourcePoolService resourcePoolService) {
        this.resourcePoolService = resourcePoolService;
    }

    /**
     * 获取资源池列表
     * 
     * @return 资源池列表
     */
    @RequirePermission("pool:list")
    @GetMapping("/resourcePool/list")
    public Result<Object> getResourcePoolList() {
        return resourcePoolService.getResourcePoolList();
    }

    /**
     * 获取资源池详情
     * 
     * @param id 资源池ID
     * @return 资源池详情
     */
    @RequirePermission("pool:detail")
    @GetMapping("/resourcePool/{id}")
    public Result<Object> getResourcePoolById(@PathVariable Long id) {
        return resourcePoolService.getResourcePoolById(id);
    }

    /**
     * 新增资源池
     * 
     * @param resourcePool 资源池信息（包含poolName, poolCode, sort）
     * @return 操作结果
     */
    @RequirePermission("pool:add")
    @PostMapping("/resourcePool/add")
    public Result<Object> addResourcePool(@RequestBody ResourcePool resourcePool) {
        return resourcePoolService.addResourcePool(resourcePool);
    }

    /**
     * 修改资源池
     * 
     * @param resourcePool 资源池信息（必须包含resourcePoolId）
     * @return 操作结果
     */
    @RequirePermission("pool:update")
    @PutMapping("/resourcePool/update")
    public Result<Object> updateResourcePool(@RequestBody ResourcePool resourcePool) {
        return resourcePoolService.updateResourcePool(resourcePool);
    }

    /**
     * 删除资源池
     * 
     * @param id 资源池ID
     * @return 操作结果
     */
    @RequirePermission("pool:delete")
    @DeleteMapping("/resourcePool/{id}")
    public Result<Object> deleteResourcePool(@PathVariable Long id) {
        return resourcePoolService.deleteResourcePool(id);
    }

    /**
     * 获取岗位列表
     * 
     * 支持按资源池、是否信创、发布时间、岗位编码筛选。
     * 供应商仅可查询此接口。
     * 
     * @param params 查询参数（pageNum, pageSize, resourcePoolId, isXinchuang, publishTimeStart, publishTimeEnd, jobCode）
     * @return 岗位列表
     */
    @RequirePermission("job:list")
    @GetMapping("/job/list")
    public Result<Object> getJobList(@RequestParam Map<String, Object> params) {
        return resourcePoolService.getJobList(params);
    }

    /**
     * 获取岗位详情
     * 
     * @param id 岗位ID
     * @return 岗位详情
     */
    @RequirePermission("job:detail")
    @GetMapping("/job/{id}")
    public Result<Object> getJobById(@PathVariable Long id) {
        return resourcePoolService.getJobById(id);
    }

    /**
     * 新增岗位
     * 
     * @param jobInfo 岗位信息（包含resourcePoolId, jobCode, jobName, isXinchuang, publishTime, remark）
     * @return 操作结果
     */
    @RequirePermission("job:add")
    @PostMapping("/job/add")
    public Result<Object> addJob(@RequestBody JobInfo jobInfo) {
        return resourcePoolService.addJob(jobInfo);
    }

    /**
     * 修改岗位
     * 
     * @param jobInfo 岗位信息（必须包含jobId）
     * @return 操作结果
     */
    @RequirePermission("job:update")
    @PutMapping("/job/update")
    public Result<Object> updateJob(@RequestBody JobInfo jobInfo) {
        return resourcePoolService.updateJob(jobInfo);
    }

    /**
     * 删除岗位
     * 
     * @param id 岗位ID
     * @return 操作结果
     */
    @RequirePermission("job:delete")
    @DeleteMapping("/job/{id}")
    public Result<Object> deleteJob(@PathVariable Long id) {
        return resourcePoolService.deleteJob(id);
    }

    /**
     * 批量编辑岗位
     * 
     * 支持批量修改多个岗位的信息。
     * 
     * @param jobList 岗位列表（每个岗位必须包含jobId）
     * @return 操作结果
     */
    @RequirePermission("job:batchEdit")
    @PostMapping("/job/batchEdit")
    public Result<Object> batchEditJob(@RequestBody List<JobInfo> jobList) {
        return resourcePoolService.batchEditJob(jobList);
    }

    /**
     * 批量导入岗位
     * 
     * 支持Excel导入，校验岗位编码唯一性。
     * Excel格式要求（第一行为表头）：
     * 列1: resourcePoolId（资源池ID）
     * 列2: jobCode（岗位编码，必填）
     * 列3: jobName（岗位名称，必填）
     * 列4: isXinchuang（是否信创：0否 1是）
     * 列5: publishTime（发布时间，格式：yyyy-MM-dd HH:mm:ss）
     * 列6: remark（备注）
     * 
     * @param file Excel文件
     * @return 导入结果（包含成功数、失败数、失败原因）
     */
    @RequirePermission("job:batchImport")
    @PostMapping("/job/batchImport")
    public Result<Object> batchImportJob(@RequestParam("file") MultipartFile file) {
        return resourcePoolService.batchImportJob(file);
    }

    /**
     * 下载岗位导入模板
     * 
     * 模板格式（第一行为表头）：
     * 列1: 岗位编码（必填）
     * 列2: 资源池（必填，填写资源池名称）
     * 列3: 信创标识（仅可填是/否）
     * 列4: 发布日期（格式：yyyy-MM-dd）
     * 列5: 备注
     * 
     * @return Excel模板文件
     */
    @RequirePermission("job:batchImport")
    @GetMapping("/job/downloadTemplate")
    public void downloadJobImportTemplate(HttpServletResponse response) {
        try {
            Result<Object> result = resourcePoolService.downloadJobImportTemplate();
            byte[] templateData = (byte[]) ((Map<?, ?>) result.getData()).get("template");
            
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=岗位导入模板.xlsx");
            response.getOutputStream().write(templateData);
            response.getOutputStream().flush();
        } catch (Exception e) {
            throw new RuntimeException("下载模板失败", e);
        }
    }
}