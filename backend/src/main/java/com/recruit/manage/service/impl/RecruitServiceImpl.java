package com.recruit.manage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.recruit.manage.common.BusinessException;
import com.recruit.manage.common.Result;
import com.recruit.manage.entity.*;
import com.recruit.manage.entity.ContractInfo;
import com.recruit.manage.mapper.ContractInfoMapper;
import com.recruit.manage.mapper.JobInfoMapper;
import com.recruit.manage.mapper.RecruitDataMapper;
import com.recruit.manage.mapper.RecruitDraftMapper;
import com.recruit.manage.mapper.ResourcePoolMapper;
import com.recruit.manage.mapper.SupplierInfoMapper;
import com.recruit.manage.mapper.SysUserMapper;
import com.recruit.manage.service.RecruitService;
import com.recruit.manage.service.SysOperLogService;
import com.recruit.manage.utils.CurrentUserContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 招聘数据填报与草稿管理服务实现类
 * 对应API文档模块5、6，提供招聘数据的草稿管理和正式提交功能
 * 
 * 业务规则：
 * 1. 草稿保存、按岗位查询、删除草稿接口，同一供应商同一岗位仅一条草稿
 * 2. 正式提交前强制数值校验：简历投递量 ≥ 企划初筛通过量 ≥ 用人复筛通过量 ≥ 面试通过人数 ≥ 实际入场人数
 * 3. 提交后数据写入recruit_data表，供应商不可修改删除
 * 4. 当期数据列表、详情查询接口，自动应用行级隔离
 * 5. 支持3个快捷筛选：近30天数据、未入场岗位、信创岗位
 * 6. 支持同一岗位多家供应商分别填报
 * 7. 所有提交、修改操作写入操作日志
 */
@Service
public class RecruitServiceImpl implements RecruitService {

    private final RecruitDraftMapper recruitDraftMapper;
    private final RecruitDataMapper recruitDataMapper;
    private final SysUserMapper sysUserMapper;
    private final SupplierInfoMapper supplierInfoMapper;
    private final ResourcePoolMapper resourcePoolMapper;
    private final ContractInfoMapper contractInfoMapper;

    @Resource
    private SysOperLogService sysOperLogService;

    private final JobInfoMapper jobInfoMapper;

    public RecruitServiceImpl(RecruitDraftMapper recruitDraftMapper, RecruitDataMapper recruitDataMapper,
                              SysUserMapper sysUserMapper, JobInfoMapper jobInfoMapper,
                              SupplierInfoMapper supplierInfoMapper, ResourcePoolMapper resourcePoolMapper,
                              ContractInfoMapper contractInfoMapper) {
        this.recruitDraftMapper = recruitDraftMapper;
        this.recruitDataMapper = recruitDataMapper;
        this.sysUserMapper = sysUserMapper;
        this.jobInfoMapper = jobInfoMapper;
        this.supplierInfoMapper = supplierInfoMapper;
        this.resourcePoolMapper = resourcePoolMapper;
        this.contractInfoMapper = contractInfoMapper;
    }

    /**
     * 校验招聘数据数值规则
     * 
     * 业务规则：简历投递量 ≥ 企划初筛通过量 ≥ 用人复筛通过量 ≥ 面试通过人数 ≥ 实际入场人数
     * 所有数值为非负整数，校验不通过禁止提交并返回明确错误原因
     * 
     * @param sendCvNum 简历投递量
     * @param planPassNum 企划初筛通过量
     * @param deptPassNum 用人复筛通过量
     * @param interviewPassNum 面试通过人数
     * @param entryNum 实际入场人数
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
     * 保存草稿
     * 
     * 同一供应商同一岗位仅一条草稿，已存在则更新，不存在则新增
     * 
     * @param draft 草稿数据
     * @return 操作结果
     */
    @Override
    @Transactional
    public Result<Object> saveDraft(RecruitDraft draft) {
        Long userId = CurrentUserContext.getUserId();
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null || user.getSupplierId() == null) {
            throw new BusinessException("供应商信息不存在");
        }

        if (draft.getJobId() == null) {
            throw new BusinessException("岗位ID不能为空");
        }

        draft.setSupplierId(user.getSupplierId());
        draft.setUpdateTime(LocalDateTime.now());

        LambdaQueryWrapper<RecruitDraft> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecruitDraft::getSupplierId, user.getSupplierId())
                .eq(RecruitDraft::getJobId, draft.getJobId());

        RecruitDraft existing = recruitDraftMapper.selectOne(wrapper);
        if (existing != null) {
            existing.setContractId(draft.getContractId());
            existing.setSendCvNum(draft.getSendCvNum());
            existing.setPlanPassNum(draft.getPlanPassNum());
            existing.setDeptPassNum(draft.getDeptPassNum());
            existing.setInterviewDay(draft.getInterviewDay());
            existing.setInterviewPassNum(draft.getInterviewPassNum());
            existing.setEntryNum(draft.getEntryNum());
            existing.setRemark(draft.getRemark());
            existing.setResourcePoolCategory(draft.getResourcePoolCategory());
            existing.setUpdateTime(LocalDateTime.now());
            recruitDraftMapper.updateById(existing);
        } else {
            draft.setCreateTime(LocalDateTime.now());
            recruitDraftMapper.insert(draft);
        }

        saveOperLog("保存填报草稿：岗位ID=" + draft.getJobId());

        return Result.success();
    }

    /**
     * 按岗位查询草稿
     * 
     * 获取当前供应商指定岗位的草稿数据
     * 
     * @param jobId 岗位ID
     * @return 草稿数据
     */
    @Override
    public Result<Object> getDraftByJob(Long jobId) {
        Long userId = CurrentUserContext.getUserId();
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null || user.getSupplierId() == null) {
            throw new BusinessException("供应商信息不存在");
        }

        RecruitDraft draft = recruitDraftMapper.selectOne(new LambdaQueryWrapper<RecruitDraft>()
                .eq(RecruitDraft::getSupplierId, user.getSupplierId())
                .eq(RecruitDraft::getJobId, jobId));

        return Result.success(draft);
    }

    /**
     * 删除草稿
     * 
     * 删除指定ID的草稿
     * 
     * @param draftId 草稿ID
     * @return 操作结果
     */
    @Override
    @Transactional
    public Result<Object> deleteDraft(Long draftId) {
        RecruitDraft draft = recruitDraftMapper.selectById(draftId);
        if (draft == null) {
            throw new BusinessException("草稿不存在");
        }

        recruitDraftMapper.deleteById(draftId);

        saveOperLog("删除填报草稿：草稿ID=" + draftId);

        return Result.success();
    }

    /**
     * 正式提交招聘数据
     * 
     * 提交前强制数值校验，校验通过后写入recruit_data表并删除对应草稿
     * 供应商不可修改已提交的数据
     * 
     * @param data 招聘数据
     * @return 提交结果（包含dataId）
     */
    @Override
    @Transactional
    public Result<Object> submit(RecruitData data) {
        Long userId = CurrentUserContext.getUserId();
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null || user.getSupplierId() == null) {
            throw new BusinessException("供应商信息不存在");
        }

        Long jobId = data.getJobId();
        if (jobId == null && data.getJobCode() != null && !data.getJobCode().trim().isEmpty()) {
            JobInfo job = jobInfoMapper.selectOne(new LambdaQueryWrapper<JobInfo>()
                    .eq(JobInfo::getJobCode, data.getJobCode().trim()));
            if (job == null) {
                throw new BusinessException("岗位编码不存在");
            }
            jobId = job.getJobId();
        }

        if (jobId == null) {
            throw new BusinessException("岗位ID不能为空");
        }
        data.setJobId(jobId);

        if (data.getContractNo() != null && !data.getContractNo().trim().isEmpty()) {
            ContractInfo contract = contractInfoMapper.selectOne(new LambdaQueryWrapper<ContractInfo>()
                    .eq(ContractInfo::getContractNo, data.getContractNo().trim()));
            if (contract == null) {
                throw new BusinessException("合同编号不存在");
            }
            data.setContractId(contract.getContractId());
            data.setContractNo(contract.getContractNo());
        }

        if (data.getResourcePoolCategory() != null && !data.getResourcePoolCategory().trim().isEmpty()) {
            ResourcePool pool = resourcePoolMapper.selectOne(new LambdaQueryWrapper<ResourcePool>()
                    .eq(ResourcePool::getPoolName, data.getResourcePoolCategory().trim()));
            if (pool == null) {
                throw new BusinessException("资源池类型不存在");
            }
        }

        validateRecruitData(data.getSendCvNum(), data.getPlanPassNum(), data.getDeptPassNum(),
                data.getInterviewPassNum(), data.getEntryNum());

        data.setSupplierId(user.getSupplierId());
        data.setCreateUser(userId);
        data.setArchiveTag(0);

        LambdaQueryWrapper<RecruitData> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecruitData::getSupplierId, user.getSupplierId())
                .eq(RecruitData::getJobId, jobId)
                .eq(RecruitData::getArchiveTag, 0);

        RecruitData existing = recruitDataMapper.selectOne(wrapper);
        Long dataId;
        if (existing != null) {
            existing.setContractId(data.getContractId());
            existing.setContractNo(data.getContractNo());
            existing.setSendCvNum(data.getSendCvNum());
            existing.setPlanPassNum(data.getPlanPassNum());
            existing.setDeptPassNum(data.getDeptPassNum());
            existing.setInterviewDay(data.getInterviewDay());
            existing.setInterviewPassNum(data.getInterviewPassNum());
            existing.setEntryNum(data.getEntryNum());
            existing.setRemark(data.getRemark());
            existing.setResourcePoolCategory(data.getResourcePoolCategory());
            existing.setUpdateTime(LocalDateTime.now());
            recruitDataMapper.updateById(existing);
            dataId = existing.getDataId();
            saveOperLog("修改招聘填报数据：数据ID=" + dataId);
        } else {
            data.setCreateTime(LocalDateTime.now());
            data.setUpdateTime(LocalDateTime.now());
            recruitDataMapper.insert(data);
            dataId = data.getDataId();
            saveOperLog("提交招聘填报数据：数据ID=" + dataId);
        }

        recruitDraftMapper.delete(new LambdaQueryWrapper<RecruitDraft>()
                .eq(RecruitDraft::getSupplierId, user.getSupplierId())
                .eq(RecruitDraft::getJobId, data.getJobId()));

        Map<String, Object> result = new HashMap<>();
        result.put("dataId", dataId);
        return Result.success(result);
    }

    /**
     * 查询当期数据列表
     * 
     * 自动应用行级隔离，供应商仅能查询自身数据
     * 
     * @param params 查询参数（pageNum, pageSize, jobCode, poolId, isXinchuang, contractId, startDate, endDate）
     * @return 数据列表
     */
    @Override
    public Result<Object> list(Map<String, Object> params) {
        Long userId = CurrentUserContext.getUserId();
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户信息不存在");
        }

        int pageNum = params.get("pageNum") != null ? Integer.parseInt(params.get("pageNum").toString()) : 1;
        int pageSize = params.get("pageSize") != null ? Integer.parseInt(params.get("pageSize").toString()) : 10;

        LambdaQueryWrapper<RecruitData> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecruitData::getArchiveTag, 0);
        if (user.getSupplierId() != null) {
            wrapper.eq(RecruitData::getSupplierId, user.getSupplierId());
        }

        if (params.get("supplierName") != null && !params.get("supplierName").toString().trim().isEmpty()) {
            wrapper.apply("EXISTS (SELECT 1 FROM supplier_info s WHERE s.supplier_id = recruit_data.supplier_id AND s.supplier_name LIKE CONCAT('%', {0}, '%'))",
                    params.get("supplierName").toString().trim());
        }
        if (params.get("jobCode") != null) {
            wrapper.apply("EXISTS (SELECT 1 FROM job_info j WHERE j.job_id = recruit_data.job_id AND j.job_code LIKE CONCAT('%', {0}, '%'))",
                    params.get("jobCode"));
        }
        if (params.get("poolId") != null) {
            wrapper.apply("EXISTS (SELECT 1 FROM job_info j WHERE j.job_id = recruit_data.job_id AND j.pool_id = {0})",
                    params.get("poolId"));
        }
        if (params.get("isXinchuang") != null) {
            wrapper.apply("EXISTS (SELECT 1 FROM job_info j WHERE j.job_id = recruit_data.job_id AND j.is_xinchuang = {0})",
                    params.get("isXinchuang"));
        }
        if (params.get("contractId") != null) {
            wrapper.eq(RecruitData::getContractId, params.get("contractId"));
        }
        if (params.get("contractNo") != null && !params.get("contractNo").toString().trim().isEmpty()) {
            wrapper.like(RecruitData::getContractNo, params.get("contractNo").toString().trim());
        }
        if (params.get("resourcePoolCategory") != null && !params.get("resourcePoolCategory").toString().trim().isEmpty()) {
            wrapper.like(RecruitData::getResourcePoolCategory, params.get("resourcePoolCategory").toString().trim());
        }
        if (params.get("startDate") != null) {
            wrapper.ge(RecruitData::getCreateTime, params.get("startDate"));
        }
        if (params.get("endDate") != null) {
            wrapper.le(RecruitData::getCreateTime, params.get("endDate"));
        }

        IPage<RecruitData> page = new Page<>(pageNum, pageSize);
        IPage<RecruitData> result = recruitDataMapper.selectPage(page, wrapper);
        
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
        }
        
        Map<String, Object> pageResult = new HashMap<>();
        pageResult.put("records", result.getRecords());
        pageResult.put("total", result.getTotal());
        return Result.success(pageResult);
    }

    /**
     * 查询数据详情
     * 
     * 自动应用行级隔离，供应商仅能查询自身数据
     * 
     * @param dataId 数据ID
     * @return 数据详情
     */
    @Override
    public Result<Object> detail(Long dataId) {
        Long userId = CurrentUserContext.getUserId();
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户信息不存在");
        }

        LambdaQueryWrapper<RecruitData> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecruitData::getDataId, dataId)
                .eq(RecruitData::getArchiveTag, 0);
        if (user.getSupplierId() != null) {
            wrapper.eq(RecruitData::getSupplierId, user.getSupplierId());
        }
        RecruitData data = recruitDataMapper.selectOne(wrapper);

        if (data == null) {
            throw new BusinessException("填报数据不存在");
        }
        return Result.success(data);
    }

    /**
     * 快捷筛选：近30天数据
     * 
     * 查询近30天内提交的招聘数据，自动应用行级隔离
     * 
     * @return 近30天数据列表
     */
    @Override
    public Result<Object> quickFilterLast30Days() {
        Long userId = CurrentUserContext.getUserId();
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户信息不存在");
        }

        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minus(30, ChronoUnit.DAYS);

        LambdaQueryWrapper<RecruitData> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecruitData::getArchiveTag, 0);
        if (user.getSupplierId() != null) {
            wrapper.eq(RecruitData::getSupplierId, user.getSupplierId());
        }
        wrapper.ge(RecruitData::getCreateTime, thirtyDaysAgo);

        List<RecruitData> list = recruitDataMapper.selectList(wrapper);
        return Result.success(list, (long) list.size());
    }

    /**
     * 快捷筛选：未入场岗位
     * 
     * 查询实际入场人数为0的岗位数据，自动应用行级隔离
     * 
     * @return 未入场岗位数据列表
     */
    @Override
    public Result<Object> quickFilterNoEntry() {
        Long userId = CurrentUserContext.getUserId();
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户信息不存在");
        }

        LambdaQueryWrapper<RecruitData> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecruitData::getArchiveTag, 0);
        if (user.getSupplierId() != null) {
            wrapper.eq(RecruitData::getSupplierId, user.getSupplierId());
        }
        wrapper.eq(RecruitData::getEntryNum, 0);

        List<RecruitData> list = recruitDataMapper.selectList(wrapper);
        return Result.success(list, (long) list.size());
    }

    /**
     * 快捷筛选：信创岗位
     * 
     * 查询信创岗位的招聘数据，自动应用行级隔离
     * 
     * @return 信创岗位数据列表
     */
    @Override
    public Result<Object> quickFilterXinchuang() {
        Long userId = CurrentUserContext.getUserId();
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户信息不存在");
        }

        LambdaQueryWrapper<RecruitData> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecruitData::getArchiveTag, 0);
        if (user.getSupplierId() != null) {
            wrapper.eq(RecruitData::getSupplierId, user.getSupplierId());
        }
        wrapper.apply("EXISTS (SELECT 1 FROM job_info j WHERE j.job_id = recruit_data.job_id AND j.is_xinchuang = 1)");

        List<RecruitData> list = recruitDataMapper.selectList(wrapper);
        return Result.success(list, (long) list.size());
    }

    /**
     * 保存操作日志
     * 
     * @param operContent 操作内容
     */
    private void saveOperLog(String operContent) {
        try {
            SysOperLog log = new SysOperLog();
            log.setOperUserId(CurrentUserContext.getUserId());
            log.setOperUsername(CurrentUserContext.getUsername());
            log.setOperType("操作");
            log.setOperContent(operContent);
            log.setArchiveTag(0);
            sysOperLogService.save(log);
        } catch (Exception e) {
            // 日志记录失败不影响主业务
        }
    }
}