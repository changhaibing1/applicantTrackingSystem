package com.recruit.manage.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.recruit.manage.entity.ArchiveRecruitData;
import com.recruit.manage.mapper.ArchiveRecruitDataMapper;
import com.recruit.manage.service.ArchiveRecruitDataService;
import org.springframework.stereotype.Service;

/**
 * 归档招聘数据表Service实现类（只读）
 * 对应数据库表：archive_recruit_data
 * 注意：此表为只读表，仅允许查询操作
 */
@Service
public class ArchiveRecruitDataServiceImpl extends ServiceImpl<ArchiveRecruitDataMapper, ArchiveRecruitData> implements ArchiveRecruitDataService {
}