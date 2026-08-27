package com.recruit.manage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户表
 * 对应数据库表：sys_user
 * 存储超级管理员、普通管理员、供应商账号信息
 */
@Data
@TableName("sys_user")
public class SysUser {

    /**
     * 用户ID
     */
    @TableId(type = IdType.AUTO)
    private Long userId;

    /**
     * 关联供应商ID，管理员为null
     */
    private Long supplierId;

    /**
     * 登录账号（唯一）
     */
    private String username;

    /**
     * 加密密码（BCrypt加密）
     */
    private String password;

    /**
     * 手机号（短信验证码登录）
     */
    private String phone;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 状态：0禁用 1正常
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;

    /**
     * 最后登录时间
     */
    private LocalDateTime lastLoginTime;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}