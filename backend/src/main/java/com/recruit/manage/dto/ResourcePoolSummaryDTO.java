package com.recruit.manage.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data
public class ResourcePoolSummaryDTO {

    @ExcelProperty("资源池分类")
    private String category;

    @ExcelProperty("分类名称")
    private String categoryName;

    @ExcelProperty("岗位需求")
    private Long jobDemand;

    @ExcelProperty("被响应的岗位")
    private Long respondedJobs;

    @ExcelProperty("岗位响应率")
    private String jobResponseRate;

    @ExcelProperty("简历供给")
    private Long resumeSupply;

    @ExcelProperty("初筛通过简历")
    private Long firstScreenPass;

    @ExcelProperty("初筛通过率")
    private String firstScreenPassRate;

    @ExcelProperty("面试数")
    private Long interviewCount;

    @ExcelProperty("二筛通过率")
    private String secondScreenPassRate;

    @ExcelProperty("拟录用人数")
    private Long proposedHireCount;

    @ExcelProperty("面试通过率")
    private String interviewPassRate;

    @ExcelProperty("入场人数")
    private Long entryCount;

    @ExcelProperty("招录成功率")
    private String hireSuccessRate;

    @ExcelProperty("岗位满足率")
    private String jobSatisfactionRate;
}