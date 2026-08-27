package com.recruit.manage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.recruit.manage.entity.SupplierInfo;
import org.apache.ibatis.annotations.Mapper;

/**
 * 供应商信息表Mapper接口
 * 对应数据库表：supplier_info
 */
@Mapper
public interface SupplierInfoMapper extends BaseMapper<SupplierInfo> {
}