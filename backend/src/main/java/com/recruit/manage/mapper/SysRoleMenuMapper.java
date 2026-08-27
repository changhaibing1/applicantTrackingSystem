package com.recruit.manage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.recruit.manage.entity.SysRoleMenu;
import org.apache.ibatis.annotations.Mapper;

/**
 * 角色菜单关联表Mapper接口
 * 对应数据库表：sys_role_menu
 */
@Mapper
public interface SysRoleMenuMapper extends BaseMapper<SysRoleMenu> {
}
