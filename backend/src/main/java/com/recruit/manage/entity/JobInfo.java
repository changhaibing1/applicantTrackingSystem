package com.recruit.manage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 岗位信息表
 * 对应数据库表：job_info
 * 存储岗位基础信息，包含资源池、岗位编码、是否信创、发布时间等字段
 */
@Data
@TableName("job_info")
public class JobInfo {

    /**
     * 岗位ID
     */
    @TableId(type = IdType.AUTO)
    private Long jobId;

    /**
     * 资源池ID
     */
    @TableField("pool_id")
    private Long poolId;

    /**
     * 岗位编码（唯一）
     */
    private String jobCode;

    /**
     * 是否信创：0否 1是
     */
    private Integer isXinchuang;

    /**
     * 发布日期
     */
    @TableField("publish_date")
    private LocalDate publishDate;

    /**
     * 供应商名称
     */
    @TableField("supplier_name")
    private String supplierName;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 资源池名称（查询时返回，非数据库字段）
     */
    @TableField(exist = false)
    private String poolName;
}