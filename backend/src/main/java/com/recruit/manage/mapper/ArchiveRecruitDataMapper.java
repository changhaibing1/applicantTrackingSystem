package com.recruit.manage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.recruit.manage.entity.ArchiveRecruitData;
import org.apache.ibatis.annotations.Mapper;

/**
 * 归档招聘数据表Mapper接口（只读）
 * 对应数据库表：archive_recruit_data
 * 注意：此表为只读表，仅允许查询操作
 */
@Mapper
public interface ArchiveRecruitDataMapper extends BaseMapper<ArchiveRecruitData> {
}