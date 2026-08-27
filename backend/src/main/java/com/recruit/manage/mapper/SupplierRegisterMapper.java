package com.recruit.manage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.recruit.manage.entity.SupplierRegister;
import org.apache.ibatis.annotations.Mapper;

/**
 * 供应商注册申请表Mapper接口
 * 对应数据库表：supplier_register
 */
@Mapper
public interface SupplierRegisterMapper extends BaseMapper<SupplierRegister> {
}