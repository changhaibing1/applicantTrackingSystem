package com.recruit.manage.service;

import com.recruit.manage.common.Result;

import java.util.Map;

/**
 * 预警配置服务接口
 * 对应API文档模块9，提供预警阈值配置的查询和更新功能
 * 
 * 配置项（存储于sys_config表）：
 * - warn_no_cv_days: 岗位无简历预警天数，默认7天
 * - warn_min_entry_rate: 最低入场率阈值，默认0.3(30%)
 * - warn_min_response_rate: 最低岗位响应率阈值，默认0.5(50%)
 * - msg_keep_days: 站内消息保留天数，默认30天
 */
public interface WarnConfigService {

    /**
     * 查询预警配置
     * 
     * 返回所有预警相关的配置项
     * 
     * @return 预警配置Map，key为配置键名，value为配置值
     */
    Result<Object> getWarnConfig();

    /**
     * 更新预警配置
     * 
     * 仅超级管理员可操作
     * 
     * @param configMap 配置Map，包含要更新的配置项
     * @return 更新结果
     */
    Result<Object> updateWarnConfig(Map<String, Object> configMap);

    /**
     * 获取无简历预警天数
     * 
     * @return 预警天数，默认7天
     */
    int getNoCvWarnDays();

    /**
     * 获取最低入场率阈值
     * 
     * @return 入场率阈值，默认0.3
     */
    double getMinEntryRate();

    /**
     * 获取最低岗位响应率阈值
     * 
     * @return 响应率阈值，默认0.5
     */
    double getMinResponseRate();

    /**
     * 获取消息保留天数
     * 
     * @return 消息保留天数，默认30天
     */
    int getMsgKeepDays();
}