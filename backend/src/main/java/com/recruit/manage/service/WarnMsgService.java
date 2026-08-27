package com.recruit.manage.service;

import com.recruit.manage.common.Result;

import java.util.Map;

/**
 * 预警消息服务接口
 * 对应API文档模块9，提供站内预警消息的查询和管理功能
 * 
 * 核心功能：
 * 1. 消息列表查询（行级隔离，仅接收人可见）
 * 2. 标记消息已读
 * 3. 发送预警消息（供定时任务调用）
 * 4. 清理过期消息（供定时任务调用）
 */
public interface WarnMsgService {

    /**
     * 查询消息列表
     * 
     * 行级隔离：仅返回当前用户的消息
     * 
     * @param params 查询参数（page, size, readTag: 0未读 1已读）
     * @return 消息列表
     */
    Result<Object> getMsgList(Map<String, Object> params);

    /**
     * 标记消息已读
     * 
     * @param msgId 消息ID
     * @return 操作结果
     */
    Result<Object> markAsRead(Long msgId);

    /**
     * 发送预警消息（使用当前用户上下文的supplierId）
     * 
     * @param receiveUserId 接收用户ID
     * @param msgTitle 消息标题
     * @param msgContent 消息内容
     * @param expireDays 过期天数
     */
    void sendWarnMsg(Long receiveUserId, String msgTitle, String msgContent, int expireDays);

    /**
     * 发送预警消息（指定supplierId，用于定时任务）
     * 
     * @param receiveUserId 接收用户ID
     * @param supplierId 供应商ID（用于行级数据隔离）
     * @param msgTitle 消息标题
     * @param msgContent 消息内容
     * @param expireDays 过期天数
     */
    void sendWarnMsg(Long receiveUserId, Long supplierId, String msgTitle, String msgContent, int expireDays);

    /**
     * 清理过期消息
     * 
     * 删除expireTime小于当前时间的消息
     */
    void cleanExpiredMsg();

    /**
     * 获取未读消息数量
     * 
     * @return 未读消息数量
     */
    int getUnreadCount();

    /**
     * 获取未读消息总数（通知公告 + 预警消息）
     *
     * @return 未读消息总数
     */
    int getTotalUnreadCount();

    /**
     * 标记所有消息已读
     *
     * @param params 查询参数（msgType, keyword, startTime, endTime）
     * @return 操作结果
     */
    Result<Object> markAllRead(Map<String, Object> params);

    /**
     * 获取聚合消息列表（通知公告+预警消息）
     * 统一分页返回，支持按消息类型、标题关键词、时间区间筛选
     *
     * @param params 查询参数（pageNum, pageSize, msgType, keyword, startTime, endTime）
     * @return 聚合消息列表
     */
    Result<Object> getAggregateMsgList(Map<String, Object> params);

    /**
     * 标记聚合消息已读
     *
     * @param type 消息类型（1=通知公告, 2=预警消息）
     * @param id   消息ID
     * @return 操作结果
     */
    Result<Object> markAggregateRead(Integer type, Long id);
}