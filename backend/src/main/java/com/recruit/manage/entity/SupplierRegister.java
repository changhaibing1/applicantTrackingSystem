package com.recruit.manage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 供应商注册申请表
 * 对应数据库表：supplier_register
 * 供应商自主注册时提交的申请信息，需管理员审核通过后才能成为正式供应商
 */
@Data
@TableName("supplier_register")
public class SupplierRegister {

    /**
     * 注册申请ID
     */
    @TableId(type = IdType.AUTO)
    private Long regId;

    /**
     * 供应商名称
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
     * 注册账号
     */
    private String username;

    /**
     * 加密密码（BCrypt加密）
     */
    private String password;

    /**
     * 审核状态：0待审核 1通过 2驳回
     */
    private Integer auditStatus;

    /**
     * 审核备注
     */
    private String auditRemark;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}