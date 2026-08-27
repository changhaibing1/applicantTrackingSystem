package com.recruit.manage.service;

import com.recruit.manage.common.Result;

import java.util.List;

/**
 * 公告接收用户关联Service接口
 * 提供公告接收用户的关联管理功能
 */
public interface ISysNoticeTargetService {

    /**
     * 批量新增指定接收人
     * 
     * @param noticeId 公告ID
     * @param userIdList 用户ID列表
     * @return 操作结果
     */
    Result<Object> batchSaveTarget(Long noticeId, List<Long> userIdList);

    /**
     * 删除公告全部关联用户
     * 
     * @param noticeId 公告ID
     * @return 操作结果
     */
    Result<Object> deleteByNoticeId(Long noticeId);

    /**
     * 标记公告已读
     * 填充read_time
     * 
     * @param noticeId 公告ID
     * @param userId 用户ID
     * @return 操作结果
     */
    Result<Object> readNotice(Long noticeId, Long userId);

    /**
     * 获取公告接收用户列表
     * 
     * @param noticeId 公告ID
     * @return 接收用户列表
     */
    Result<Object> getTargetUsersByNoticeId(Long noticeId);

    /**
     * 检查用户是否有权限查看公告
     * 
     * @param noticeId 公告ID
     * @param userId 用户ID
     * @return 是否有权限
     */
    boolean hasPermission(Long noticeId, Long userId);
}