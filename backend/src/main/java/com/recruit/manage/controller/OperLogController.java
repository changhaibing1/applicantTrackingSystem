package com.recruit.manage.controller;

import com.recruit.manage.annotation.RequirePermission;
import com.recruit.manage.common.Result;
import com.recruit.manage.service.OperLogService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * 操作日志控制器
 * 对应API文档模块10，提供日志查询和导出接口
 * 
 * 接口列表：
 * 1. GET /api/log/current - 查询当期日志列表（支持筛选）
 * 2. GET /api/log/archive - 查询归档日志列表（支持筛选）
 * 3. GET /api/log/current/export - 导出当期日志Excel
 * 4. GET /api/log/archive/export - 导出归档日志Excel
 * 5. POST /api/log/archive/execute - 手动触发日志归档（用于测试）
 * 
 * 归档日志仅可查询导出，不可删除修改
 */
@RestController
@RequestMapping("/api/log")
public class OperLogController {

    private final OperLogService operLogService;

    public OperLogController(OperLogService operLogService) {
        this.operLogService = operLogService;
    }

    /**
     * 查询当期日志列表
     * 
     * 支持筛选条件：
     * - operUserId: 操作人ID
     * - operUsername: 操作人账号（模糊匹配）
     * - operModule: 操作模块
     * - operType: 操作类型（登录/新增/修改/删除/查询/导入/导出）
     * - operResult: 操作结果（成功/失败）
     * - startTime: 开始时间
     * - endTime: 结束时间
     * 
     * @param params 查询参数
     * @return 日志列表
     */
    @RequirePermission("log:current:list")
    @GetMapping("/current")
    public Result<Object> queryCurrentLogs(@RequestParam Map<String, Object> params) {
        return operLogService.queryCurrentLogs(params);
    }

    /**
     * 查询单条日志详情
     * 
     * 根据日志主键ID查询完整日志信息，包括请求参数、响应数据、异常信息等
     * 
     * @param logId 日志ID
     * @return 日志详情
     */
    @RequirePermission("log:detail")
    @GetMapping("/{logId}")
    public Result<Object> getLogDetail(@PathVariable Long logId) {
        return operLogService.getLogById(logId);
    }

    /**
     * 查询归档日志列表
     * 
     * 支持筛选条件：
     * - operUserId: 操作人ID
     * - operUsername: 操作人账号（模糊匹配）
     * - operType: 操作类型（登录/新增/修改/删除/查询/导入/导出）
     * - startTime: 开始时间
     * - endTime: 结束时间
     * 
     * @param params 查询参数
     * @return 归档日志列表
     */
    @RequirePermission("log:archive:list")
    @GetMapping("/archive")
    public Result<Object> queryArchiveLogs(@RequestParam Map<String, Object> params) {
        return operLogService.queryArchiveLogs(params);
    }

    /**
     * 导出当期日志Excel
     * 
     * @param params 查询参数（同查询接口）
     * @return Excel文件
     */
    @RequirePermission("log:current:export")
    @GetMapping("/current/export")
    public ResponseEntity<byte[]> exportCurrentLogs(@RequestParam Map<String, Object> params) {
        byte[] data = operLogService.exportCurrentLogs(params);
        String filename = generateFilename("操作日志");
        return buildExcelResponse(data, filename);
    }

    /**
     * 导出归档日志Excel
     * 
     * @param params 查询参数（同查询接口）
     * @return Excel文件
     */
    @RequirePermission("log:archive:export")
    @GetMapping("/archive/export")
    public ResponseEntity<byte[]> exportArchiveLogs(@RequestParam Map<String, Object> params) {
        byte[] data = operLogService.exportArchiveLogs(params);
        String filename = generateFilename("归档日志");
        return buildExcelResponse(data, filename);
    }

    /**
     * 手动触发日志归档（用于测试）
     * 
     * 将满1年的日志迁移至归档表
     * 
     * @return 归档结果
     */
    @RequirePermission("log:archive:execute")
    @PostMapping("/archive/execute")
    public Result<Object> executeArchive() {
        int count = operLogService.executeArchive();
        return Result.success("成功归档 " + count + " 条日志");
    }

    /**
     * 生成导出文件名
     */
    private String generateFilename(String prefix) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        return prefix + "_" + timestamp + ".xlsx";
    }

    /**
     * 构建Excel文件响应
     */
    private ResponseEntity<byte[]> buildExcelResponse(byte[] data, String filename) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        
        String encodedFilename = URLEncoder.encode(filename, StandardCharsets.UTF_8).replace("+", "%20");
        headers.setContentDispositionFormData("attachment", encodedFilename);
        headers.add(HttpHeaders.CONTENT_DISPOSITION, 
                "attachment; filename=\"" + encodedFilename + "\"; filename*=UTF-8''" + encodedFilename);
        
        return new ResponseEntity<>(data, headers, HttpStatus.OK);
    }
}