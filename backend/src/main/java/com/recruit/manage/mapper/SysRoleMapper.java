package com.recruit.manage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.recruit.manage.entity.SysRole;
import org.apache.ibatis.annotations.Mapper;

/**
 * 角色表Mapper接口
 * 对应数据库表：sys_role
 */
@Mapper
public interface SysRoleMapper extends BaseMapper<SysRole> {
}