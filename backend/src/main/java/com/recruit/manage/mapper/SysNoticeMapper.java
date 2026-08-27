package com.recruit.manage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.recruit.manage.entity.SysNotice;
import org.apache.ibatis.annotations.Mapper;

/**
 * 通知公告Mapper接口
 * 对应数据库表：sys_notice
 * 提供通知公告的基础CRUD操作
 */
@Mapper
public interface SysNoticeMapper extends BaseMapper<SysNotice> {
}