package com.recruit.manage.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.recruit.manage.entity.SysExcelTemplate;
import com.recruit.manage.mapper.SysExcelTemplateMapper;
import com.recruit.manage.service.SysExcelTemplateService;
import org.springframework.stereotype.Service;

/**
 * Excel模板配置表Service实现类
 * 对应数据库表：sys_excel_template
 */
@Service
public class SysExcelTemplateServiceImpl extends ServiceImpl<SysExcelTemplateMapper, SysExcelTemplate> implements SysExcelTemplateService {
}