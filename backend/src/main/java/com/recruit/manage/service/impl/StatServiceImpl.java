package com.recruit.manage.service.impl;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.write.style.column.LongestMatchColumnWidthStyleStrategy;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.recruit.manage.common.Result;
import com.recruit.manage.dto.ResourcePoolSummaryDTO;
import com.recruit.manage.entity.*;
import com.recruit.manage.mapper.*;
import com.recruit.manage.service.StatService;
import com.recruit.manage.utils.CurrentUserContext;
import com.recruit.manage.utils.StatCalculateUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class StatServiceImpl implements StatService {

    private final RecruitDataMapper recruitDataMapper;
    private final JobInfoMapper jobInfoMapper;
    private final SupplierInfoMapper supplierInfoMapper;
    private final ResourcePoolMapper resourcePoolMapper;
    private final ContractInfoMapper contractInfoMapper;
    private final SysUserMapper sysUserMapper;

    public StatServiceImpl(RecruitDataMapper recruitDataMapper, JobInfoMapper jobInfoMapper,
                           SupplierInfoMapper supplierInfoMapper, ResourcePoolMapper resourcePoolMapper,
                           ContractInfoMapper contractInfoMapper, SysUserMapper sysUserMapper) {
        this.recruitDataMapper = recruitDataMapper;
        this.jobInfoMapper = jobInfoMapper;
        this.supplierInfoMapper = supplierInfoMapper;
        this.resourcePoolMapper = resourcePoolMapper;
        this.contractInfoMapper = contractInfoMapper;
        this.sysUserMapper = sysUserMapper;
    }

    @Override
    public Result<Object> overview(Map<String, Object> params) {
        Long userId = CurrentUserContext.getUserId();
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            return Result.fail("用户信息不存在");
        }

        List<RecruitData> dataList = queryRecruitData(params, user.getSupplierId());
        int totalJobs = queryTotalJobs(user.getSupplierId());
        int respondedJobs = (int) dataList.stream().map(RecruitData::getJobId).distinct().count();

        int sendCvTotal = dataList.stream().mapToInt(d -> d.getSendCvNum() != null ? d.getSendCvNum() : 0).sum();
        int planPassTotal = dataList.stream().mapToInt(d -> d.getPlanPassNum() != null ? d.getPlanPassNum() : 0).sum();
        int deptPassTotal = dataList.stream().mapToInt(d -> d.getDeptPassNum() != null ? d.getDeptPassNum() : 0).sum();
        int interviewPassTotal = dataList.stream().mapToInt(d -> d.getInterviewPassNum() != null ? d.getInterviewPassNum() : 0).sum();
        int entryTotal = dataList.stream().mapToInt(d -> d.getEntryNum() != null ? d.getEntryNum() : 0).sum();
        int contractTotal = (int) dataList.stream().map(RecruitData::getContractId).filter(Objects::nonNull).distinct().count();
        int supplierTotal = (int) dataList.stream().map(RecruitData::getSupplierId).distinct().count();

        Map<String, Object> overview = new LinkedHashMap<>();
        overview.put("totalJobs", totalJobs);
        overview.put("respondedJobs", respondedJobs);
        overview.put("totalRecords", dataList.size());
        overview.put("supplierCount", supplierTotal);
        overview.put("contractCount", contractTotal);

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("sendCvNum", sendCvTotal);
        summary.put("planPassNum", planPassTotal);
        summary.put("deptPassNum", deptPassTotal);
        summary.put("interviewPassNum", interviewPassTotal);
        summary.put("entryNum", entryTotal);
        overview.put("summary", summary);

        Map<String, Object> rates = calculateRates(respondedJobs, totalJobs, sendCvTotal, planPassTotal,
                deptPassTotal, interviewPassTotal, entryTotal);
        overview.put("rates", rates);

        return Result.success(overview);
    }

    @Override
    public Result<Object> supplierSummary(Map<String, Object> params) {
        Long userId = CurrentUserContext.getUserId();
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            return Result.fail("用户信息不存在");
        }

        List<RecruitData> dataList = queryRecruitData(params, user.getSupplierId());

        Map<Long, Map<String, Object>> supplierMap = new LinkedHashMap<>();
        for (RecruitData data : dataList) {
            Long supplierId = data.getSupplierId();
            Map<String, Object> supplierData = supplierMap.computeIfAbsent(supplierId, k -> {
                Map<String, Object> m = new LinkedHashMap<>();
                SupplierInfo supplier = supplierInfoMapper.selectById(k);
                m.put("supplierId", k);
                m.put("supplierName", supplier != null ? supplier.getSupplierName() : "");
                m.put("sendCvNum", 0);
                m.put("planPassNum", 0);
                m.put("deptPassNum", 0);
                m.put("interviewPassNum", 0);
                m.put("entryNum", 0);
                m.put("recordCount", 0);
                return m;
            });

            supplierData.put("sendCvNum", (Integer) supplierData.get("sendCvNum") + (data.getSendCvNum() != null ? data.getSendCvNum() : 0));
            supplierData.put("planPassNum", (Integer) supplierData.get("planPassNum") + (data.getPlanPassNum() != null ? data.getPlanPassNum() : 0));
            supplierData.put("deptPassNum", (Integer) supplierData.get("deptPassNum") + (data.getDeptPassNum() != null ? data.getDeptPassNum() : 0));
            supplierData.put("interviewPassNum", (Integer) supplierData.get("interviewPassNum") + (data.getInterviewPassNum() != null ? data.getInterviewPassNum() : 0));
            supplierData.put("entryNum", (Integer) supplierData.get("entryNum") + (data.getEntryNum() != null ? data.getEntryNum() : 0));
            supplierData.put("recordCount", (Integer) supplierData.get("recordCount") + 1);
        }

        List<Map<String, Object>> result = new ArrayList<>(supplierMap.values());
        for (Map<String, Object> item : result) {
            int sendCv = (Integer) item.get("sendCvNum");
            int planPass = (Integer) item.get("planPassNum");
            int deptPass = (Integer) item.get("deptPassNum");
            int interviewPass = (Integer) item.get("interviewPassNum");
            int entry = (Integer) item.get("entryNum");

            Map<String, Object> rates = new LinkedHashMap<>();
            rates.put("firstScreenRate", StatCalculateUtil.toPercentage(StatCalculateUtil.calculateFirstScreenRate(planPass, sendCv)));
            rates.put("secondScreenRate", StatCalculateUtil.toPercentage(StatCalculateUtil.calculateSecondScreenRate(deptPass, planPass)));
            rates.put("interviewRate", StatCalculateUtil.toPercentage(StatCalculateUtil.calculateInterviewRate(interviewPass, deptPass)));
            rates.put("recruitSuccessRate", StatCalculateUtil.toPercentage(StatCalculateUtil.calculateRecruitSuccessRate(entry, interviewPass)));
            item.put("rates", rates);
        }

        return Result.success(result, (long) result.size());
    }

    @Override
    public Result<Object> poolSummary(Map<String, Object> params) {
        Long userId = CurrentUserContext.getUserId();
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            return Result.fail("用户信息不存在");
        }

        List<RecruitData> dataList = queryRecruitData(params, user.getSupplierId());

        Map<Long, Map<String, Object>> poolMap = new LinkedHashMap<>();
        for (RecruitData data : dataList) {
            JobInfo job = jobInfoMapper.selectById(data.getJobId());
            if (job == null) continue;

            Long poolId = job.getPoolId();
            Map<String, Object> poolData = poolMap.computeIfAbsent(poolId, k -> {
                Map<String, Object> m = new LinkedHashMap<>();
                ResourcePool pool = resourcePoolMapper.selectById(k);
                m.put("poolId", k);
                m.put("poolName", pool != null ? pool.getPoolName() : "");
                m.put("sendCvNum", 0);
                m.put("planPassNum", 0);
                m.put("deptPassNum", 0);
                m.put("interviewPassNum", 0);
                m.put("entryNum", 0);
                m.put("recordCount", 0);
                return m;
            });

            poolData.put("sendCvNum", (Integer) poolData.get("sendCvNum") + (data.getSendCvNum() != null ? data.getSendCvNum() : 0));
            poolData.put("planPassNum", (Integer) poolData.get("planPassNum") + (data.getPlanPassNum() != null ? data.getPlanPassNum() : 0));
            poolData.put("deptPassNum", (Integer) poolData.get("deptPassNum") + (data.getDeptPassNum() != null ? data.getDeptPassNum() : 0));
            poolData.put("interviewPassNum", (Integer) poolData.get("interviewPassNum") + (data.getInterviewPassNum() != null ? data.getInterviewPassNum() : 0));
            poolData.put("entryNum", (Integer) poolData.get("entryNum") + (data.getEntryNum() != null ? data.getEntryNum() : 0));
            poolData.put("recordCount", (Integer) poolData.get("recordCount") + 1);
        }

        List<Map<String, Object>> result = new ArrayList<>(poolMap.values());
        addRatesToSummary(result);

        return Result.success(result, (long) result.size());
    }

    @Override
    public Result<Object> xinchuangSummary(Map<String, Object> params) {
        Long userId = CurrentUserContext.getUserId();
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            return Result.fail("用户信息不存在");
        }

        List<RecruitData> dataList = queryRecruitData(params, user.getSupplierId());

        Map<String, Map<String, Object>> xinchuangMap = new LinkedHashMap<>();
        xinchuangMap.put("xinchuang", createEmptySummary("信创岗位", 1));
        xinchuangMap.put("nonXinchuang", createEmptySummary("非信创岗位", 0));

        for (RecruitData data : dataList) {
            JobInfo job = jobInfoMapper.selectById(data.getJobId());
            if (job == null) continue;

            String key = job.getIsXinchuang() == 1 ? "xinchuang" : "nonXinchuang";
            Map<String, Object> summary = xinchuangMap.get(key);
            updateSummary(summary, data);
        }

        List<Map<String, Object>> result = new ArrayList<>(xinchuangMap.values());
        addRatesToSummary(result);

        return Result.success(result, 2L);
    }

    @Override
    public Result<Object> contractSummary(Map<String, Object> params) {
        Long userId = CurrentUserContext.getUserId();
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            return Result.fail("用户信息不存在");
        }

        List<RecruitData> dataList = queryRecruitData(params, user.getSupplierId());

        Map<Long, Map<String, Object>> contractMap = new LinkedHashMap<>();
        for (RecruitData data : dataList) {
            Long contractId = data.getContractId();
            if (contractId == null) continue;

            Map<String, Object> contractData = contractMap.computeIfAbsent(contractId, k -> {
                Map<String, Object> m = new LinkedHashMap<>();
                ContractInfo contract = contractInfoMapper.selectById(k);
                m.put("contractId", k);
                m.put("contractNo", contract != null ? contract.getContractNo() : "");
                m.put("sendCvNum", 0);
                m.put("planPassNum", 0);
                m.put("deptPassNum", 0);
                m.put("interviewPassNum", 0);
                m.put("entryNum", 0);
                m.put("recordCount", 0);
                return m;
            });

            updateSummary(contractData, data);
        }

        List<Map<String, Object>> result = new ArrayList<>(contractMap.values());
        addRatesToSummary(result);

        return Result.success(result, (long) result.size());
    }

    @Override
    public Result<Object> monthSummary(Map<String, Object> params) {
        Long userId = CurrentUserContext.getUserId();
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            return Result.fail("用户信息不存在");
        }

        Integer year = params.get("year") != null ? Integer.parseInt(params.get("year").toString()) : LocalDateTime.now().getYear();
        Integer startMonth = params.get("startMonth") != null ? Integer.parseInt(params.get("startMonth").toString()) : 1;
        Integer endMonth = params.get("endMonth") != null ? Integer.parseInt(params.get("endMonth").toString()) : 12;

        List<RecruitData> dataList = queryRecruitData(params, user.getSupplierId());

        Map<String, Map<String, Object>> monthMap = new LinkedHashMap<>();
        for (int month = startMonth; month <= endMonth; month++) {
            String key = String.format("%d-%02d", year, month);
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("month", key);
            m.put("year", year);
            m.put("monthNum", month);
            m.put("sendCvNum", 0);
            m.put("planPassNum", 0);
            m.put("deptPassNum", 0);
            m.put("interviewPassNum", 0);
            m.put("entryNum", 0);
            m.put("recordCount", 0);
            monthMap.put(key, m);
        }

        for (RecruitData data : dataList) {
            if (data.getCreateTime() == null) continue;
            int dataYear = data.getCreateTime().getYear();
            int dataMonth = data.getCreateTime().getMonthValue();
            if (dataYear != year || dataMonth < startMonth || dataMonth > endMonth) continue;

            String key = String.format("%d-%02d", dataYear, dataMonth);
            Map<String, Object> monthData = monthMap.get(key);
            if (monthData != null) {
                updateSummary(monthData, data);
            }
        }

        List<Map<String, Object>> result = new ArrayList<>(monthMap.values());
        addRatesToSummary(result);

        return Result.success(result, (long) result.size());
    }

    @Override
    public Result<Object> quarterSummary(Map<String, Object> params) {
        Long userId = CurrentUserContext.getUserId();
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            return Result.fail("用户信息不存在");
        }

        Integer year = params.get("year") != null ? Integer.parseInt(params.get("year").toString()) : LocalDateTime.now().getYear();
        Integer startQuarter = params.get("startQuarter") != null ? Integer.parseInt(params.get("startQuarter").toString()) : 1;
        Integer endQuarter = params.get("endQuarter") != null ? Integer.parseInt(params.get("endQuarter").toString()) : 4;

        List<RecruitData> dataList = queryRecruitData(params, user.getSupplierId());

        Map<String, Map<String, Object>> quarterMap = new LinkedHashMap<>();
        for (int q = startQuarter; q <= endQuarter; q++) {
            String key = String.format("%d-Q%d", year, q);
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("quarter", key);
            m.put("year", year);
            m.put("quarterNum", q);
            m.put("sendCvNum", 0);
            m.put("planPassNum", 0);
            m.put("deptPassNum", 0);
            m.put("interviewPassNum", 0);
            m.put("entryNum", 0);
            m.put("recordCount", 0);
            quarterMap.put(key, m);
        }

        for (RecruitData data : dataList) {
            if (data.getCreateTime() == null) continue;
            int dataYear = data.getCreateTime().getYear();
            int dataMonth = data.getCreateTime().getMonthValue();
            int dataQuarter = (dataMonth - 1) / 3 + 1;

            if (dataYear != year || dataQuarter < startQuarter || dataQuarter > endQuarter) continue;

            String key = String.format("%d-Q%d", dataYear, dataQuarter);
            Map<String, Object> quarterData = quarterMap.get(key);
            if (quarterData != null) {
                updateSummary(quarterData, data);
            }
        }

        List<Map<String, Object>> result = new ArrayList<>(quarterMap.values());
        addRatesToSummary(result);

        return Result.success(result, (long) result.size());
    }

    @Override
    public Result<Object> yearSummary(Map<String, Object> params) {
        Long userId = CurrentUserContext.getUserId();
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            return Result.fail("用户信息不存在");
        }

        Integer startYear = params.get("startYear") != null ? Integer.parseInt(params.get("startYear").toString()) : LocalDateTime.now().getYear() - 2;
        Integer endYear = params.get("endYear") != null ? Integer.parseInt(params.get("endYear").toString()) : LocalDateTime.now().getYear();

        List<RecruitData> dataList = queryRecruitData(params, user.getSupplierId());

        Map<String, Map<String, Object>> yearMap = new LinkedHashMap<>();
        for (int year = startYear; year <= endYear; year++) {
            String key = String.format("%d", year);
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("year", year);
            m.put("sendCvNum", 0);
            m.put("planPassNum", 0);
            m.put("deptPassNum", 0);
            m.put("interviewPassNum", 0);
            m.put("entryNum", 0);
            m.put("recordCount", 0);
            yearMap.put(key, m);
        }

        for (RecruitData data : dataList) {
            if (data.getCreateTime() == null) continue;
            int dataYear = data.getCreateTime().getYear();
            if (dataYear < startYear || dataYear > endYear) continue;

            String key = String.format("%d", dataYear);
            Map<String, Object> yearData = yearMap.get(key);
            if (yearData != null) {
                updateSummary(yearData, data);
            }
        }

        List<Map<String, Object>> result = new ArrayList<>(yearMap.values());
        addRatesToSummary(result);

        return Result.success(result, (long) result.size());
    }

    private List<RecruitData> queryRecruitData(Map<String, Object> params, Long supplierId) {
        LambdaQueryWrapper<RecruitData> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecruitData::getArchiveTag, 0);
        if (supplierId != null) {
            wrapper.eq(RecruitData::getSupplierId, supplierId);
        }

        if (params.get("startDate") != null && !params.get("startDate").toString().trim().isEmpty()) {
            wrapper.ge(RecruitData::getCreateTime, params.get("startDate"));
        }
        if (params.get("endDate") != null && !params.get("endDate").toString().trim().isEmpty()) {
            wrapper.le(RecruitData::getCreateTime, params.get("endDate"));
        }

        return recruitDataMapper.selectList(wrapper);
    }

    private int queryTotalJobs(Long supplierId) {
        LambdaQueryWrapper<JobInfo> wrapper = new LambdaQueryWrapper<>();
        Long count = jobInfoMapper.selectCount(wrapper);
        return count != null ? count.intValue() : 0;
    }

    private int queryTotalJobsBySupplier(Long supplierId) {
        try {
            if (supplierId == null) {
                LambdaQueryWrapper<JobInfo> wrapper = new LambdaQueryWrapper<>();
                Long count = jobInfoMapper.selectCount(wrapper);
                return count != null ? count.intValue() : 0;
            } else {
                LambdaQueryWrapper<RecruitData> dataWrapper = new LambdaQueryWrapper<>();
                dataWrapper.select(RecruitData::getJobId).eq(RecruitData::getSupplierId, supplierId);
                List<RecruitData> dataList = recruitDataMapper.selectList(dataWrapper);
                Set<Long> jobIds = dataList.stream().map(RecruitData::getJobId).collect(Collectors.toSet());
                return jobIds.size();
            }
        } catch (Exception e) {
            log.error("查询岗位总数失败", e);
            return 0;
        }
    }

    private Map<String, Object> calculateRates(int respondedJobs, int totalJobs, int sendCv, int planPass,
                                                int deptPass, int interviewPass, int entry) {
        Map<String, Object> rates = new LinkedHashMap<>();

        rates.put("jobResponseRate", StatCalculateUtil.toPercentage(StatCalculateUtil.calculateJobResponseRate(respondedJobs, totalJobs)));
        rates.put("firstScreenRate", StatCalculateUtil.toPercentage(StatCalculateUtil.calculateFirstScreenRate(planPass, sendCv)));
        rates.put("secondScreenRate", StatCalculateUtil.toPercentage(StatCalculateUtil.calculateSecondScreenRate(deptPass, planPass)));
        rates.put("interviewRate", StatCalculateUtil.toPercentage(StatCalculateUtil.calculateInterviewRate(interviewPass, deptPass)));
        rates.put("recruitSuccessRate", StatCalculateUtil.toPercentage(StatCalculateUtil.calculateRecruitSuccessRate(entry, interviewPass)));
        rates.put("jobSatisfactionRate", StatCalculateUtil.toPercentage(StatCalculateUtil.calculateJobSatisfactionRate(entry, totalJobs)));

        return rates;
    }

    private Map<String, Object> createEmptySummary(String name, int type) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("name", name);
        m.put("type", type);
        m.put("sendCvNum", 0);
        m.put("planPassNum", 0);
        m.put("deptPassNum", 0);
        m.put("interviewPassNum", 0);
        m.put("entryNum", 0);
        m.put("recordCount", 0);
        return m;
    }

    private void updateSummary(Map<String, Object> summary, RecruitData data) {
        summary.put("sendCvNum", (Integer) summary.get("sendCvNum") + (data.getSendCvNum() != null ? data.getSendCvNum() : 0));
        summary.put("planPassNum", (Integer) summary.get("planPassNum") + (data.getPlanPassNum() != null ? data.getPlanPassNum() : 0));
        summary.put("deptPassNum", (Integer) summary.get("deptPassNum") + (data.getDeptPassNum() != null ? data.getDeptPassNum() : 0));
        summary.put("interviewPassNum", (Integer) summary.get("interviewPassNum") + (data.getInterviewPassNum() != null ? data.getInterviewPassNum() : 0));
        summary.put("entryNum", (Integer) summary.get("entryNum") + (data.getEntryNum() != null ? data.getEntryNum() : 0));
        summary.put("recordCount", (Integer) summary.get("recordCount") + 1);
    }

    private void addRatesToSummary(List<Map<String, Object>> summaryList) {
        for (Map<String, Object> item : summaryList) {
            int sendCv = (Integer) item.get("sendCvNum");
            int planPass = (Integer) item.get("planPassNum");
            int deptPass = (Integer) item.get("deptPassNum");
            int interviewPass = (Integer) item.get("interviewPassNum");
            int entry = (Integer) item.get("entryNum");

            Map<String, Object> rates = new LinkedHashMap<>();
            rates.put("firstScreenRate", StatCalculateUtil.toPercentage(StatCalculateUtil.calculateFirstScreenRate(planPass, sendCv)));
            rates.put("secondScreenRate", StatCalculateUtil.toPercentage(StatCalculateUtil.calculateSecondScreenRate(deptPass, planPass)));
            rates.put("interviewRate", StatCalculateUtil.toPercentage(StatCalculateUtil.calculateInterviewRate(interviewPass, deptPass)));
            rates.put("recruitSuccessRate", StatCalculateUtil.toPercentage(StatCalculateUtil.calculateRecruitSuccessRate(entry, interviewPass)));
            item.put("rates", rates);
        }
    }

    @Override
    public Result<Object> resourcePoolSummary(Map<String, Object> params) {
        try {
            Long userId = CurrentUserContext.getUserId();
            SysUser user = sysUserMapper.selectById(userId);
            if (user == null) {
                return Result.fail("用户信息不存在");
            }

            List<RecruitData> dataList = queryRecruitData(params, user.getSupplierId());
            int totalJobs = queryTotalJobsBySupplier(user.getSupplierId());

            List<JobInfo> allJobs = jobInfoMapper.selectList(new LambdaQueryWrapper<>());
            Map<Long, JobInfo> jobMap = allJobs.stream().collect(Collectors.toMap(JobInfo::getJobId, j -> j));

            List<ResourcePool> allPools = resourcePoolMapper.selectList(new LambdaQueryWrapper<>());
            Map<Long, ResourcePool> poolMap = allPools.stream().collect(Collectors.toMap(ResourcePool::getPoolId, p -> p));

            List<ResourcePoolSummaryDTO> result = new ArrayList<>();

            result.add(calculateOverallSummary(dataList, jobMap, totalJobs));
            result.add(calculateXinchuangSummary(dataList, jobMap, totalJobs));
            result.add(calculateSystemDevSummary(dataList, jobMap, poolMap, totalJobs));
            result.add(calculateSystemOpsSummary(dataList, jobMap, poolMap, totalJobs));
            result.add(calculateTestServiceSummary(dataList, jobMap, poolMap, totalJobs));
            result.add(calculateHardwareOpsSummary(dataList, jobMap, poolMap, totalJobs));
            result.add(calculateSecurityOpsSummary(dataList, jobMap, poolMap, totalJobs));

            return Result.success(result);
        } catch (Exception e) {
            log.error("资源池汇总统计失败", e);
            return Result.fail("系统异常，请稍后重试");
        }
    }

    private ResourcePoolSummaryDTO calculateOverallSummary(List<RecruitData> dataList, Map<Long, JobInfo> jobMap, int totalJobs) {
        try {
            ResourcePoolSummaryDTO dto = new ResourcePoolSummaryDTO();
            dto.setCategory("overall");
            dto.setCategoryName("总体需求");

            if (dataList == null || dataList.isEmpty()) {
                dto.setJobDemand((long) totalJobs);
                dto.setRespondedJobs(0L);
                dto.setJobResponseRate(calculateRate(0, totalJobs));
                dto.setResumeSupply(0L);
                dto.setFirstScreenPass(0L);
                dto.setFirstScreenPassRate("-");
                dto.setInterviewCount(0L);
                dto.setSecondScreenPassRate("-");
                dto.setProposedHireCount(0L);
                dto.setInterviewPassRate("-");
                dto.setEntryCount(0L);
                dto.setHireSuccessRate("-");
                dto.setJobSatisfactionRate(calculateRate(0, totalJobs));
                return dto;
            }

            Set<Long> respondedJobIds = dataList.stream()
                    .filter(d -> d != null && d.getSendCvNum() != null && d.getSendCvNum() > 0)
                    .map(RecruitData::getJobId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());

            dto.setJobDemand((long) totalJobs);
            dto.setRespondedJobs((long) respondedJobIds.size());
            dto.setJobResponseRate(calculateRate(dto.getRespondedJobs(), dto.getJobDemand()));

            long resumeSupply = dataList.stream().mapToLong(d -> d != null && d.getSendCvNum() != null ? d.getSendCvNum() : 0).sum();
            dto.setResumeSupply(resumeSupply);

            long firstScreenPass = dataList.stream().mapToLong(d -> d != null && d.getPlanPassNum() != null ? d.getPlanPassNum() : 0).sum();
            dto.setFirstScreenPass(firstScreenPass);
            dto.setFirstScreenPassRate(calculateRate(firstScreenPass, resumeSupply));

            long interviewCount = dataList.stream().mapToLong(d -> d != null && d.getDeptPassNum() != null ? d.getDeptPassNum() : 0).sum();
            dto.setInterviewCount(interviewCount);
            dto.setSecondScreenPassRate(calculateRate(interviewCount, firstScreenPass));

            long proposedHireCount = dataList.stream().mapToLong(d -> d != null && d.getInterviewPassNum() != null ? d.getInterviewPassNum() : 0).sum();
            dto.setProposedHireCount(proposedHireCount);
            dto.setInterviewPassRate(calculateRate(proposedHireCount, interviewCount));

            long entryCount = dataList.stream().mapToLong(d -> d != null && d.getEntryNum() != null ? d.getEntryNum() : 0).sum();
            dto.setEntryCount(entryCount);
            dto.setHireSuccessRate(calculateRate(entryCount, proposedHireCount));
            dto.setJobSatisfactionRate(calculateRate(entryCount, dto.getJobDemand()));

            return dto;
        } catch (Exception e) {
            log.error("计算总体需求汇总失败", e);
            ResourcePoolSummaryDTO dto = new ResourcePoolSummaryDTO();
            dto.setCategory("overall");
            dto.setCategoryName("总体需求");
            dto.setJobDemand(0L);
            dto.setRespondedJobs(0L);
            dto.setJobResponseRate("-");
            dto.setResumeSupply(0L);
            dto.setFirstScreenPass(0L);
            dto.setFirstScreenPassRate("-");
            dto.setInterviewCount(0L);
            dto.setSecondScreenPassRate("-");
            dto.setProposedHireCount(0L);
            dto.setInterviewPassRate("-");
            dto.setEntryCount(0L);
            dto.setHireSuccessRate("-");
            dto.setJobSatisfactionRate("-");
            return dto;
        }
    }

    private ResourcePoolSummaryDTO calculateXinchuangSummary(List<RecruitData> dataList, Map<Long, JobInfo> jobMap, int totalJobs) {
        try {
            ResourcePoolSummaryDTO dto = new ResourcePoolSummaryDTO();
            dto.setCategory("xinchuang");
            dto.setCategoryName("专项需求");

            if (dataList == null || dataList.isEmpty() || jobMap == null || jobMap.isEmpty()) {
                dto.setJobDemand(0L);
                dto.setRespondedJobs(0L);
                dto.setJobResponseRate("-");
                dto.setResumeSupply(0L);
                dto.setFirstScreenPass(0L);
                dto.setFirstScreenPassRate("-");
                dto.setInterviewCount(0L);
                dto.setSecondScreenPassRate("-");
                dto.setProposedHireCount(0L);
                dto.setInterviewPassRate("-");
                dto.setEntryCount(0L);
                dto.setHireSuccessRate("-");
                dto.setJobSatisfactionRate("-");
                return dto;
            }

            List<RecruitData> filteredData = dataList.stream()
                    .filter(d -> {
                        JobInfo job = jobMap.get(d.getJobId());
                        return job != null && job.getIsXinchuang() == 1;
                    })
                    .collect(Collectors.toList());

            Set<Long> xinchuangJobIds = jobMap.values().stream()
                    .filter(j -> j != null && j.getIsXinchuang() == 1)
                    .map(JobInfo::getJobId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());

            Set<Long> respondedJobIds = filteredData.stream()
                    .filter(d -> d != null && d.getSendCvNum() != null && d.getSendCvNum() > 0)
                    .map(RecruitData::getJobId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());

            dto.setJobDemand((long) xinchuangJobIds.size());
            dto.setRespondedJobs((long) respondedJobIds.size());
            dto.setJobResponseRate(calculateRate(dto.getRespondedJobs(), dto.getJobDemand()));

            long resumeSupply = filteredData.stream().mapToLong(d -> d != null && d.getSendCvNum() != null ? d.getSendCvNum() : 0).sum();
            dto.setResumeSupply(resumeSupply);

            long firstScreenPass = filteredData.stream().mapToLong(d -> d != null && d.getPlanPassNum() != null ? d.getPlanPassNum() : 0).sum();
            dto.setFirstScreenPass(firstScreenPass);
            dto.setFirstScreenPassRate(calculateRate(firstScreenPass, resumeSupply));

            long interviewCount = filteredData.stream().mapToLong(d -> d != null && d.getDeptPassNum() != null ? d.getDeptPassNum() : 0).sum();
            dto.setInterviewCount(interviewCount);
            dto.setSecondScreenPassRate(calculateRate(interviewCount, firstScreenPass));

            long proposedHireCount = filteredData.stream().mapToLong(d -> d != null && d.getInterviewPassNum() != null ? d.getInterviewPassNum() : 0).sum();
            dto.setProposedHireCount(proposedHireCount);
            dto.setInterviewPassRate(calculateRate(proposedHireCount, interviewCount));

            long entryCount = filteredData.stream().mapToLong(d -> d != null && d.getEntryNum() != null ? d.getEntryNum() : 0).sum();
            dto.setEntryCount(entryCount);
            dto.setHireSuccessRate(calculateRate(entryCount, proposedHireCount));
            dto.setJobSatisfactionRate(calculateRate(entryCount, dto.getJobDemand()));

            return dto;
        } catch (Exception e) {
            log.error("计算专项需求汇总失败", e);
            return createEmptyDTO("xinchuang", "专项需求");
        }
    }

    private ResourcePoolSummaryDTO calculateSystemDevSummary(List<RecruitData> dataList, Map<Long, JobInfo> jobMap, Map<Long, ResourcePool> poolMap, int totalJobs) {
        Set<String> categories = new HashSet<>(Arrays.asList(
                "交易系统研发类", "数据平台研发类", "业务支持类_项目管理和综合",
                "业务支持类_数据分析", "业务支持类_涉车研发", "业务支持类_医联研发"
        ));
        return calculateCategorySummary(dataList, jobMap, poolMap, categories, "systemDev", "系统开发");
    }

    private ResourcePoolSummaryDTO calculateSystemOpsSummary(List<RecruitData> dataList, Map<Long, JobInfo> jobMap, Map<Long, ResourcePool> poolMap, int totalJobs) {
        Set<String> categories = new HashSet<>(Arrays.asList(
                "应用系统运维类", "数据运维类", "业务支持类_涉车运维"
        ));
        return calculateCategorySummary(dataList, jobMap, poolMap, categories, "systemOps", "系统运维");
    }

    private ResourcePoolSummaryDTO calculateTestServiceSummary(List<RecruitData> dataList, Map<Long, JobInfo> jobMap, Map<Long, ResourcePool> poolMap, int totalJobs) {
        Set<String> categories = new HashSet<>(Arrays.asList("测试服务类"));
        return calculateCategorySummary(dataList, jobMap, poolMap, categories, "testService", "测试服务");
    }

    private ResourcePoolSummaryDTO calculateHardwareOpsSummary(List<RecruitData> dataList, Map<Long, JobInfo> jobMap, Map<Long, ResourcePool> poolMap, int totalJobs) {
        Set<String> categories = new HashSet<>(Arrays.asList(
                "基础架构运维类", "网络运维类", "数据库运维类"
        ));
        return calculateCategorySummary(dataList, jobMap, poolMap, categories, "hardwareOps", "硬件运维");
    }

    private ResourcePoolSummaryDTO calculateSecurityOpsSummary(List<RecruitData> dataList, Map<Long, JobInfo> jobMap, Map<Long, ResourcePool> poolMap, int totalJobs) {
        Set<String> categories = new HashSet<>(Arrays.asList("安全服务类"));
        return calculateCategorySummary(dataList, jobMap, poolMap, categories, "securityOps", "安全服务");
    }

    private ResourcePoolSummaryDTO calculateCategorySummary(List<RecruitData> dataList, Map<Long, JobInfo> jobMap, Map<Long, ResourcePool> poolMap, Set<String> categories, String categoryCode, String categoryName) {
        try {
            ResourcePoolSummaryDTO dto = new ResourcePoolSummaryDTO();
            dto.setCategory(categoryCode);
            dto.setCategoryName(categoryName);

            if (dataList == null || dataList.isEmpty() || jobMap == null || jobMap.isEmpty() || poolMap == null || poolMap.isEmpty()) {
                return createEmptyDTO(categoryCode, categoryName);
            }

            Set<Long> categoryJobIds = jobMap.values().stream()
                    .filter(j -> {
                        ResourcePool pool = poolMap.get(j.getPoolId());
                        return pool != null && categories.contains(pool.getPoolName());
                    })
                    .map(JobInfo::getJobId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());

            List<RecruitData> filteredData = dataList.stream()
                    .filter(d -> d != null && categoryJobIds.contains(d.getJobId()))
                    .collect(Collectors.toList());

            Set<Long> respondedJobIds = filteredData.stream()
                    .filter(d -> d.getSendCvNum() != null && d.getSendCvNum() > 0)
                    .map(RecruitData::getJobId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());

            dto.setJobDemand((long) categoryJobIds.size());
            dto.setRespondedJobs((long) respondedJobIds.size());
            dto.setJobResponseRate(calculateRate(dto.getRespondedJobs(), dto.getJobDemand()));

            long resumeSupply = filteredData.stream().mapToLong(d -> d != null && d.getSendCvNum() != null ? d.getSendCvNum() : 0).sum();
            dto.setResumeSupply(resumeSupply);

            long firstScreenPass = filteredData.stream().mapToLong(d -> d != null && d.getPlanPassNum() != null ? d.getPlanPassNum() : 0).sum();
            dto.setFirstScreenPass(firstScreenPass);
            dto.setFirstScreenPassRate(calculateRate(firstScreenPass, resumeSupply));

            long interviewCount = filteredData.stream().mapToLong(d -> d != null && d.getDeptPassNum() != null ? d.getDeptPassNum() : 0).sum();
            dto.setInterviewCount(interviewCount);
            dto.setSecondScreenPassRate(calculateRate(interviewCount, firstScreenPass));

            long proposedHireCount = filteredData.stream().mapToLong(d -> d != null && d.getInterviewPassNum() != null ? d.getInterviewPassNum() : 0).sum();
            dto.setProposedHireCount(proposedHireCount);
            dto.setInterviewPassRate(calculateRate(proposedHireCount, interviewCount));

            long entryCount = filteredData.stream().mapToLong(d -> d != null && d.getEntryNum() != null ? d.getEntryNum() : 0).sum();
            dto.setEntryCount(entryCount);
            dto.setHireSuccessRate(calculateRate(entryCount, proposedHireCount));
            dto.setJobSatisfactionRate(calculateRate(entryCount, dto.getJobDemand()));

            return dto;
        } catch (Exception e) {
            log.error("计算分类汇总失败: " + categoryName, e);
            return createEmptyDTO(categoryCode, categoryName);
        }
    }

    private String calculateRate(long numerator, long denominator) {
        if (denominator == 0) {
            return "-";
        }
        BigDecimal rate = BigDecimal.valueOf(numerator)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(denominator), 2, RoundingMode.HALF_UP);
        return rate + "%";
    }

    private ResourcePoolSummaryDTO createEmptyDTO(String category, String categoryName) {
        ResourcePoolSummaryDTO dto = new ResourcePoolSummaryDTO();
        dto.setCategory(category);
        dto.setCategoryName(categoryName);
        dto.setJobDemand(0L);
        dto.setRespondedJobs(0L);
        dto.setJobResponseRate("-");
        dto.setResumeSupply(0L);
        dto.setFirstScreenPass(0L);
        dto.setFirstScreenPassRate("-");
        dto.setInterviewCount(0L);
        dto.setSecondScreenPassRate("-");
        dto.setProposedHireCount(0L);
        dto.setInterviewPassRate("-");
        dto.setEntryCount(0L);
        dto.setHireSuccessRate("-");
        dto.setJobSatisfactionRate("-");
        return dto;
    }

    @Override
    public void exportResourcePoolSummary(Map<String, Object> params, HttpServletResponse response) {
        try {
            Result<Object> result = resourcePoolSummary(params);
            List<ResourcePoolSummaryDTO> dataList = (List<ResourcePoolSummaryDTO>) result.getData();

            String fileName = "资源池汇总_" + new Date().getTime() + ".xlsx";
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + URLEncoder.encode(fileName, "UTF-8"));

            EasyExcel.write(response.getOutputStream(), ResourcePoolSummaryDTO.class)
                    .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy())
                    .sheet("资源池汇总")
                    .doWrite(dataList);
        } catch (IOException e) {
            log.error("导出资源池汇总Excel失败", e);
            throw new RuntimeException("导出资源池汇总Excel失败", e);
        }
    }
}