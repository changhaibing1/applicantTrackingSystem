package com.recruit.manage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.recruit.manage.entity.SysConfig;
import org.apache.ibatis.annotations.Mapper;

/**
 * 系统全局配置表Mapper接口
 * 对应数据库表：sys_config
 */
@Mapper
public interface SysConfigMapper extends BaseMapper<SysConfig> {
}