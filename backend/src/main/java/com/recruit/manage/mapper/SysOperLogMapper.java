package com.recruit.manage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.recruit.manage.entity.SysOperLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 当期操作日志表Mapper接口
 * 对应数据库表：sys_oper_log
 */
@Mapper
public interface SysOperLogMapper extends BaseMapper<SysOperLog> {
}