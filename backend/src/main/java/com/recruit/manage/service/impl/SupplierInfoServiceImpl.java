package com.recruit.manage.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.recruit.manage.entity.SupplierInfo;
import com.recruit.manage.mapper.SupplierInfoMapper;
import com.recruit.manage.service.SupplierInfoService;
import org.springframework.stereotype.Service;

/**
 * 供应商信息表Service实现类
 * 对应数据库表：supplier_info
 */
@Service
public class SupplierInfoServiceImpl extends ServiceImpl<SupplierInfoMapper, SupplierInfo> implements SupplierInfoService {
}