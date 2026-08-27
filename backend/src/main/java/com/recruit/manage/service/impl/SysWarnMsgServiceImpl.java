package com.recruit.manage.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.recruit.manage.entity.SysWarnMsg;
import com.recruit.manage.mapper.SysWarnMsgMapper;
import com.recruit.manage.service.SysWarnMsgService;
import org.springframework.stereotype.Service;

/**
 * 站内预警消息表Service实现类
 * 对应数据库表：sys_warn_msg
 */
@Service
public class SysWarnMsgServiceImpl extends ServiceImpl<SysWarnMsgMapper, SysWarnMsg> implements SysWarnMsgService {
}