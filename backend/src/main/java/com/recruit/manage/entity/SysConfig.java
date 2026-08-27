package com.recruit.manage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 系统全局配置表
 * 对应数据库表：sys_config
 * 预置配置项：
 * - warn_no_cv_days 岗位无简历预警天数
 * - warn_min_entry_rate 最低入场率阈值
 * - warn_min_response_rate 最低岗位响应率阈值
 * - msg_keep_days 站内消息保留天数
 * - log_keep_year 日志存储年限
 */
@Data
@TableName("sys_config")
public class SysConfig {

    /**
     * 配置ID
     */
    @TableId(type = IdType.AUTO)
    private Long configId;

    /**
     * 配置键名（唯一）
     */
    private String configKey;

    /**
     * 配置值
     */
    private String configValue;

    /**
     * 配置名称
     */
    private String configName;

    /**
     * 备注说明
     */
    private String remark;
}