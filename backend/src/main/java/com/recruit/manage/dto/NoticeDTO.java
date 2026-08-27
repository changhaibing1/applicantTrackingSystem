package com.recruit.manage.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 通知公告DTO
 * 用于新增、修改公告的入参
 */
@Data
public class NoticeDTO {

    /**
     * 公告ID（修改时必填）
     */
    private Long id;

    /**
     * 消息类型：1-系统消息，2-通知公告
     */
    @NotNull(message = "消息类型不能为空")
    private Integer msgType;

    /**
     * 通告标题
     */
    @NotBlank(message = "通告标题不能为空")
    private String title;

    /**
     * 通告摘要
     */
    @NotBlank(message = "通告摘要不能为空")
    private String summary;

    /**
     * 通告富文本内容
     */
    private String content;

    /**
     * 接收用户：1-全体用户，2-指定用户
     */
    @NotNull(message = "接收用户类型不能为空")
    private Integer receiveType;

    /**
     * 优先级：1-高，2-中，3-低
     */
    @NotNull(message = "优先级不能为空")
    private Integer priority;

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
     * 指定接收用户ID列表（receiveType=2时必填）
     */
    private List<Long> userIdList;

    /**
     * 指定接收供应商ID集合，多个逗号分隔字符串
     */
    private String noticeReceiverIds;
}