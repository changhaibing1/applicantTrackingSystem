package com.recruit.manage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 填报草稿表
 * 对应数据库表：recruit_draft
 * 存储供应商填报的草稿数据，支持保存和继续编辑
 */
@Data
@TableName("recruit_draft")
public class RecruitDraft {

    /**
     * 草稿ID
     */
    @TableId(type = IdType.AUTO)
    private Long draftId;

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 岗位ID
     */
    private Long jobId;

    /**
     * 合同ID
     */
    private Long contractId;

    /**
     * 简历投递量
     */
    private Integer sendCvNum;

    /**
     * 企划初筛通过量
     */
    private Integer planPassNum;

    /**
     * 用人复筛通过量（组织面试人数）
     */
    private Integer deptPassNum;

    /**
     * 平均耗时(天)，用人复筛通过至组织面试间隔天数
     */
    private Integer interviewDay;

    /**
     * 面试通过人数
     */
    private Integer interviewPassNum;

    /**
     * 实际入场人数
     */
    private Integer entryNum;

    /**
     * 说明
     */
    private String remark;

    /**
     * 资源池类型，关联resource_pool表的pool_name
     */
    private String resourcePoolCategory;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}