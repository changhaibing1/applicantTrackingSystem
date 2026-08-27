package com.recruit.manage.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.recruit.manage.entity.SysUserRole;
import com.recruit.manage.mapper.SysUserRoleMapper;
import com.recruit.manage.service.SysUserRoleService;
import org.springframework.stereotype.Service;

/**
 * 用户角色关联表Service实现类
 * 对应数据库表：sys_user_role
 */
@Service
public class SysUserRoleServiceImpl extends ServiceImpl<SysUserRoleMapper, SysUserRole> implements SysUserRoleService {
}