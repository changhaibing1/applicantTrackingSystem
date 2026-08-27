package com.recruit.manage.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.recruit.manage.entity.ArchiveOperLog;

/**
 * 归档操作日志表Service接口（只读）
 * 对应数据库表：archive_oper_log
 * 注意：此表为只读表，仅允许查询操作
 */
public interface ArchiveOperLogService extends IService<ArchiveOperLog> {
}