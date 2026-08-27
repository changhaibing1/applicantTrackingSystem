package com.recruit.manage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.recruit.manage.common.Result;
import com.recruit.manage.entity.*;
import com.recruit.manage.mapper.*;
import com.recruit.manage.service.DashboardService;
import com.recruit.manage.utils.CurrentUserContext;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DashboardServiceImpl implements DashboardService {

    private final SupplierRegisterMapper supplierRegisterMapper;
    private final RecruitDataMapper recruitDataMapper;
    private final JobInfoMapper jobInfoMapper;
    private final ContractInfoMapper contractInfoMapper;
    private final SupplierInfoMapper supplierInfoMapper;
    private final ResourcePoolMapper resourcePoolMapper;

    private static final List<String> POOL_CATEGORIES = Arrays.asList(
            "安全服务类", "测试服务类", "基础架构运维类", "交易系统研发类",
            "数据库运维类", "数据平台研发类", "数据运维类", "网络运维类",
            "业务支持类_涉车研发", "业务支持类_涉车运维"
    );

    public DashboardServiceImpl(SupplierRegisterMapper supplierRegisterMapper,
                                RecruitDataMapper recruitDataMapper,
                                JobInfoMapper jobInfoMapper,
                                ContractInfoMapper contractInfoMapper,
                                SupplierInfoMapper supplierInfoMapper,
                                ResourcePoolMapper resourcePoolMapper) {
        this.supplierRegisterMapper = supplierRegisterMapper;
        this.recruitDataMapper = recruitDataMapper;
        this.jobInfoMapper = jobInfoMapper;
        this.contractInfoMapper = contractInfoMapper;
        this.supplierInfoMapper = supplierInfoMapper;
        this.resourcePoolMapper = resourcePoolMapper;
    }

    @Override
    public Result<Object> overview(Map<String, Object> params) {
        Long supplierId = CurrentUserContext.getSupplierId();

        Map<String, Object> result = new LinkedHashMap<>();

        if (supplierId != null) {
            SupplierInfo supplier = supplierInfoMapper.selectById(supplierId);
            result.put("totalSupplier", supplier != null ? 1 : 0);
        } else {
            LambdaQueryWrapper<SupplierRegister> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SupplierRegister::getAuditStatus, 1);
            result.put("totalSupplier", supplierRegisterMapper.selectCount(wrapper));
        }

        LambdaQueryWrapper<RecruitData> recruitWrapper = new LambdaQueryWrapper<>();
        recruitWrapper.eq(RecruitData::getArchiveTag, 0);
        applyDateFilter(recruitWrapper, params);
        if (supplierId != null) {
            recruitWrapper.eq(RecruitData::getSupplierId, supplierId);
        }
        result.put("totalRecruit", recruitDataMapper.selectCount(recruitWrapper));

        LambdaQueryWrapper<JobInfo> jobWrapper = new LambdaQueryWrapper<>();
        if (supplierId != null) {
            SupplierInfo supplier = supplierInfoMapper.selectById(supplierId);
            if (supplier != null && supplier.getSupplierName() != null) {
                jobWrapper.eq(JobInfo::getSupplierName, supplier.getSupplierName());
            }
        }
        result.put("totalJob", jobInfoMapper.selectCount(jobWrapper));

        LambdaQueryWrapper<ContractInfo> contractWrapper = new LambdaQueryWrapper<>();
        if (supplierId != null) {
            contractWrapper.eq(ContractInfo::getSupplierId, supplierId);
        }
        result.put("totalContract", contractInfoMapper.selectCount(contractWrapper));

        return Result.success(result);
    }

    @Override
    public Result<Object> supplierCv(Map<String, Object> params) {
        Long supplierId = CurrentUserContext.getSupplierId();

        LambdaQueryWrapper<RecruitData> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecruitData::getArchiveTag, 0);
        applyDateFilter(wrapper, params);

        if (supplierId != null) {
            wrapper.eq(RecruitData::getSupplierId, supplierId);
        }

        List<RecruitData> dataList = recruitDataMapper.selectList(wrapper);

        Map<Long, Integer> cvMap = new LinkedHashMap<>();
        Map<Long, String> nameMap = new HashMap<>();

        for (RecruitData data : dataList) {
            Long sid = data.getSupplierId();
            cvMap.merge(sid, data.getSendCvNum() != null ? data.getSendCvNum() : 0, Integer::sum);
            if (!nameMap.containsKey(sid)) {
                SupplierInfo s = supplierInfoMapper.selectById(sid);
                nameMap.put(sid, s != null ? s.getSupplierName() : "未知供应商");
            }
        }

        List<Map.Entry<Long, Integer>> sorted = cvMap.entrySet().stream()
                .sorted(Map.Entry.<Long, Integer>comparingByValue().reversed())
                .limit(6)
                .collect(Collectors.toList());

        List<String> names = new ArrayList<>();
        List<Integer> values = new ArrayList<>();
        for (Map.Entry<Long, Integer> entry : sorted) {
            names.add(nameMap.get(entry.getKey()));
            values.add(entry.getValue());
        }

        if (names.isEmpty()) {
            for (int i = 0; i < 6; i++) {
                names.add("供应商" + (i + 1));
                values.add(0);
            }
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("xAxis", names);
        result.put("series", Collections.singletonMap("data", values));
        return Result.success(result);
    }

    @Override
    public Result<Object> conversionRate(Map<String, Object> params) {
        Long supplierId = CurrentUserContext.getSupplierId();

        LambdaQueryWrapper<RecruitData> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecruitData::getArchiveTag, 0);
        applyDateFilter(wrapper, params);
        if (supplierId != null) {
            wrapper.eq(RecruitData::getSupplierId, supplierId);
        }

        List<RecruitData> dataList = recruitDataMapper.selectList(wrapper);

        int currentYear = LocalDateTime.now().getYear();
        Map<Integer, int[]> monthlyData = new LinkedHashMap<>();
        for (int m = 1; m <= 12; m++) {
            monthlyData.put(m, new int[]{0, 0});
        }

        for (RecruitData data : dataList) {
            if (data.getCreateTime() == null) continue;
            if (data.getCreateTime().getYear() != currentYear) continue;
            int month = data.getCreateTime().getMonthValue();
            int[] arr = monthlyData.get(month);
            arr[0] += data.getSendCvNum() != null ? data.getSendCvNum() : 0;
            arr[1] += data.getPlanPassNum() != null ? data.getPlanPassNum() : 0;
        }

        List<String> months = new ArrayList<>();
        List<BigDecimal> rates = new ArrayList<>();
        for (int m = 1; m <= 12; m++) {
            months.add(m + "月");
            int[] arr = monthlyData.get(m);
            int total = arr[0];
            int responded = arr[1];
            if (total > 0) {
                rates.add(BigDecimal.valueOf(responded * 100.0 / total).setScale(2, RoundingMode.HALF_UP));
            } else {
                rates.add(BigDecimal.ZERO);
            }
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("xAxis", months);
        result.put("series", Collections.singletonMap("data", rates));
        return Result.success(result);
    }

    @Override
    public Result<Object> poolRatio(Map<String, Object> params) {
        Long supplierId = CurrentUserContext.getSupplierId();

        LambdaQueryWrapper<RecruitData> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecruitData::getArchiveTag, 0);
        applyDateFilter(wrapper, params);
        if (supplierId != null) {
            wrapper.eq(RecruitData::getSupplierId, supplierId);
        }

        List<RecruitData> dataList = recruitDataMapper.selectList(wrapper);

        Map<String, Integer> poolEntryMap = new LinkedHashMap<>();
        for (String cat : POOL_CATEGORIES) {
            poolEntryMap.put(cat, 0);
        }
        poolEntryMap.put("其他", 0);

        for (RecruitData data : dataList) {
            String category = data.getResourcePoolCategory();
            int entryNum = data.getEntryNum() != null ? data.getEntryNum() : 0;
            if (category == null || category.isEmpty()) {
                JobInfo job = jobInfoMapper.selectById(data.getJobId());
                if (job != null && job.getPoolId() != null) {
                    ResourcePool pool = resourcePoolMapper.selectById(job.getPoolId());
                    if (pool != null) {
                        category = pool.getPoolName();
                    }
                }
            }
            if (category != null && !category.isEmpty()) {
                if (poolEntryMap.containsKey(category)) {
                    poolEntryMap.merge(category, entryNum, Integer::sum);
                } else {
                    poolEntryMap.merge("其他", entryNum, Integer::sum);
                }
            } else {
                poolEntryMap.merge("其他", entryNum, Integer::sum);
            }
        }

        List<Map<String, Object>> pieData = new ArrayList<>();
        int total = poolEntryMap.values().stream().mapToInt(Integer::intValue).sum();

        for (Map.Entry<String, Integer> entry : poolEntryMap.entrySet()) {
            if (entry.getValue() > 0 || POOL_CATEGORIES.contains(entry.getKey())) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("name", entry.getKey());
                item.put("value", entry.getValue());
                if (total > 0) {
                    item.put("percentage", BigDecimal.valueOf(entry.getValue() * 100.0 / total).setScale(2, RoundingMode.HALF_UP));
                } else {
                    item.put("percentage", BigDecimal.ZERO);
                }
                pieData.add(item);
            }
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("data", pieData);
        result.put("total", total);
        return Result.success(result);
    }

    @Override
    public Result<Object> monthTrend(Map<String, Object> params) {
        Long supplierId = CurrentUserContext.getSupplierId();

        LambdaQueryWrapper<RecruitData> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecruitData::getArchiveTag, 0);
        applyDateFilter(wrapper, params);
        if (supplierId != null) {
            wrapper.eq(RecruitData::getSupplierId, supplierId);
        }

        List<RecruitData> dataList = recruitDataMapper.selectList(wrapper);

        int currentYear = LocalDateTime.now().getYear();
        Map<Integer, Integer> monthlyEntry = new LinkedHashMap<>();
        for (int m = 1; m <= 12; m++) {
            monthlyEntry.put(m, 0);
        }

        for (RecruitData data : dataList) {
            if (data.getCreateTime() == null) continue;
            if (data.getCreateTime().getYear() != currentYear) continue;
            int month = data.getCreateTime().getMonthValue();
            int entryNum = data.getEntryNum() != null ? data.getEntryNum() : 0;
            monthlyEntry.merge(month, entryNum, Integer::sum);
        }

        List<String> months = new ArrayList<>();
        List<Integer> values = new ArrayList<>();
        for (int m = 1; m <= 12; m++) {
            months.add(m + "月");
            values.add(monthlyEntry.get(m));
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("xAxis", months);
        result.put("series", Collections.singletonMap("data", values));
        return Result.success(result);
    }

    private void applyDateFilter(LambdaQueryWrapper<RecruitData> wrapper, Map<String, Object> params) {
        if (params == null) return;
        if (params.get("startDate") != null && !params.get("startDate").toString().isEmpty()) {
            wrapper.ge(RecruitData::getCreateTime, params.get("startDate"));
        }
        if (params.get("endDate") != null && !params.get("endDate").toString().isEmpty()) {
            wrapper.le(RecruitData::getCreateTime, params.get("endDate"));
        }
    }
}