package com.recruit.manage.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * 通知公告查询DTO
 * 用于分页查询公告的入参
 */
@Data
public class NoticeQuery {

    /**
     * 当前页码
     */
    private Integer pageNum;

    /**
     * 每页条数
     */
    private Integer pageSize;

    /**
     * 消息类型：1-系统消息，2-通知公告
     */
    private Integer msgType;

    /**
     * 通告标题（模糊查询）
     */
    private String title;

    /**
     * 发布状态：0草稿，1已发布，2已撤销
     */
    private Integer publishStatus;

    /**
     * 接收用户：1-全体用户，2-指定用户
     */
    private Integer receiveType;

    /**
     * 发布人ID
     */
    private Long publishUserId;

    /**
     * 开始时间（日期格式：yyyy-MM-dd）
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate startTime;

    /**
     * 结束时间（日期格式：yyyy-MM-dd）
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate endTime;
}