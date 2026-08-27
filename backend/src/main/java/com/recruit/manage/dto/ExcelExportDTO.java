package com.recruit.manage.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Excel导出数据DTO
 * 对应招聘填报数据导出报表的字段结构
 */
@Data
public class ExcelExportDTO {

    /**
     * 序号
     */
    @ExcelProperty(value = "序号", index = 0)
    private Integer rowNum;

    /**
     * 岗位编码
     */
    @ExcelProperty(value = "岗位编码", index = 1)
    private String jobCode;

    /**
     * 岗位名称
     */
    @ExcelProperty(value = "岗位名称", index = 2)
    private String jobName;

    /**
     * 资源池名称
     */
    @ExcelProperty(value = "资源池", index = 3)
    private String poolName;

    /**
     * 资源池类型
     */
    @ExcelProperty(value = "资源池类型", index = 4)
    private String resourcePoolCategory;

    /**
     * 是否信创
     */
    @ExcelProperty(value = "是否信创", index = 5)
    private String isXinchuang;

    /**
     * 供应商名称
     */
    @ExcelProperty(value = "供应商", index = 6)
    private String supplierName;

    /**
     * 合同编号
     */
    @ExcelProperty(value = "合同编号", index = 7)
    private String contractNo;

    /**
     * 简历投递量
     */
    @ExcelProperty(value = "简历投递量", index = 8)
    private Integer sendCvNum;

    /**
     * 企划初筛通过量
     */
    @ExcelProperty(value = "企划初筛通过量", index = 9)
    private Integer planPassNum;

    /**
     * 用人复筛通过量
     */
    @ExcelProperty(value = "用人复筛通过量", index = 10)
    private Integer deptPassNum;

    /**
     * 平均耗时(天)
     */
    @ExcelProperty(value = "平均耗时(天)", index = 11)
    private Integer interviewDay;

    /**
     * 面试通过人数
     */
    @ExcelProperty(value = "面试通过人数", index = 12)
    private Integer interviewPassNum;

    /**
     * 实际入场人数
     */
    @ExcelProperty(value = "实际入场人数", index = 13)
    private Integer entryNum;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注", index = 14)
    private String remark;

    /**
     * 创建时间
     */
    @ExcelProperty(value = "提交时间", index = 15)
    private String createTime;
}