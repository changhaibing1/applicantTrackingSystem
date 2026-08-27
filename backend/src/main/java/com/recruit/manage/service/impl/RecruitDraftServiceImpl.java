package com.recruit.manage.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.recruit.manage.entity.RecruitDraft;
import com.recruit.manage.mapper.RecruitDraftMapper;
import com.recruit.manage.service.RecruitDraftService;
import org.springframework.stereotype.Service;

/**
 * 填报草稿表Service实现类
 * 对应数据库表：recruit_draft
 */
@Service
public class RecruitDraftServiceImpl extends ServiceImpl<RecruitDraftMapper, RecruitDraft> implements RecruitDraftService {
}