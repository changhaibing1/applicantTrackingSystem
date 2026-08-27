package com.recruit.manage.controller;

import com.recruit.manage.annotation.RequirePermission;
import com.recruit.manage.common.Result;
import com.recruit.manage.service.ExcelService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.Map;

/**
 * Excel导入导出控制器
 * 对应API文档模块8，提供招聘数据的批量导入、报表导出、模板管理功能
 * 
 * 接口列表：
 * 1. POST /api/excel/import - 批量导入招聘数据
 * 2. GET /api/excel/errorLog/download - 下载导入错误日志
 * 3. GET /api/excel/export/detail - 导出明细报表
 * 4. GET /api/excel/export/summary - 导出汇总报表
 * 5. GET /api/excel/template/download - 下载导入模板
 * 6. POST /api/excel/template/save - 保存模板配置（超级管理员）
 * 7. GET /api/excel/template/list - 获取模板配置列表
 * 8. GET /api/excel/template/detail - 获取模板配置详情
 * 9. DELETE /api/excel/template/delete - 删除模板配置（超级管理员）
 * 
 * 业务规则：
 * 1. 导入逐行校验：字段格式、数值逻辑、岗位编码合法性
 * 2. 校验失败生成错误日志，标注行号与错误原因
 * 3. 导出数据自动应用行级隔离，供应商仅导出自身数据
 * 4. 超级管理员可自定义导入导出模板表头
 */
@RestController
@RequestMapping("/api/excel")
public class ExcelController {

    private final ExcelService excelService;

    public ExcelController(ExcelService excelService) {
        this.excelService = excelService;
    }

    /**
     * 批量导入招聘数据
     * 
     * 支持Excel文件上传，逐行校验数据：
     * - 字段格式校验：数值字段必须为非负整数
     * - 数值逻辑校验：简历投递量 >= 企划初筛通过量 >= 用人复筛通过量 >= 面试通过人数 >= 实际入场人数
     * - 岗位编码合法性：必须存在于job_info表中
     * 
     * 校验失败生成错误日志，校验成功数据批量入库
     * 
     * @param file Excel文件
     * @return 导入结果（包含成功数量、失败数量、错误日志下载路径）
     */
    @RequirePermission("recruit:batchImport")
    @PostMapping("/import")
    public Result<Object> batchImport(@RequestParam("file") MultipartFile file) {
        return excelService.batchImport(file);
    }

    /**
     * 下载导入错误日志
     * 
     * 导入失败时，可通过此接口下载详细的错误日志文件
     * 日志中包含行号和具体错误原因
     * 
     * @param fileName 错误日志文件名（从导入接口返回的errorLogPath获取）
     * @param response HTTP响应对象
     */
    @RequirePermission("recruit:batchImport")
    @GetMapping("/errorLog/download")
    public void downloadImportErrorLog(@RequestParam String fileName, HttpServletResponse response) {
        excelService.downloadImportErrorLog(fileName, response);
    }

    /**
     * 导出明细报表
     * 
     * 支持按筛选条件导出：岗位编码、资源池、是否信创、合同ID、日期范围
     * 自动应用行级隔离，供应商仅导出自身数据
     * 
     * @param params 查询参数（jobCode, poolId, isXinchuang, contractId, startDate, endDate）
     * @param response HTTP响应对象
     */
    @RequirePermission("excel:exportDetail")
    @GetMapping("/export/detail")
    public void exportDetailReport(@RequestParam Map<String, Object> params, HttpServletResponse response) {
        excelService.exportDetailReport(params, response);
    }

    /**
     * 导出汇总报表
     * 
     * 按岗位维度汇总统计招聘数据，支持按筛选条件导出
     * 自动应用行级隔离，供应商仅导出自身数据
     * 
     * @param params 查询参数（poolId, isXinchuang, startDate, endDate）
     * @param response HTTP响应对象
     */
    @RequirePermission("excel:exportStat")
    @GetMapping("/export/summary")
    public void exportSummaryReport(@RequestParam Map<String, Object> params, HttpServletResponse response) {
        excelService.exportSummaryReport(params, response);
    }

    /**
     * 下载导入模板
     * 
     * 提供标准的Excel导入模板，包含表头和示例数据
     * 模板表头可后台配置，默认使用系统预设模板
     * 
     * @param response HTTP响应对象
     */
    @GetMapping("/template/download")
    public void downloadImportTemplate(HttpServletResponse response) {
        excelService.downloadImportTemplate(response);
    }

    /**
     * 保存模板配置
     * 
     * 超级管理员可自定义导入导出模板表头，配置持久化到sys_excel_template表
     * 
     * @param templateType 模板类型：1-导入模板 2-明细报表导出模板 3-汇总报表导出模板
     * @param templateName 模板名称
     * @param headerJson 表头配置JSON，格式：[{"field":"字段名","header":"表头名","index":排序号,"width":宽度}]
     * @return 保存结果
     */
    @RequirePermission("template:save")
    @PostMapping("/template/save")
    public Result<Object> saveTemplate(@RequestParam Integer templateType, 
                                       @RequestParam String templateName, 
                                       @RequestParam String headerJson) {
        return excelService.saveTemplate(templateType, templateName, headerJson);
    }

    /**
     * 获取模板配置列表
     * 
     * @return 模板配置列表
     */
    @RequirePermission("template:save")
    @GetMapping("/template/list")
    public Result<Object> getTemplateList() {
        return excelService.getTemplateList();
    }

    /**
     * 获取模板配置详情
     * 
     * @param templateId 模板ID
     * @return 模板配置详情
     */
    @RequirePermission("template:save")
    @GetMapping("/template/detail")
    public Result<Object> getTemplateById(@RequestParam Long templateId) {
        return excelService.getTemplateById(templateId);
    }

    /**
     * 删除模板配置
     * 
     * @param templateId 模板ID
     * @return 删除结果
     */
    @RequirePermission("template:save")
    @DeleteMapping("/template/delete")
    public Result<Object> deleteTemplate(@RequestParam Long templateId) {
        return excelService.deleteTemplate(templateId);
    }
}