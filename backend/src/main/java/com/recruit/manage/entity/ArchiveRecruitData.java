package com.recruit.manage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 归档招聘数据表（只读）
 * 对应数据库表：archive_recruit_data
 * 注意：此表为只读表，存储归档历史招聘数据，不允许修改
 */
@Data
@TableName("archive_recruit_data")
public class ArchiveRecruitData {

    /**
     * 数据ID
     */
    @TableId(type = IdType.AUTO)
    private Long dataId;

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 岗位ID
     */
    private Long jobId;

    /**
     * 合同ID，供应商可自主录入，未录入时可为空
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
     * 备注说明
     */
    private String remark;

    /**
     * 资源池类型，关联resource_pool表的pool_name
     */
    private String resourcePoolCategory;

    /**
     * 填报人ID
     */
    private Long createUser;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 0未归档 1已归档
     */
    private Integer archiveTag;
}