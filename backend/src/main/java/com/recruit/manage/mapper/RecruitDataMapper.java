package com.recruit.manage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.recruit.manage.entity.RecruitData;
import org.apache.ibatis.annotations.Mapper;

/**
 * 当期招聘填报主表Mapper接口
 * 对应数据库表：recruit_data
 */
@Mapper
public interface RecruitDataMapper extends BaseMapper<RecruitData> {
}