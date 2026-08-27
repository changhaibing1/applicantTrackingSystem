package com.recruit.manage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 站内预警消息表
 * 对应数据库表：sys_warn_msg
 */
@Data
@TableName("sys_warn_msg")
public class SysWarnMsg {

    /**
     * 消息ID
     */
    @TableId(type = IdType.AUTO)
    private Long msgId;

    /**
     * 接收用户ID
     */
    private Long receiveUserId;

    /**
     * 供应商ID（用于行级数据隔离）
     */
    private Long supplierId;

    /**
     * 消息标题
     */
    private String msgTitle;

    /**
     * 消息内容
     */
    private String msgContent;

    /**
     * 0未读 1已读
     */
    private Integer readTag;

    /**
     * 消息过期清理时间
     */
    private LocalDateTime expireTime;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}