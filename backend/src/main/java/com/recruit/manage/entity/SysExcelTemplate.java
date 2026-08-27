package com.recruit.manage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Excel模板配置实体类
 * 对应数据库表：sys_excel_template
 * 
 * 支持超级管理员自定义导入导出模板表头，配置持久化到数据库
 * 
 * template_type说明：
 * 1 - 导入模板
 * 2 - 明细报表导出模板
 * 3 - 汇总报表导出模板
 */
@Data
@TableName("sys_excel_template")
public class SysExcelTemplate {

    /**
     * 模板ID
     */
    @TableId(type = IdType.AUTO)
    private Long templateId;

    /**
     * 模板类型：1-导入模板 2-明细报表导出模板 3-汇总报表导出模板
     */
    private Integer templateType;

    /**
     * 模板名称
     */
    private String templateName;

    /**
     * 表头配置JSON，格式：[{"field":"字段名","header":"表头名","index":排序号,"width":宽度}]
     */
    private String headerJson;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}