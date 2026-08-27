package com.recruit.manage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.recruit.manage.entity.ResourcePool;
import org.apache.ibatis.annotations.Mapper;

/**
 * 资源池分类表Mapper接口
 * 对应数据库表：resource_pool
 */
@Mapper
public interface ResourcePoolMapper extends BaseMapper<ResourcePool> {
}