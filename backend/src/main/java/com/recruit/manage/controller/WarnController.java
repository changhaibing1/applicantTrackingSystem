package com.recruit.manage.controller;

import com.recruit.manage.annotation.RequirePermission;
import com.recruit.manage.common.Result;
import com.recruit.manage.service.WarnConfigService;
import com.recruit.manage.service.WarnMsgService;
import com.recruit.manage.task.WarnTask;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 预警消息控制器
 * 对应API文档模块9，提供预警配置管理和消息查询接口
 * 
 * 接口列表：
 * 1. GET /api/warn/config - 查询预警配置（超级管理员）
 * 2. PUT /api/warn/config - 更新预警配置（超级管理员）
 * 3. GET /api/warn/msg/list - 查询消息列表（行级隔离）
 * 4. PUT /api/warn/msg/{msgId}/read - 标记消息已读
 * 5. GET /api/warn/msg/unreadCount - 获取未读消息数量
 */
@RestController
@RequestMapping("/api/warn")
public class WarnController {

    private final WarnConfigService warnConfigService;
    private final WarnMsgService warnMsgService;

    private final WarnTask warnTask;

    public WarnController(WarnConfigService warnConfigService, WarnMsgService warnMsgService, WarnTask warnTask) {
        this.warnConfigService = warnConfigService;
        this.warnMsgService = warnMsgService;
        this.warnTask = warnTask;
    }

    /**
     * 查询预警配置
     * 
     * 仅超级管理员可访问
     * 
     * @return 预警配置（无简历预警天数、最低入场率阈值、最低响应率阈值、消息保留天数）
     */
    @RequirePermission("config:warn")
    @GetMapping("/config")
    public Result<Object> getWarnConfig() {
        return warnConfigService.getWarnConfig();
    }

    /**
     * 更新预警配置
     * 
     * 仅超级管理员可访问
     * 
     * @param configMap 配置Map，包含要更新的配置项
     * @return 更新结果
     */
    @RequirePermission("config:warn:update")
    @PutMapping("/config")
    public Result<Object> updateWarnConfig(@RequestBody Map<String, Object> configMap) {
        return warnConfigService.updateWarnConfig(configMap);
    }

    /**
     * 查询消息列表
     * 
     * 行级隔离：仅返回当前用户的消息
     * 
     * @param params 查询参数（page, size, readTag: 0未读 1已读）
     * @return 消息列表
     */
    @GetMapping("/msg/list")
    public Result<Object> getMsgList(@RequestParam Map<String, Object> params) {
        return warnMsgService.getMsgList(params);
    }

    /**
     * 标记消息已读
     * 
     * @param msgId 消息ID
     * @return 操作结果
     */
    @PutMapping("/msg/{msgId}/read")
    public Result<Object> markAsRead(@PathVariable Long msgId) {
        return warnMsgService.markAsRead(msgId);
    }

    /**
     * 获取未读消息数量
     * 
     * @return 未读消息数量
     */
    @GetMapping("/msg/unreadCount")
    public Result<Object> getUnreadCount() {
        int count = warnMsgService.getUnreadCount();
        return Result.success(count);
    }

    /**
     * 获取未读消息总数（通知公告 + 预警消息）
     *
     * @return 未读消息总数
     */
    @GetMapping("/msg/totalUnreadCount")
    public Result<Object> getTotalUnreadCount() {
        int count = warnMsgService.getTotalUnreadCount();
        return Result.success(count);
    }

    /**
     * 标记所有消息已读
     *
     * @param params 查询参数（msgType, keyword, startTime, endTime）
     * @return 操作结果
     */
    @PutMapping("/msg/read-all")
    public Result<Object> markAllRead(@RequestParam Map<String, Object> params) {
        return warnMsgService.markAllRead(params);
    }

    /**
     * 手动触发预警扫描任务（用于测试）
     * 
     * @return 操作结果
     */
    @RequirePermission("config:warn")
    @PostMapping("/scan")
    public Result<Object> triggerScan() {
        warnTask.scanWarnData();
        return Result.success("预警扫描任务已触发");
    }

    /**
     * 手动触发消息清理任务（用于测试）
     * 
     * @return 操作结果
     */
    @RequirePermission("config:warn")
    @PostMapping("/clean")
    public Result<Object> triggerClean() {
        warnTask.cleanExpiredMsg();
        return Result.success("消息清理任务已触发");
    }

    /**
     * 查询聚合消息列表（通知公告+预警消息）
     * 统一分页返回，支持按消息类型、标题关键词、时间区间筛选
     *
     * @param params 查询参数（pageNum, pageSize, msgType, keyword, startTime, endTime）
     * @return 聚合消息列表
     */
    @GetMapping("/msg/aggregate")
    public Result<Object> getAggregateMsgList(@RequestParam Map<String, Object> params) {
        return warnMsgService.getAggregateMsgList(params);
    }

    /**
     * 标记聚合消息已读
     *
     * @param type 消息类型（1=通知公告, 2=预警消息）
     * @param id   消息ID
     * @return 操作结果
     */
    @PutMapping("/msg/{type}/{id}/read")
    public Result<Object> markAggregateRead(@PathVariable Integer type, @PathVariable Long id) {
        return warnMsgService.markAggregateRead(type, id);
    }
}