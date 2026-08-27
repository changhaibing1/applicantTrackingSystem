package com.recruit.manage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 供应商信息表
 * 对应数据库表：supplier_info
 * 存储供应商基础信息，包含审核状态和启用状态
 */
@Data
@TableName("supplier_info")
public class SupplierInfo {

    /**
     * 供应商ID
     */
    @TableId(type = IdType.AUTO)
    private Long supplierId;

    /**
     * 供应商全称
     */
    private String supplierName;

    /**
     * 统一社会信用代码（唯一标识）
     */
    private String usci;

    /**
     * 联系人
     */
    private String contactName;

    /**
     * 联系电话
     */
    private String contactPhone;

    /**
     * 审核状态：0待审核 1已通过 2驳回
     */
    private Integer auditStatus;

    /**
     * 状态：0禁用 1正常
     */
    private Integer status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 登录账号（仅用于管理员手动新增供应商时传递，不持久化到数据库）
     */
    private transient String username;

    /**
     * 登录密码（仅用于管理员手动新增供应商时传递，不持久化到数据库）
     */
    private transient String password;
}