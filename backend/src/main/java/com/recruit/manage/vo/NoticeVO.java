package com.recruit.manage.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 通知公告VO
 * 用于返回公告详情
 */
@Data
public class NoticeVO {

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
     * 是否审批：0否，1是
     */
    private Integer isAudit;

    /**
     * 公告模版ID
     */
    private Long templateId;

    /**
     * 通告附件，多个逗号分隔文件地址
     */
    private String attachment;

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
     * 撤销时间
     */
    private LocalDateTime cancelTime;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 接收用户列表
     */
    private List<NoticeTargetVO> targetUsers;

    /**
     * 指定接收供应商ID集合，多个逗号分隔
     */
    private String noticeReceiverIds;

    /**
     * 指定接收供应商名称列表（用于详情展示）
     */
    private List<String> receiverNames;
}