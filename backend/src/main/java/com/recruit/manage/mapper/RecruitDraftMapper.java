package com.recruit.manage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.recruit.manage.entity.RecruitDraft;
import org.apache.ibatis.annotations.Mapper;

/**
 * 填报草稿表Mapper接口
 * 对应数据库表：recruit_draft
 */
@Mapper
public interface RecruitDraftMapper extends BaseMapper<RecruitDraft> {
}