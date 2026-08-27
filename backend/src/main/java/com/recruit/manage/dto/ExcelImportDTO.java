package com.recruit.manage.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data
public class ExcelImportDTO {

    @ExcelProperty(value = "供应商", index = 0)
    private String supplierName;

    @ExcelProperty(value = "合同编号", index = 1)
    private String contractNo;

    @ExcelProperty(value = "岗位编码", index = 2)
    private String jobCode;

    @ExcelProperty(value = "资源池类型", index = 3)
    private String resourcePoolCategory;

    @ExcelProperty(value = "简历投递量", index = 4)
    private String sendCvNumStr;

    @ExcelProperty(value = "企划初筛通过", index = 5)
    private String planPassNumStr;

    @ExcelProperty(value = "用人复筛通过", index = 6)
    private String deptPassNumStr;

    @ExcelProperty(value = "平均耗时(天)", index = 7)
    private String interviewDayStr;

    @ExcelProperty(value = "面试通过人数", index = 8)
    private String interviewPassNumStr;

    @ExcelProperty(value = "实际入场人数", index = 9)
    private String entryNumStr;

    @ExcelProperty(value = "说明", index = 10)
    private String remark;

    private Integer sendCvNum;
    private Integer planPassNum;
    private Integer deptPassNum;
    private Integer interviewDay;
    private Integer interviewPassNum;
    private Integer entryNum;

    private Integer rowNum;
}