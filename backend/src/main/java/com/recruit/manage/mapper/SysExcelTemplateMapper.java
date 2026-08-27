package com.recruit.manage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.recruit.manage.entity.SysExcelTemplate;
import org.apache.ibatis.annotations.Mapper;

/**
 * Excel模板配置Mapper接口
 * 对应数据库表：sys_excel_template
 */
@Mapper
public interface SysExcelTemplateMapper extends BaseMapper<SysExcelTemplate> {
}