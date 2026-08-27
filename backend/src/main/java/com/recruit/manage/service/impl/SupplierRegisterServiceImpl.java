package com.recruit.manage.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.recruit.manage.entity.SupplierRegister;
import com.recruit.manage.mapper.SupplierRegisterMapper;
import com.recruit.manage.service.SupplierRegisterService;
import org.springframework.stereotype.Service;

/**
 * 供应商注册申请表Service实现类
 * 对应数据库表：supplier_register
 */
@Service
public class SupplierRegisterServiceImpl extends ServiceImpl<SupplierRegisterMapper, SupplierRegister> implements SupplierRegisterService {
}