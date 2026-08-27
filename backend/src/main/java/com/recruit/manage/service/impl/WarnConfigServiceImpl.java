package com.recruit.manage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.recruit.manage.common.Result;
import com.recruit.manage.entity.SysConfig;
import com.recruit.manage.service.SysConfigService;
import com.recruit.manage.service.WarnConfigService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 预警配置服务实现类
 * 对应API文档模块9，提供预警阈值配置的查询和更新功能
 * 
 * 配置项（存储于sys_config表）：
 * - warn_no_cv_days: 岗位无简历预警天数，默认7天
 * - warn_min_entry_rate: 最低入场率阈值，默认0.3(30%)
 * - warn_min_response_rate: 最低岗位响应率阈值，默认0.5(50%)
 * - msg_keep_days: 站内消息保留天数，默认30天
 */
@Service
public class WarnConfigServiceImpl implements WarnConfigService {

    private final SysConfigService sysConfigService;

    private static final String KEY_NO_CV_DAYS = "warn_no_cv_days";
    private static final String KEY_MIN_ENTRY_RATE = "warn_min_entry_rate";
    private static final String KEY_MIN_RESPONSE_RATE = "warn_min_response_rate";
    private static final String KEY_MSG_KEEP_DAYS = "msg_keep_days";

    private static final int DEFAULT_NO_CV_DAYS = 7;
    private static final double DEFAULT_MIN_ENTRY_RATE = 0.3;
    private static final double DEFAULT_MIN_RESPONSE_RATE = 0.5;
    private static final int DEFAULT_MSG_KEEP_DAYS = 30;

    public WarnConfigServiceImpl(SysConfigService sysConfigService) {
        this.sysConfigService = sysConfigService;
    }

    @Override
    public Result<Object> getWarnConfig() {
        Map<String, Object> config = new LinkedHashMap<>();
        config.put(KEY_NO_CV_DAYS, getNoCvWarnDays());
        config.put(KEY_MIN_ENTRY_RATE, getMinEntryRate());
        config.put(KEY_MIN_RESPONSE_RATE, getMinResponseRate());
        config.put(KEY_MSG_KEEP_DAYS, getMsgKeepDays());
        return Result.success(config);
    }

    @Override
    @Transactional
    public Result<Object> updateWarnConfig(Map<String, Object> configMap) {
        for (Map.Entry<String, Object> entry : configMap.entrySet()) {
            String key = entry.getKey();
            String value = String.valueOf(entry.getValue());
            
            SysConfig config = sysConfigService.getOne(new LambdaQueryWrapper<SysConfig>()
                    .eq(SysConfig::getConfigKey, key));
            
            if (config != null) {
                config.setConfigValue(value);
                sysConfigService.updateById(config);
            } else {
                SysConfig newConfig = new SysConfig();
                newConfig.setConfigKey(key);
                newConfig.setConfigValue(value);
                newConfig.setConfigName(getConfigName(key));
                newConfig.setRemark(getConfigRemark(key));
                sysConfigService.save(newConfig);
            }
        }
        
        return Result.success("预警配置更新成功");
    }

    private String getConfigName(String key) {
        switch (key) {
            case KEY_NO_CV_DAYS:
                return "岗位无简历预警天数";
            case KEY_MIN_ENTRY_RATE:
                return "最低入场率阈值";
            case KEY_MIN_RESPONSE_RATE:
                return "最低岗位响应率阈值";
            case KEY_MSG_KEEP_DAYS:
                return "站内消息保留天数";
            default:
                return "";
        }
    }

    private String getConfigRemark(String key) {
        switch (key) {
            case KEY_NO_CV_DAYS:
                return "岗位发布后超过该天数无简历投递时触发预警";
            case KEY_MIN_ENTRY_RATE:
                return "入场率低于该阈值时触发预警，取值范围0-1";
            case KEY_MIN_RESPONSE_RATE:
                return "岗位响应率低于该阈值时触发预警，取值范围0-1";
            case KEY_MSG_KEEP_DAYS:
                return "站内消息自动清理的保留天数";
            default:
                return "";
        }
    }

    @Override
    public int getNoCvWarnDays() {
        return getConfigInt(KEY_NO_CV_DAYS, DEFAULT_NO_CV_DAYS);
    }

    @Override
    public double getMinEntryRate() {
        return getConfigDouble(KEY_MIN_ENTRY_RATE, DEFAULT_MIN_ENTRY_RATE);
    }

    @Override
    public double getMinResponseRate() {
        return getConfigDouble(KEY_MIN_RESPONSE_RATE, DEFAULT_MIN_RESPONSE_RATE);
    }

    @Override
    public int getMsgKeepDays() {
        return getConfigInt(KEY_MSG_KEEP_DAYS, DEFAULT_MSG_KEEP_DAYS);
    }

    private int getConfigInt(String key, int defaultValue) {
        SysConfig config = sysConfigService.getOne(new LambdaQueryWrapper<SysConfig>()
                .eq(SysConfig::getConfigKey, key));
        if (config != null && config.getConfigValue() != null) {
            try {
                return Integer.parseInt(config.getConfigValue());
            } catch (NumberFormatException e) {
                return defaultValue;
            }
        }
        return defaultValue;
    }

    private double getConfigDouble(String key, double defaultValue) {
        SysConfig config = sysConfigService.getOne(new LambdaQueryWrapper<SysConfig>()
                .eq(SysConfig::getConfigKey, key));
        if (config != null && config.getConfigValue() != null) {
            try {
                return Double.parseDouble(config.getConfigValue());
            } catch (NumberFormatException e) {
                return defaultValue;
            }
        }
        return defaultValue;
    }
}