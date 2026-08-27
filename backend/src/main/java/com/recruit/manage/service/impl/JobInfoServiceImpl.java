package com.recruit.manage.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.recruit.manage.entity.JobInfo;
import com.recruit.manage.mapper.JobInfoMapper;
import com.recruit.manage.service.JobInfoService;
import org.springframework.stereotype.Service;

/**
 * 岗位基础信息表Service实现类
 * 对应数据库表：job_info
 */
@Service
public class JobInfoServiceImpl extends ServiceImpl<JobInfoMapper, JobInfo> implements JobInfoService {
}