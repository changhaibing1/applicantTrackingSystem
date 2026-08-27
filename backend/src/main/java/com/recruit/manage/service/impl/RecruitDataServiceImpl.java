package com.recruit.manage.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.recruit.manage.entity.RecruitData;
import com.recruit.manage.mapper.RecruitDataMapper;
import com.recruit.manage.service.RecruitDataService;
import org.springframework.stereotype.Service;

/**
 * 当期招聘填报主表Service实现类
 * 对应数据库表：recruit_data
 */
@Service
public class RecruitDataServiceImpl extends ServiceImpl<RecruitDataMapper, RecruitData> implements RecruitDataService {
}