package com.recruit.manage.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.recruit.manage.entity.SysMenu;
import com.recruit.manage.mapper.SysMenuMapper;
import com.recruit.manage.service.SysMenuService;
import org.springframework.stereotype.Service;

/**
 * 菜单权限表Service实现类
 * 对应数据库表：sys_menu
 */
@Service
public class SysMenuServiceImpl extends ServiceImpl<SysMenuMapper, SysMenu> implements SysMenuService {
}