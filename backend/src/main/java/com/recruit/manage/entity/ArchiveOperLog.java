package com.recruit.manage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 归档操作日志表（只读）
 * 对应数据库表：archive_oper_log
 * 注意：此表为只读表，满1年自动迁移归档日志，仅允许查询
 */
@Data
@TableName("archive_oper_log")
public class ArchiveOperLog {

    /**
     * 日志ID
     */
    @TableId(type = IdType.AUTO)
    private Long logId;

    /**
     * 操作人ID
     */
    private Long operUserId;

    /**
     * 操作人账号
     */
    private String operUsername;

    /**
     * 操作IP
     */
    private String operIp;

    /**
     * 操作类型：登录/新增/修改/删除/导入/导出
     */
    private String operType;

    /**
     * 操作模块：供应商管理/岗位管理/合同管理/招聘填报/系统管理等
     */
    private String operModule;

    /**
     * 操作描述
     */
    private String operContent;

    /**
     * 操作结果：成功/失败
     */
    private String operResult;

    /**
     * 变更前JSON
     */
    private String beforeData;

    /**
     * 变更后JSON
     */
    private String afterData;

    /**
     * 异常报错信息
     */
    private String errorMsg;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 0当期 1已归档
     */
    private Integer archiveTag;
}