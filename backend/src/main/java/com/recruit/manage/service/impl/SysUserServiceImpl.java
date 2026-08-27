package com.recruit.manage.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.recruit.manage.entity.SysUser;
import com.recruit.manage.mapper.SysUserMapper;
import com.recruit.manage.service.SysUserService;
import org.springframework.stereotype.Service;

/**
 * 用户表Service实现类
 * 对应数据库表：sys_user
 */
@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {
}