package com.recruit.manage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.recruit.manage.entity.JobInfo;
import org.apache.ibatis.annotations.Mapper;

/**
 * 岗位信息表Mapper接口
 * 对应数据库表：job_info
 */
@Mapper
public interface JobInfoMapper extends BaseMapper<JobInfo> {
}