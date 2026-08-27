package com.recruit.manage.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.recruit.manage.entity.ArchiveRecruitData;

/**
 * 归档招聘数据表Service接口（只读）
 * 对应数据库表：archive_recruit_data
 * 注意：此表为只读表，仅允许查询操作
 */
public interface ArchiveRecruitDataService extends IService<ArchiveRecruitData> {
}