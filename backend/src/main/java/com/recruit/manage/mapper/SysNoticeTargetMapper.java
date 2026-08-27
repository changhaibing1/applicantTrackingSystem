package com.recruit.manage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.recruit.manage.entity.SysNoticeTarget;
import org.apache.ibatis.annotations.Mapper;

/**
 * 公告指定接收人员Mapper接口
 * 对应数据库表：sys_notice_target
 * 提供公告接收人员的基础CRUD操作
 */
@Mapper
public interface SysNoticeTargetMapper extends BaseMapper<SysNoticeTarget> {
}