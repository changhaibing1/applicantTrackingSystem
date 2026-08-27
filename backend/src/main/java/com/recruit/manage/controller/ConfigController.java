package com.recruit.manage.controller;

import com.recruit.manage.annotation.RequirePermission;
import com.recruit.manage.common.Result;
import com.recruit.manage.service.SysConfigService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 系统配置管理控制器
 * 对应API文档模块12，提供系统配置管理接口
 * 
 * 接口列表：
 * 1. GET /api/config/all - 查询全量配置（所有用户可访问）
 * 2. PUT /api/config - 修改系统配置（仅超级管理员）
 * 3. GET /api/config/{configKey} - 获取单个配置值
 * 
 * 预置配置项：
 * - warn_no_cv_days 岗位无简历预警天数（默认7）
 * - warn_min_entry_rate 最低入场率阈值（默认50%）
 * - warn_min_response_rate 最低岗位响应率阈值（默认50%）
 * - msg_keep_days 站内消息保留天数（默认30）
 * - log_keep_year 日志存储年限（默认1）
 * 
 * 特性：
 * - 配置修改实时生效，无需重启服务
 * - 所有配置修改自动写入操作日志
 * - 配置值格式校验（天数为正整数，比率为0-100）
 */
@RestController
@RequestMapping("/api/config")
public class ConfigController {

    private final SysConfigService sysConfigService;

    public ConfigController(SysConfigService sysConfigService) {
        this.sysConfigService = sysConfigService;
    }

    /**
     * 查询全量配置
     * 
     * 返回所有系统配置项，以Map形式返回（key: configKey）
     * 每个配置项包含：configId、configKey、configValue、configName、remark
     * 
     * 所有用户均可访问此接口
     * 
     * @return 全量配置Map
     */
    @GetMapping("/all")
    public Result<Object> getAllConfigs() {
        return sysConfigService.getAllConfigs();
    }

    /**
     * 修改系统配置
     * 
     * 仅超级管理员可操作，修改后配置立即生效
     * 
     * 参数说明：
     * - configKey: 配置键名（必填）
     * - configValue: 配置值（必填）
     * 
     * 允许修改的配置项：
     * - warn_no_cv_days: 岗位无简历预警天数（正整数）
     * - warn_min_entry_rate: 最低入场率阈值（0-100，支持百分比格式如50%）
     * - warn_min_response_rate: 最低岗位响应率阈值（0-100，支持百分比格式如50%）
     * - msg_keep_days: 站内消息保留天数（正整数）
     * - log_keep_year: 日志存储年限（正整数）
     * 
     * 配置修改自动写入操作日志
     * 
     * @param params 配置参数
     * @return 修改结果
     */
    @RequirePermission("config:update")
    @PutMapping
    public Result<Object> updateConfig(@RequestBody Map<String, Object> params) {
        return sysConfigService.updateConfig(params);
    }

    /**
     * 获取单个配置值
     * 
     * 根据配置键名获取配置值，如果配置项不存在则返回null
     * 
     * 所有用户均可访问此接口
     * 
     * @param configKey 配置键名
     * @return 配置值
     */
    @GetMapping("/{configKey}")
    public Result<Object> getConfigValue(@PathVariable String configKey) {
        String value = sysConfigService.getConfigValue(configKey);
        if (value == null) {
            return Result.fail("配置项不存在: " + configKey);
        }
        return Result.success(value);
    }
}