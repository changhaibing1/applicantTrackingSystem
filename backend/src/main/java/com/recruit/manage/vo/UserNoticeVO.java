package com.recruit.manage.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户公告VO
 * 用于返回用户可查看的公告列表
 */
@Data
public class UserNoticeVO {

    /**
     * 公告ID
     */
    private Long id;

    /**
     * 消息类型：1-系统消息，2-通知公告
     */
    private Integer msgType;

    /**
     * 消息类型描述
     */
    private String msgTypeDesc;

    /**
     * 通告标题
     */
    private String title;

    /**
     * 通告摘要
     */
    private String summary;

    /**
     * 通告富文本内容
     */
    private String content;

    /**
     * 接收用户：1-全体用户，2-指定用户
     */
    private Integer receiveType;

    /**
     * 接收用户描述
     */
    private String receiveTypeDesc;

    /**
     * 优先级：1-高，2-中，3-低
     */
    private Integer priority;

    /**
     * 优先级描述
     */
    private String priorityDesc;

    /**
     * 是否置顶：0否，1是
     */
    private Integer isTop;

    /**
     * 公告分类
     */
    private String noticeCategory;

    /**
     * 发布人ID
     */
    private Long publishUserId;

    /**
     * 发布人名称
     */
    private String publishUserName;

    /**
     * 发布状态：0草稿，1已发布，2已撤销
     */
    private Integer publishStatus;

    /**
     * 发布状态描述
     */
    private String publishStatusDesc;

    /**
     * 发布时间
     */
    private LocalDateTime publishTime;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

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
}