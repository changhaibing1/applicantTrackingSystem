package com.recruit.manage.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.recruit.manage.entity.SysOperLog;
import com.recruit.manage.mapper.SysOperLogMapper;
import com.recruit.manage.service.SysOperLogService;
import org.springframework.stereotype.Service;

/**
 * 当期操作日志表Service实现类
 * 对应数据库表：sys_oper_log
 */
@Service
public class SysOperLogServiceImpl extends ServiceImpl<SysOperLogMapper, SysOperLog> implements SysOperLogService {
}