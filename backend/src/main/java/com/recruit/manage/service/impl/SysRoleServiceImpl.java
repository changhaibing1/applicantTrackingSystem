package com.recruit.manage.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.recruit.manage.entity.SysRole;
import com.recruit.manage.mapper.SysRoleMapper;
import com.recruit.manage.service.SysRoleService;
import org.springframework.stereotype.Service;

/**
 * 角色表Service实现类
 * 对应数据库表：sys_role
 */
@Service
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements SysRoleService {
}