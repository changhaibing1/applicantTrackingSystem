package com.recruit.manage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 通知公告主表
 * 对应数据库表：sys_notice
 * 存储系统消息和通知公告信息，支持全体用户和指定用户接收
 */
@Data
@TableName("sys_notice")
public class SysNotice {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 消息类型：1-系统消息，2-通知公告
     */
    @TableField("msg_type")
    private Integer msgType;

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
    @TableField("receive_type")
    private Integer receiveType;

    /**
     * 优先级：1-高，2-中，3-低
     */
    private Integer priority;

    /**
     * 是否置顶：0否，1是
     */
    @TableField("is_top")
    private Integer isTop;

    /**
     * 公告分类
     */
    @TableField("notice_category")
    private String noticeCategory;

    /**
     * 是否审批：0否，1是
     */
    @TableField("is_audit")
    private Integer isAudit;

    /**
     * 公告模版ID
     */
    @TableField("template_id")
    private Long templateId;

    /**
     * 通告附件，多个逗号分隔文件地址
     */
    private String attachment;

    /**
     * 发布人ID
     */
    @TableField("publish_user_id")
    private Long publishUserId;

    /**
     * 发布人名称
     */
    @TableField("publish_user_name")
    private String publishUserName;

    /**
     * 指定接收供应商ID集合，多个逗号分隔
     */
    @TableField("notice_receiver_ids")
    private String noticeReceiverIds;

    /**
     * 发布状态：0草稿，1已发布，2已撤销
     */
    @TableField("publish_status")
    private Integer publishStatus;

    /**
     * 发布时间
     */
    @TableField("publish_time")
    private LocalDateTime publishTime;

    /**
     * 撤销时间
     */
    @TableField("cancel_time")
    private LocalDateTime cancelTime;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField("update_time")
    private LocalDateTime updateTime;

    /**
     * 逻辑删除：0正常，1删除
     */
    @TableLogic
    @TableField("deleted")
    private Integer deleted;
}