package com.recruit.manage.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.recruit.manage.entity.ContractInfo;
import com.recruit.manage.mapper.ContractInfoMapper;
import com.recruit.manage.service.ContractInfoService;
import org.springframework.stereotype.Service;

/**
 * 供应商合同表Service实现类
 * 对应数据库表：contract_info
 */
@Service
public class ContractInfoServiceImpl extends ServiceImpl<ContractInfoMapper, ContractInfo> implements ContractInfoService {
}