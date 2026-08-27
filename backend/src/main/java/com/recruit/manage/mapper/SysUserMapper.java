package com.recruit.manage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.recruit.manage.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户表Mapper接口
 * 对应数据库表：sys_user
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {
}