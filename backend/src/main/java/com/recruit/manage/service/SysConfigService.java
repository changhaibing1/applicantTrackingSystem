package com.recruit.manage.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.recruit.manage.common.Result;
import com.recruit.manage.entity.SysConfig;

import java.util.List;
import java.util.Map;

/**
 * 系统全局配置表Service接口
 * 对应API文档模块12，提供系统配置管理功能
 * 
 * 核心功能：
 * 1. 全量配置查询 - 获取所有系统配置项
 * 2. 配置项修改 - 修改指定配置项的值（仅超级管理员）
 * 3. 获取单个配置 - 根据配置键名获取配置值
 * 4. 配置修改实时生效 - 无需重启服务
 * 5. 配置修改自动写入操作日志
 * 
 * 预置配置项：
 * - warn_no_cv_days 岗位无简历预警天数
 * - warn_min_entry_rate 最低入场率阈值
 * - warn_min_response_rate 最低岗位响应率阈值
 * - msg_keep_days 站内消息保留天数
 * - log_keep_year 日志存储年限
 */
public interface SysConfigService extends IService<SysConfig> {

    /**
     * 获取全量系统配置
     * 
     * 返回所有配置项，以Map形式返回（key: configKey, value: configValue）
     * 
     * @return 配置Map
     */
    Result<Object> getAllConfigs();

    /**
     * 修改系统配置
     * 
     * 仅超级管理员可操作，修改后自动写入操作日志
     * 
     * 支持修改的配置项：
     * - warn_no_cv_days: 岗位无简历预警天数
     * - warn_min_entry_rate: 最低入场率阈值（百分比，如"50%"）
     * - warn_min_response_rate: 最低岗位响应率阈值（百分比，如"50%"）
     * - msg_keep_days: 站内消息保留天数
     * - log_keep_year: 日志存储年限
     * 
     * @param params 配置参数（包含configKey和configValue）
     * @return 修改结果
     */
    Result<Object> updateConfig(Map<String, Object> params);

    /**
     * 获取单个配置值
     * 
     * 根据配置键名获取配置值，如果配置项不存在则返回null
     * 
     * @param configKey 配置键名
     * @return 配置值
     */
    String getConfigValue(String configKey);

    /**
     * 获取单个配置值（带默认值）
     * 
     * 根据配置键名获取配置值，如果配置项不存在则返回默认值
     * 
     * @param configKey 配置键名
     * @param defaultValue 默认值
     * @return 配置值或默认值
     */
    String getConfigValue(String configKey, String defaultValue);

    /**
     * 获取配置值（整数类型）
     * 
     * @param configKey 配置键名
     * @param defaultValue 默认值
     * @return 配置值（整数）
     */
    Integer getConfigInt(String configKey, Integer defaultValue);

    /**
     * 获取配置值（浮点类型）
     * 
     * @param configKey 配置键名
     * @param defaultValue 默认值
     * @return 配置值（浮点数）
     */
    Double getConfigDouble(String configKey, Double defaultValue);

    /**
     * 获取配置列表
     * 
     * 返回所有配置项列表
     * 
     * @return 配置列表
     */
    List<SysConfig> getConfigList();
}