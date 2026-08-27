package com.recruit.manage.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 公告接收用户VO
 */
@Data
public class NoticeTargetVO {

    /**
     * 关联ID
     */
    private Long id;

    /**
     * 公告ID
     */
    private Long noticeId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户名
     */
    private String username;

    /**
     * 阅读状态：0未读，1已读
     */
    private Integer readStatus;

    /**
     * 阅读状态描述
     */
    private String readStatusDesc;

    /**
     * 读取时间
     */
    private LocalDateTime readTime;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}