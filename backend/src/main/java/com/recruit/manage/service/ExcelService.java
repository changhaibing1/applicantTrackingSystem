package com.recruit.manage.service;

import com.recruit.manage.common.Result;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.Map;

/**
 * Excel导入导出服务接口
 * 对应API文档模块8，提供招聘数据的批量导入、报表导出、模板管理功能
 * 
 * 功能列表：
 * 1. 历史台账批量导入接口，支持Excel文件上传
 * 2. 导入逐行校验：字段格式、数值逻辑、岗位编码合法性
 * 3. 校验失败生成错误日志，标注行号与错误原因，提供下载接口
 * 4. 校验成功数据批量入库
 * 5. 明细报表导出接口，支持按筛选条件导出
 * 6. 汇总报表导出接口，支持按筛选条件导出
 * 7. 导入模板下载接口，模板表头可后台配置
 * 8. 超级管理员可自定义导入导出模板表头，配置持久化到sys_excel_template表
 * 9. 导出数据自动应用行级隔离，供应商仅导出自身数据
 */
public interface ExcelService {

    /**
     * 批量导入招聘数据
     * 
     * 支持Excel文件上传，逐行校验数据，校验失败生成错误日志
     * 校验成功数据批量入库，返回导入结果统计
     * 
     * @param file Excel文件
     * @return 导入结果（包含成功数量、失败数量、错误日志下载路径）
     */
    Result<Object> batchImport(MultipartFile file);

    /**
     * 下载导入错误日志
     * 
     * @param fileName 错误日志文件名
     * @param response HTTP响应对象
     */
    void downloadImportErrorLog(String fileName, HttpServletResponse response);

    /**
     * 导出明细报表
     * 
     * 支持按筛选条件导出，自动应用行级隔离
     * 
     * @param params 查询参数（jobCode, poolId, isXinchuang, contractId, startDate, endDate）
     * @param response HTTP响应对象
     */
    void exportDetailReport(Map<String, Object> params, HttpServletResponse response);

    /**
     * 导出汇总报表
     * 
     * 按供应商/资源池/岗位维度汇总统计，自动应用行级隔离
     * 
     * @param params 查询参数（poolId, isXinchuang, startDate, endDate）
     * @param response HTTP响应对象
     */
    void exportSummaryReport(Map<String, Object> params, HttpServletResponse response);

    /**
     * 下载导入模板
     * 
     * 模板表头可后台配置，默认使用系统预设模板
     * 
     * @param response HTTP响应对象
     */
    void downloadImportTemplate(HttpServletResponse response);

    /**
     * 保存模板配置
     * 
     * 超级管理员可自定义导入导出模板表头，配置持久化到sys_excel_template表
     * 
     * @param templateType 模板类型：1-导入模板 2-明细报表导出模板 3-汇总报表导出模板
     * @param templateName 模板名称
     * @param headerJson 表头配置JSON
     * @return 保存结果
     */
    Result<Object> saveTemplate(Integer templateType, String templateName, String headerJson);

    /**
     * 获取模板配置列表
     * 
     * @return 模板配置列表
     */
    Result<Object> getTemplateList();

    /**
     * 获取模板配置详情
     * 
     * @param templateId 模板ID
     * @return 模板配置详情
     */
    Result<Object> getTemplateById(Long templateId);

    /**
     * 删除模板配置
     * 
     * @param templateId 模板ID
     * @return 删除结果
     */
    Result<Object> deleteTemplate(Long templateId);
}