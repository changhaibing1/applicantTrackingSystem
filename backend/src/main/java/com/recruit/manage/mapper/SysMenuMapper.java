package com.recruit.manage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.recruit.manage.entity.SysMenu;
import org.apache.ibatis.annotations.Mapper;

/**
 * 菜单权限表Mapper接口
 * 对应数据库表：sys_menu
 */
@Mapper
public interface SysMenuMapper extends BaseMapper<SysMenu> {
}