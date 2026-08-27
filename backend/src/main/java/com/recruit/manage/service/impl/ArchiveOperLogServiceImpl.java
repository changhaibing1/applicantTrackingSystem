package com.recruit.manage.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.recruit.manage.entity.ArchiveOperLog;
import com.recruit.manage.mapper.ArchiveOperLogMapper;
import com.recruit.manage.service.ArchiveOperLogService;
import org.springframework.stereotype.Service;

/**
 * 归档操作日志表Service实现类（只读）
 * 对应数据库表：archive_oper_log
 * 注意：此表为只读表，仅允许查询操作
 */
@Service
public class ArchiveOperLogServiceImpl extends ServiceImpl<ArchiveOperLogMapper, ArchiveOperLog> implements ArchiveOperLogService {
}