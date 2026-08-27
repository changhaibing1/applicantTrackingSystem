package com.recruit.manage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.recruit.manage.entity.SysUserRole;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户角色关联表Mapper接口
 * 对应数据库表：sys_user_role
 */
@Mapper
public interface SysUserRoleMapper extends BaseMapper<SysUserRole> {
}