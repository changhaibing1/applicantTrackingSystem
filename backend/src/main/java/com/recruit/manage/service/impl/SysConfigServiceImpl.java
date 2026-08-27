package com.recruit.manage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.recruit.manage.common.BusinessException;
import com.recruit.manage.common.Result;
import com.recruit.manage.entity.SysConfig;
import com.recruit.manage.entity.SysOperLog;
import com.recruit.manage.mapper.SysConfigMapper;
import com.recruit.manage.service.SysConfigService;
import com.recruit.manage.service.SysOperLogService;
import com.recruit.manage.utils.CurrentUserContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 系统全局配置表Service实现类
 * 对应API文档模块12，提供系统配置管理功能
 * 
 * 核心功能：
 * 1. 全量配置查询 - 获取所有系统配置项
 * 2. 配置项修改 - 修改指定配置项的值（仅超级管理员）
 * 3. 获取单个配置 - 根据配置键名获取配置值
 * 4. 配置修改实时生效 - 使用内存缓存，修改后立即刷新
 * 5. 配置修改自动写入操作日志
 * 
 * 配置缓存机制：
 * - 启动时从数据库加载所有配置到内存缓存
 * - 查询时优先从缓存读取，保证高性能
 * - 修改时同时更新数据库和缓存，保证实时生效
 * 
 * 预置配置项：
 * - warn_no_cv_days 岗位无简历预警天数（默认7）
 * - warn_min_entry_rate 最低入场率阈值（默认50%）
 * - warn_min_response_rate 最低岗位响应率阈值（默认50%）
 * - msg_keep_days 站内消息保留天数（默认30）
 * - log_keep_year 日志存储年限（默认1）
 */
@Service
public class SysConfigServiceImpl extends ServiceImpl<SysConfigMapper, SysConfig> implements SysConfigService {

    private static final Logger logger = LoggerFactory.getLogger(SysConfigServiceImpl.class);

    private final SysOperLogService sysOperLogService;

    /**
     * 配置缓存 - 使用ConcurrentHashMap保证线程安全
     */
    private final Map<String, String> configCache = new ConcurrentHashMap<>();

    /**
     * 允许修改的配置项列表
     */
    private static final Set<String> ALLOWED_CONFIG_KEYS = new HashSet<>(Arrays.asList(
            "warn_no_cv_days",
            "warn_min_entry_rate",
            "warn_min_response_rate",
            "msg_keep_days",
            "log_keep_year"
    ));

    /**
     * 默认配置值
     */
    private static final Map<String, String> DEFAULT_CONFIGS = new HashMap<>();
    static {
        DEFAULT_CONFIGS.put("warn_no_cv_days", "7");
        DEFAULT_CONFIGS.put("warn_min_entry_rate", "50%");
        DEFAULT_CONFIGS.put("warn_min_response_rate", "50%");
        DEFAULT_CONFIGS.put("msg_keep_days", "30");
        DEFAULT_CONFIGS.put("log_keep_year", "1");
    }

    public SysConfigServiceImpl(SysOperLogService sysOperLogService) {
        this.sysOperLogService = sysOperLogService;
    }

    /**
     * 初始化配置缓存
     * 
     * 启动时从数据库加载所有配置到内存，
     * 如果数据库中不存在预置配置项，则自动初始化
     */
    @PostConstruct
    public void initConfigCache() {
        logger.info("========== 初始化系统配置缓存 ==========");
        
        List<SysConfig> configList = list();
        
        for (SysConfig config : configList) {
            configCache.put(config.getConfigKey(), config.getConfigValue());
        }

        for (Map.Entry<String, String> entry : DEFAULT_CONFIGS.entrySet()) {
            String key = entry.getKey();
            String defaultValue = entry.getValue();
            
            if (!configCache.containsKey(key)) {
                SysConfig config = new SysConfig();
                config.setConfigKey(key);
                config.setConfigValue(defaultValue);
                config.setConfigName(getConfigName(key));
                config.setRemark(getConfigRemark(key));
                
                save(config);
                configCache.put(key, defaultValue);
                
                logger.info("初始化配置项: {} = {}", key, defaultValue);
            }
        }
        
        logger.info("系统配置缓存初始化完成，共 {} 个配置项", configCache.size());
    }

    @Override
    public Result<Object> getAllConfigs() {
        Map<String, Object> result = new HashMap<>();
        
        for (SysConfig config : list()) {
            Map<String, Object> configItem = new HashMap<>();
            configItem.put("configId", config.getConfigId());
            configItem.put("configKey", config.getConfigKey());
            configItem.put("configValue", config.getConfigValue());
            configItem.put("configName", config.getConfigName());
            configItem.put("remark", config.getRemark());
            result.put(config.getConfigKey(), configItem);
        }
        
        return Result.success(result);
    }

    @Override
    @Transactional
    public Result<Object> updateConfig(Map<String, Object> params) {
        String configKey = params.get("configKey") != null ? params.get("configKey").toString() : null;
        String configValue = params.get("configValue") != null ? params.get("configValue").toString() : null;

        if (configKey == null || configKey.isEmpty()) {
            return Result.fail("配置键名不能为空");
        }
        if (configValue == null || configValue.isEmpty()) {
            return Result.fail("配置值不能为空");
        }

        if (!ALLOWED_CONFIG_KEYS.contains(configKey)) {
            return Result.fail("不允许修改的配置项: " + configKey);
        }

        validateConfigValue(configKey, configValue);

        LambdaQueryWrapper<SysConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysConfig::getConfigKey, configKey);
        SysConfig config = getOne(wrapper);

        if (config == null) {
            return Result.fail("配置项不存在: " + configKey);
        }

        String oldValue = config.getConfigValue();
        
        config.setConfigValue(configValue);
        updateById(config);

        configCache.put(configKey, configValue);

        saveConfigOperLog(configKey, oldValue, configValue);

        logger.info("配置项修改成功: {} = {} (原值: {})", configKey, configValue, oldValue);

        return Result.success("配置项修改成功");
    }

    @Override
    public String getConfigValue(String configKey) {
        return configCache.get(configKey);
    }

    @Override
    public String getConfigValue(String configKey, String defaultValue) {
        String value = configCache.get(configKey);
        return value != null ? value : defaultValue;
    }

    @Override
    public Integer getConfigInt(String configKey, Integer defaultValue) {
        String value = configCache.get(configKey);
        if (value == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            logger.warn("配置值转换整数失败: {} = {}", configKey, value);
            return defaultValue;
        }
    }

    @Override
    public Double getConfigDouble(String configKey, Double defaultValue) {
        String value = configCache.get(configKey);
        if (value == null) {
            return defaultValue;
        }
        try {
            if (value.endsWith("%")) {
                return Double.parseDouble(value.substring(0, value.length() - 1)) / 100;
            }
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            logger.warn("配置值转换浮点数失败: {} = {}", configKey, value);
            return defaultValue;
        }
    }

    @Override
    public List<SysConfig> getConfigList() {
        return list();
    }

    /**
     * 校验配置值
     * 
     * 根据配置项类型进行校验：
     * - 天数类：必须为正整数
     * - 年限类：必须为正整数
     * - 比率类：必须为百分比格式或0-100的数字
     * 
     * @param configKey 配置键名
     * @param configValue 配置值
     */
    private void validateConfigValue(String configKey, String configValue) {
        switch (configKey) {
            case "warn_no_cv_days":
            case "msg_keep_days":
                validatePositiveInteger(configKey, configValue);
                break;
            case "log_keep_year":
                validatePositiveInteger(configKey, configValue);
                break;
            case "warn_min_entry_rate":
            case "warn_min_response_rate":
                validatePercentage(configKey, configValue);
                break;
            default:
                break;
        }
    }

    /**
     * 校验正整数
     */
    private void validatePositiveInteger(String configKey, String value) {
        try {
            int intValue = Integer.parseInt(value);
            if (intValue <= 0) {
                throw new BusinessException(configKey + " 必须为正整数");
            }
        } catch (NumberFormatException e) {
            throw new BusinessException(configKey + " 必须为整数");
        }
    }

    /**
     * 校验百分比
     */
    private void validatePercentage(String configKey, String value) {
        String numericValue = value;
        if (value.endsWith("%")) {
            numericValue = value.substring(0, value.length() - 1);
        }
        
        try {
            double doubleValue = Double.parseDouble(numericValue);
            if (doubleValue < 0 || doubleValue > 100) {
                throw new BusinessException(configKey + " 必须在0-100之间");
            }
        } catch (NumberFormatException e) {
            throw new BusinessException(configKey + " 必须为有效数值（如50或50%）");
        }
    }

    /**
     * 获取配置名称
     */
    private String getConfigName(String configKey) {
        switch (configKey) {
            case "warn_no_cv_days":
                return "岗位无简历预警天数";
            case "warn_min_entry_rate":
                return "最低入场率阈值";
            case "warn_min_response_rate":
                return "最低岗位响应率阈值";
            case "msg_keep_days":
                return "站内消息保留天数";
            case "log_keep_year":
                return "日志存储年限";
            default:
                return configKey;
        }
    }

    /**
     * 获取配置备注
     */
    private String getConfigRemark(String configKey) {
        switch (configKey) {
            case "warn_no_cv_days":
                return "岗位连续N天无简历投递时触发预警";
            case "warn_min_entry_rate":
                return "入场率低于此阈值时触发预警，格式如50%";
            case "warn_min_response_rate":
                return "岗位响应率低于此阈值时触发预警，格式如50%";
            case "msg_keep_days":
                return "站内消息保留天数，过期自动清理";
            case "log_keep_year":
                return "操作日志存储年限，超过年限自动归档";
            default:
                return "";
        }
    }

    /**
     * 保存配置修改操作日志
     */
    private void saveConfigOperLog(String configKey, String oldValue, String newValue) {
        SysOperLog operLog = new SysOperLog();
        operLog.setOperUserId(CurrentUserContext.getUserId());
        operLog.setOperUsername(CurrentUserContext.getUsername());
        operLog.setOperIp("127.0.0.1");
        operLog.setOperType("修改");
        operLog.setOperContent("修改系统配置: " + getConfigName(configKey));
        operLog.setBeforeData(String.format("{\"%s\":\"%s\"}", configKey, oldValue));
        operLog.setAfterData(String.format("{\"%s\":\"%s\"}", configKey, newValue));
        operLog.setCreateTime(LocalDateTime.now());
        operLog.setArchiveTag(0);

        sysOperLogService.save(operLog);

        logger.info("配置修改日志已记录 - 用户: {}, 配置项: {}, 原值: {}, 新值: {}",
                operLog.getOperUsername(), configKey, oldValue, newValue);
    }
}