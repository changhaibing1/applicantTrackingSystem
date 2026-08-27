package com.recruit.manage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.recruit.manage.common.BusinessException;
import com.recruit.manage.common.Result;
import com.recruit.manage.entity.ContractInfo;
import com.recruit.manage.entity.JobInfo;
import com.recruit.manage.entity.RecruitData;
import com.recruit.manage.entity.ResourcePool;
import com.recruit.manage.entity.SupplierInfo;
import com.recruit.manage.entity.SysOperLog;
import com.recruit.manage.mapper.ContractInfoMapper;
import com.recruit.manage.mapper.JobInfoMapper;
import com.recruit.manage.mapper.RecruitDataMapper;
import com.recruit.manage.mapper.ResourcePoolMapper;
import com.recruit.manage.mapper.SupplierInfoMapper;
import com.recruit.manage.service.AdminRecruitService;
import com.recruit.manage.service.SysOperLogService;
import com.recruit.manage.utils.CurrentUserContext;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 甲方管理员全局数据维护服务实现类
 * 对应API文档模块13，提供超级管理员对招聘数据的全局维护能力
 * 
 * 核心功能：
 * 1. 全局修改填报数据 - 可修改任意供应商的已提交数据，绕过行级隔离
 * 2. 删除填报数据 - 删除指定的填报数据，绕过行级隔离
 * 3. 批量修正数据 - 批量修改多条填报数据
 * 
 * 特性：
 * - 仅超级管理员可访问
 * - 绕过行级数据隔离，可操作所有供应商数据
 * - 所有操作完整记录操作日志，留存变更前后数据
 * - 修改前执行数值校验：简历投递量 ≥ 企划初筛通过量 ≥ 用人复筛通过量 ≥ 面试通过人数 ≥ 实际入场人数
 */
@Service
public class AdminRecruitServiceImpl implements AdminRecruitService {

    private static final Logger logger = LoggerFactory.getLogger(AdminRecruitServiceImpl.class);

    private final RecruitDataMapper recruitDataMapper;
    private final SysOperLogService sysOperLogService;
    private final ObjectMapper objectMapper;

    private final JobInfoMapper jobInfoMapper;
    private final SupplierInfoMapper supplierInfoMapper;
    private final ContractInfoMapper contractInfoMapper;
    private final ResourcePoolMapper resourcePoolMapper;

    public AdminRecruitServiceImpl(RecruitDataMapper recruitDataMapper, 
                                   SysOperLogService sysOperLogService,
                                   ObjectMapper objectMapper,
                                   JobInfoMapper jobInfoMapper,
                                   SupplierInfoMapper supplierInfoMapper,
                                   ContractInfoMapper contractInfoMapper,
                                   ResourcePoolMapper resourcePoolMapper) {
        this.recruitDataMapper = recruitDataMapper;
        this.sysOperLogService = sysOperLogService;
        this.objectMapper = objectMapper;
        this.jobInfoMapper = jobInfoMapper;
        this.supplierInfoMapper = supplierInfoMapper;
        this.contractInfoMapper = contractInfoMapper;
        this.resourcePoolMapper = resourcePoolMapper;
    }

    @Override
    @Transactional
    public Result<Object> createRecruitData(RecruitData data) {
        if (data.getSupplierId() == null) {
            return Result.fail("供应商ID不能为空");
        }

        Long jobId = data.getJobId();
        if (jobId == null && data.getJobCode() != null && !data.getJobCode().trim().isEmpty()) {
            JobInfo job = jobInfoMapper.selectOne(new LambdaQueryWrapper<JobInfo>()
                    .eq(JobInfo::getJobCode, data.getJobCode().trim()));
            if (job == null) {
                return Result.fail("岗位编码不存在");
            }
            jobId = job.getJobId();
        }

        if (jobId == null) {
            return Result.fail("岗位ID不能为空");
        }
        data.setJobId(jobId);

        if (data.getContractNo() != null && !data.getContractNo().trim().isEmpty()) {
            ContractInfo contract = contractInfoMapper.selectOne(new LambdaQueryWrapper<ContractInfo>()
                    .eq(ContractInfo::getContractNo, data.getContractNo().trim()));
            if (contract == null) {
                return Result.fail("合同编号不存在");
            }
            data.setContractId(contract.getContractId());
        }

        if (data.getResourcePoolCategory() != null && !data.getResourcePoolCategory().trim().isEmpty()) {
            ResourcePool pool = resourcePoolMapper.selectOne(new LambdaQueryWrapper<ResourcePool>()
                    .eq(ResourcePool::getPoolName, data.getResourcePoolCategory().trim()));
            if (pool == null) {
                return Result.fail("资源池类型不存在");
            }
        }

        validateRecruitData(data.getSendCvNum(), data.getPlanPassNum(), data.getDeptPassNum(),
                data.getInterviewPassNum(), data.getEntryNum());

        LambdaQueryWrapper<RecruitData> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecruitData::getSupplierId, data.getSupplierId())
                .eq(RecruitData::getJobId, jobId)
                .eq(RecruitData::getArchiveTag, 0);

        RecruitData existing = recruitDataMapper.selectOne(wrapper);
        if (existing != null) {
            return Result.fail("该供应商该岗位已有招聘数据，如需修改请使用修改接口");
        }

        data.setCreateUser(CurrentUserContext.getUserId());
        data.setArchiveTag(0);
        data.setCreateTime(LocalDateTime.now());
        data.setUpdateTime(LocalDateTime.now());
        recruitDataMapper.insert(data);

        saveOperLog("新增招聘数据", null, toJson(data));

        logger.info("新增招聘数据成功 - 供应商ID: {}, 岗位ID: {}", data.getSupplierId(), jobId);

        Map<String, Object> result = new HashMap<>();
        result.put("dataId", data.getDataId());
        return Result.success(result);
    }

    @Override
    @Transactional
    public Result<Object> updateRecruitData(Long dataId, RecruitData data) {
        RecruitData existing = recruitDataMapper.selectById(dataId);
        if (existing == null) {
            return Result.fail("数据不存在");
        }

        if (existing.getArchiveTag() != null && existing.getArchiveTag() == 1) {
            return Result.fail("已归档数据不允许修改");
        }

        String beforeData = toJson(existing);

        validateRecruitData(data.getSendCvNum(), data.getPlanPassNum(), data.getDeptPassNum(),
                data.getInterviewPassNum(), data.getEntryNum());

        if (data.getSupplierId() != null) {
            existing.setSupplierId(data.getSupplierId());
        }
        
        if (data.getJobId() != null) {
            existing.setJobId(data.getJobId());
        } else if (data.getJobCode() != null && !data.getJobCode().trim().isEmpty()) {
            JobInfo job = jobInfoMapper.selectOne(new LambdaQueryWrapper<JobInfo>()
                    .eq(JobInfo::getJobCode, data.getJobCode().trim()));
            if (job == null) {
                return Result.fail("岗位编码不存在");
            }
            existing.setJobId(job.getJobId());
        }
        if (data.getContractNo() != null && !data.getContractNo().trim().isEmpty()) {
            ContractInfo contract = contractInfoMapper.selectOne(new LambdaQueryWrapper<ContractInfo>()
                    .eq(ContractInfo::getContractNo, data.getContractNo().trim()));
            if (contract == null) {
                return Result.fail("合同编号不存在");
            }
            existing.setContractId(contract.getContractId());
            existing.setContractNo(data.getContractNo().trim());
        } else if (data.getContractId() != null) {
            existing.setContractId(data.getContractId());
            ContractInfo contract = contractInfoMapper.selectById(data.getContractId());
            if (contract != null) {
                existing.setContractNo(contract.getContractNo());
            }
        }
        if (data.getResourcePoolCategory() != null) {
            if (!data.getResourcePoolCategory().trim().isEmpty()) {
                ResourcePool pool = resourcePoolMapper.selectOne(new LambdaQueryWrapper<ResourcePool>()
                        .eq(ResourcePool::getPoolName, data.getResourcePoolCategory().trim()));
                if (pool == null) {
                    return Result.fail("资源池类型不存在");
                }
            }
            existing.setResourcePoolCategory(data.getResourcePoolCategory().trim());
        }
        if (data.getSendCvNum() != null) {
            existing.setSendCvNum(data.getSendCvNum());
        }
        if (data.getPlanPassNum() != null) {
            existing.setPlanPassNum(data.getPlanPassNum());
        }
        if (data.getDeptPassNum() != null) {
            existing.setDeptPassNum(data.getDeptPassNum());
        }
        if (data.getInterviewDay() != null) {
            existing.setInterviewDay(data.getInterviewDay());
        }
        if (data.getInterviewPassNum() != null) {
            existing.setInterviewPassNum(data.getInterviewPassNum());
        }
        if (data.getEntryNum() != null) {
            existing.setEntryNum(data.getEntryNum());
        }
        if (data.getRemark() != null) {
            existing.setRemark(data.getRemark());
        }
        existing.setUpdateTime(LocalDateTime.now());

        recruitDataMapper.updateById(existing);

        String afterData = toJson(existing);

        saveOperLog("全局修改招聘数据", beforeData, afterData);

        logger.info("全局修改招聘数据成功 - 数据ID: {}, 供应商ID: {}", dataId, existing.getSupplierId());

        return Result.success("数据修改成功");
    }

    @Override
    @Transactional
    public Result<Object> deleteRecruitData(Long dataId) {
        RecruitData existing = recruitDataMapper.selectById(dataId);
        if (existing == null) {
            return Result.fail("数据不存在");
        }

        if (existing.getArchiveTag() != null && existing.getArchiveTag() == 1) {
            return Result.fail("已归档数据不允许删除");
        }

        String beforeData = toJson(existing);

        recruitDataMapper.deleteById(dataId);

        saveOperLog("删除招聘数据", beforeData, null);

        logger.info("删除招聘数据成功 - 数据ID: {}, 供应商ID: {}", dataId, existing.getSupplierId());

        return Result.success("数据删除成功");
    }

    @Override
    @Transactional
    public Result<Object> batchUpdateRecruitData(List<Map<String, Object>> batchData) {
        int successCount = 0;
        int failCount = 0;
        List<Map<String, Object>> failDetails = new ArrayList<>();

        for (Map<String, Object> item : batchData) {
            Object dataIdObj = item.get("dataId");
            if (dataIdObj == null) {
                failCount++;
                failDetails.add(Map.of(
                        "dataId", "null",
                        "error", "dataId不能为空"
                ));
                continue;
            }

            Long dataId;
            try {
                dataId = Long.parseLong(dataIdObj.toString());
            } catch (NumberFormatException e) {
                failCount++;
                failDetails.add(Map.of(
                        "dataId", dataIdObj.toString(),
                        "error", "dataId格式错误"
                ));
                continue;
            }

            RecruitData existing = recruitDataMapper.selectById(dataId);
            if (existing == null) {
                failCount++;
                failDetails.add(Map.of(
                        "dataId", dataId,
                        "error", "数据不存在"
                ));
                continue;
            }

            if (existing.getArchiveTag() != null && existing.getArchiveTag() == 1) {
                failCount++;
                failDetails.add(Map.of(
                        "dataId", dataId,
                        "error", "已归档数据不允许修改"
                ));
                continue;
            }

            String beforeData = toJson(existing);

            RecruitData updateData = new RecruitData();
            try {
                if (item.containsKey("sendCvNum")) {
                    updateData.setSendCvNum(Integer.parseInt(item.get("sendCvNum").toString()));
                }
                if (item.containsKey("planPassNum")) {
                    updateData.setPlanPassNum(Integer.parseInt(item.get("planPassNum").toString()));
                }
                if (item.containsKey("deptPassNum")) {
                    updateData.setDeptPassNum(Integer.parseInt(item.get("deptPassNum").toString()));
                }
                if (item.containsKey("interviewDay")) {
                    updateData.setInterviewDay(Integer.parseInt(item.get("interviewDay").toString()));
                }
                if (item.containsKey("interviewPassNum")) {
                    updateData.setInterviewPassNum(Integer.parseInt(item.get("interviewPassNum").toString()));
                }
                if (item.containsKey("entryNum")) {
                    updateData.setEntryNum(Integer.parseInt(item.get("entryNum").toString()));
                }
                if (item.containsKey("remark")) {
                    updateData.setRemark(item.get("remark").toString());
                }
                if (item.containsKey("resourcePoolCategory")) {
                    String poolCategory = item.get("resourcePoolCategory").toString();
                    if (!poolCategory.trim().isEmpty()) {
                        ResourcePool pool = resourcePoolMapper.selectOne(new LambdaQueryWrapper<ResourcePool>()
                                .eq(ResourcePool::getPoolName, poolCategory.trim()));
                        if (pool == null) {
                            throw new BusinessException("资源池类型不存在");
                        }
                    }
                    updateData.setResourcePoolCategory(poolCategory.trim());
                }

                validateRecruitData(updateData.getSendCvNum() != null ? updateData.getSendCvNum() : existing.getSendCvNum(),
                        updateData.getPlanPassNum() != null ? updateData.getPlanPassNum() : existing.getPlanPassNum(),
                        updateData.getDeptPassNum() != null ? updateData.getDeptPassNum() : existing.getDeptPassNum(),
                        updateData.getInterviewPassNum() != null ? updateData.getInterviewPassNum() : existing.getInterviewPassNum(),
                        updateData.getEntryNum() != null ? updateData.getEntryNum() : existing.getEntryNum());

                if (updateData.getSendCvNum() != null) {
                    existing.setSendCvNum(updateData.getSendCvNum());
                }
                if (updateData.getPlanPassNum() != null) {
                    existing.setPlanPassNum(updateData.getPlanPassNum());
                }
                if (updateData.getDeptPassNum() != null) {
                    existing.setDeptPassNum(updateData.getDeptPassNum());
                }
                if (updateData.getInterviewDay() != null) {
                    existing.setInterviewDay(updateData.getInterviewDay());
                }
                if (updateData.getInterviewPassNum() != null) {
                    existing.setInterviewPassNum(updateData.getInterviewPassNum());
                }
                if (updateData.getEntryNum() != null) {
                    existing.setEntryNum(updateData.getEntryNum());
                }
                if (updateData.getRemark() != null) {
                    existing.setRemark(updateData.getRemark());
                }
                if (updateData.getResourcePoolCategory() != null) {
                    existing.setResourcePoolCategory(updateData.getResourcePoolCategory());
                }
                existing.setUpdateTime(LocalDateTime.now());

                recruitDataMapper.updateById(existing);

                String afterData = toJson(existing);
                saveOperLog("批量修正招聘数据", beforeData, afterData);

                successCount++;
            } catch (BusinessException e) {
                failCount++;
                failDetails.add(Map.of(
                        "dataId", dataId,
                        "error", e.getMessage()
                ));
            } catch (Exception e) {
                failCount++;
                failDetails.add(Map.of(
                        "dataId", dataId,
                        "error", "修改失败: " + e.getMessage()
                ));
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("total", batchData.size());
        result.put("success", successCount);
        result.put("fail", failCount);
        if (!failDetails.isEmpty()) {
            result.put("failDetails", failDetails);
        }

        logger.info("批量修正招聘数据完成 - 总数: {}, 成功: {}, 失败: {}", batchData.size(), successCount, failCount);

        return Result.success(result);
    }

    @Override
    public Result<Object> queryAllRecruitData(Map<String, Object> params) {
        int page = params.get("page") != null ? Integer.parseInt(params.get("page").toString()) : 1;
        int size = params.get("size") != null ? Integer.parseInt(params.get("size").toString()) : 10;

        LambdaQueryWrapper<RecruitData> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecruitData::getArchiveTag, 0);

        if (params.get("supplierName") != null && !params.get("supplierName").toString().trim().isEmpty()) {
            wrapper.apply("EXISTS (SELECT 1 FROM supplier_info s WHERE s.supplier_id = recruit_data.supplier_id AND s.supplier_name LIKE CONCAT('%', {0}, '%'))",
                    params.get("supplierName").toString().trim());
        }
        if (params.get("jobId") != null && !params.get("jobId").toString().trim().isEmpty()) {
            wrapper.eq(RecruitData::getJobId, Long.parseLong(params.get("jobId").toString()));
        }
        if (params.get("jobCode") != null && !params.get("jobCode").toString().trim().isEmpty()) {
            wrapper.apply("EXISTS (SELECT 1 FROM job_info j WHERE j.job_id = recruit_data.job_id AND j.job_code LIKE CONCAT('%', {0}, '%'))",
                    params.get("jobCode").toString().trim());
        }
        if (params.get("contractNo") != null && !params.get("contractNo").toString().trim().isEmpty()) {
            wrapper.like(RecruitData::getContractNo, params.get("contractNo").toString().trim());
        }
        if (params.get("resourcePoolCategory") != null && !params.get("resourcePoolCategory").toString().trim().isEmpty()) {
            wrapper.like(RecruitData::getResourcePoolCategory, params.get("resourcePoolCategory").toString().trim());
        }
        if (params.get("startTime") != null) {
            wrapper.ge(RecruitData::getCreateTime, params.get("startTime").toString());
        }
        if (params.get("endTime") != null) {
            wrapper.le(RecruitData::getCreateTime, params.get("endTime").toString());
        }

        wrapper.orderByDesc(RecruitData::getCreateTime);

        Page<RecruitData> pageObj = new Page<>(page, size);
        IPage<RecruitData> result = recruitDataMapper.selectPage(pageObj, wrapper);

        for (RecruitData data : result.getRecords()) {
            if (data.getJobId() != null) {
                JobInfo job = jobInfoMapper.selectById(data.getJobId());
                if (job != null) {
                    data.setJobCode(job.getJobCode());
                }
            }
            if (data.getSupplierId() != null) {
                SupplierInfo supplier = supplierInfoMapper.selectById(data.getSupplierId());
                if (supplier != null) {
                    data.setSupplierName(supplier.getSupplierName());
                }
            }
            if (data.getContractId() != null && data.getContractNo() == null) {
                ContractInfo contract = contractInfoMapper.selectById(data.getContractId());
                if (contract != null) {
                    data.setContractNo(contract.getContractNo());
                }
            }
        }

        return Result.success(result.getRecords(), result.getTotal());
    }

    /**
     * 校验招聘数据数值规则
     * 
     * 业务规则：简历投递量 ≥ 企划初筛通过量 ≥ 用人复筛通过量 ≥ 面试通过人数 ≥ 实际入场人数
     * 所有数值为非负整数，校验不通过禁止提交并返回明确错误原因
     */
    private void validateRecruitData(Integer sendCvNum, Integer planPassNum, Integer deptPassNum,
                                     Integer interviewPassNum, Integer entryNum) {
        if (sendCvNum != null && sendCvNum < 0) {
            throw new BusinessException("简历投递量不能为负数");
        }
        if (planPassNum != null && planPassNum < 0) {
            throw new BusinessException("企划初筛通过量不能为负数");
        }
        if (deptPassNum != null && deptPassNum < 0) {
            throw new BusinessException("用人复筛通过量不能为负数");
        }
        if (interviewPassNum != null && interviewPassNum < 0) {
            throw new BusinessException("面试通过人数不能为负数");
        }
        if (entryNum != null && entryNum < 0) {
            throw new BusinessException("实际入场人数不能为负数");
        }

        int sendCv = sendCvNum != null ? sendCvNum : 0;
        int planPass = planPassNum != null ? planPassNum : 0;
        int deptPass = deptPassNum != null ? deptPassNum : 0;
        int interviewPass = interviewPassNum != null ? interviewPassNum : 0;
        int entry = entryNum != null ? entryNum : 0;

        if (planPass > sendCv) {
            throw new BusinessException("企划初筛通过量不能大于简历投递量");
        }
        if (deptPass > planPass) {
            throw new BusinessException("用人复筛通过量不能大于企划初筛通过量");
        }
        if (interviewPass > deptPass) {
            throw new BusinessException("面试通过人数不能大于用人复筛通过量");
        }
        if (entry > interviewPass) {
            throw new BusinessException("实际入场人数不能大于面试通过人数");
        }
    }

    /**
     * 保存操作日志
     */
    private void saveOperLog(String operContent, String beforeData, String afterData) {
        SysOperLog operLog = new SysOperLog();
        operLog.setOperUserId(CurrentUserContext.getUserId());
        operLog.setOperUsername(CurrentUserContext.getUsername());
        operLog.setOperIp("127.0.0.1");
        operLog.setOperType("管理");
        operLog.setOperContent(operContent);
        operLog.setBeforeData(beforeData);
        operLog.setAfterData(afterData);
        operLog.setCreateTime(LocalDateTime.now());
        operLog.setArchiveTag(0);

        sysOperLogService.save(operLog);

        logger.info("管理操作日志已记录 - 用户: {}, 操作: {}", operLog.getOperUsername(), operContent);
    }

    /**
     * 对象转JSON字符串
     */
    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            logger.warn("对象转JSON失败", e);
            return "{}";
        }
    }
}