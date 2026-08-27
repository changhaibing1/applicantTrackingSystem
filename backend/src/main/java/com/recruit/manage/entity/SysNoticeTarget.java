package com.recruit.manage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 公告指定接收人员表
 * 对应数据库表：sys_notice_target
 * 当receive_type=2指定用户时，存储公告接收人及阅读状态
 */
@Data
@TableName("sys_notice_target")
public class SysNoticeTarget {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 公告ID
     */
    @TableField("notice_id")
    private Long noticeId;

    /**
     * 接收用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 阅读状态：0未读，1已读
     */
    @TableField("read_status")
    private Integer readStatus;

    /**
     * 读取时间
     */
    @TableField("read_time")
    private LocalDateTime readTime;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private LocalDateTime createTime;
}