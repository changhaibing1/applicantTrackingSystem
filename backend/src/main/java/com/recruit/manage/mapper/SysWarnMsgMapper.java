package com.recruit.manage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.recruit.manage.entity.SysWarnMsg;
import org.apache.ibatis.annotations.Mapper;

/**
 * 站内预警消息表Mapper接口
 * 对应数据库表：sys_warn_msg
 */
@Mapper
public interface SysWarnMsgMapper extends BaseMapper<SysWarnMsg> {
}