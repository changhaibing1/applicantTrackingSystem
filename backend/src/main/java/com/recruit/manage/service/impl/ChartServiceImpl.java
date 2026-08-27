package com.recruit.manage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.recruit.manage.common.Result;
import com.recruit.manage.entity.*;
import com.recruit.manage.mapper.*;
import com.recruit.manage.service.ChartService;
import com.recruit.manage.utils.CurrentUserContext;
import com.recruit.manage.utils.StatCalculateUtil;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 图表数据服务实现类
 * 对应API文档模块7，提供图表数据查询功能，数据格式适配ECharts组件
 * 
 * 核心功能：
 * 1. 供应商投递量柱状图：按供应商汇总简历投递量
 * 2. 转化率折线图：按时间维度展示各阶段转化率变化趋势
 * 3. 资源池入场人数饼图：按资源池展示入场人数分布
 * 4. 月度趋势图：按月份展示各指标趋势
 * 5. 图表下钻明细：点击图表维度查看岗位级别详细数据
 * 
 * 权限适配：所有接口自动应用行级数据隔离，供应商仅查看自身数据
 */
@Service
public class ChartServiceImpl implements ChartService {

    private final RecruitDataMapper recruitDataMapper;
    private final JobInfoMapper jobInfoMapper;
    private final SupplierInfoMapper supplierInfoMapper;
    private final ResourcePoolMapper resourcePoolMapper;
    private final ContractInfoMapper contractInfoMapper;
    private final SysUserMapper sysUserMapper;

    public ChartServiceImpl(RecruitDataMapper recruitDataMapper, JobInfoMapper jobInfoMapper,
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
    public Result<Object> supplierCvBar(Map<String, Object> params) {
        Long userId = CurrentUserContext.getUserId();
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            return Result.fail("用户信息不存在");
        }

        List<RecruitData> dataList = queryRecruitData(params, user.getSupplierId());

        Map<Long, Integer> supplierCvMap = new LinkedHashMap<>();
        Map<Long, String> supplierNameMap = new HashMap<>();

        for (RecruitData data : dataList) {
            Long supplierId = data.getSupplierId();
            supplierCvMap.merge(supplierId, data.getSendCvNum() != null ? data.getSendCvNum() : 0, Integer::sum);

            if (!supplierNameMap.containsKey(supplierId)) {
                SupplierInfo supplier = supplierInfoMapper.selectById(supplierId);
                supplierNameMap.put(supplierId, supplier != null ? supplier.getSupplierName() : "未知供应商");
            }
        }

        List<String> xAxis = new ArrayList<>();
        List<Integer> cvData = new ArrayList<>();

        for (Map.Entry<Long, Integer> entry : supplierCvMap.entrySet()) {
            xAxis.add(supplierNameMap.get(entry.getKey()));
            cvData.add(entry.getValue());
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("xAxis", xAxis);
        
        List<Map<String, Object>> series = new ArrayList<>();
        Map<String, Object> seriesItem = new LinkedHashMap<>();
        seriesItem.put("name", "简历投递量");
        seriesItem.put("type", "bar");
        seriesItem.put("data", cvData);
        seriesItem.put("barWidth", "50%");
        series.add(seriesItem);
        
        result.put("series", series);
        result.put("title", "供应商投递量统计");

        return Result.success(result);
    }

    @Override
    public Result<Object> rateLineChart(Map<String, Object> params) {
        Long userId = CurrentUserContext.getUserId();
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            return Result.fail("用户信息不存在");
        }

        String period = params.get("period") != null ? params.get("period").toString() : "month";
        List<RecruitData> dataList = queryRecruitData(params, user.getSupplierId());

        Map<String, int[]> periodData = new TreeMap<>();

        for (RecruitData data : dataList) {
            if (data.getCreateTime() == null) continue;

            String key;
            int year = data.getCreateTime().getYear();
            int month = data.getCreateTime().getMonthValue();

            switch (period) {
                case "quarter":
                    int quarter = (month - 1) / 3 + 1;
                    key = String.format("%d-Q%d", year, quarter);
                    break;
                case "year":
                    key = String.format("%d", year);
                    break;
                default:
                    key = String.format("%d-%02d", year, month);
            }

            int[] values = periodData.computeIfAbsent(key, k -> new int[]{0, 0, 0, 0, 0});
            values[0] += data.getSendCvNum() != null ? data.getSendCvNum() : 0;
            values[1] += data.getPlanPassNum() != null ? data.getPlanPassNum() : 0;
            values[2] += data.getDeptPassNum() != null ? data.getDeptPassNum() : 0;
            values[3] += data.getInterviewPassNum() != null ? data.getInterviewPassNum() : 0;
            values[4] += data.getEntryNum() != null ? data.getEntryNum() : 0;
        }

        List<String> xAxis = new ArrayList<>(periodData.keySet());
        List<BigDecimal> firstScreenRates = new ArrayList<>();
        List<BigDecimal> secondScreenRates = new ArrayList<>();
        List<BigDecimal> interviewRates = new ArrayList<>();
        List<BigDecimal> recruitSuccessRates = new ArrayList<>();

        for (String key : xAxis) {
            int[] values = periodData.get(key);
            int sendCv = values[0];
            int planPass = values[1];
            int deptPass = values[2];
            int interviewPass = values[3];
            int entry = values[4];

            firstScreenRates.add(StatCalculateUtil.calculateFirstScreenRate(planPass, sendCv));
            secondScreenRates.add(StatCalculateUtil.calculateSecondScreenRate(deptPass, planPass));
            interviewRates.add(StatCalculateUtil.calculateInterviewRate(interviewPass, deptPass));
            recruitSuccessRates.add(StatCalculateUtil.calculateRecruitSuccessRate(entry, interviewPass));
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("xAxis", xAxis);

        List<Map<String, Object>> series = new ArrayList<>();
        series.add(createLineSeries("初筛通过率", firstScreenRates));
        series.add(createLineSeries("二筛通过率", secondScreenRates));
        series.add(createLineSeries("面试通过率", interviewRates));
        series.add(createLineSeries("招录成功率", recruitSuccessRates));

        result.put("series", series);
        result.put("title", "转化率趋势图");
        result.put("period", period);

        return Result.success(result);
    }

    @Override
    public Result<Object> poolEntryPie(Map<String, Object> params) {
        Long userId = CurrentUserContext.getUserId();
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            return Result.fail("用户信息不存在");
        }

        List<RecruitData> dataList = queryRecruitData(params, user.getSupplierId());

        Map<Long, Integer> poolEntryMap = new LinkedHashMap<>();
        Map<Long, String> poolNameMap = new HashMap<>();

        for (RecruitData data : dataList) {
            JobInfo job = jobInfoMapper.selectById(data.getJobId());
            if (job == null) continue;

            Long poolId = job.getPoolId();
            poolEntryMap.merge(poolId, data.getEntryNum() != null ? data.getEntryNum() : 0, Integer::sum);

            if (!poolNameMap.containsKey(poolId)) {
                ResourcePool pool = resourcePoolMapper.selectById(poolId);
                poolNameMap.put(poolId, pool != null ? pool.getPoolName() : "未知资源池");
            }
        }

        List<String> legend = new ArrayList<>();
        List<Map<String, Object>> pieData = new ArrayList<>();
        int totalEntry = poolEntryMap.values().stream().mapToInt(Integer::intValue).sum();

        for (Map.Entry<Long, Integer> entry : poolEntryMap.entrySet()) {
            String poolName = poolNameMap.get(entry.getKey());
            int entryNum = entry.getValue();
            
            legend.add(poolName);
            
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", poolName);
            item.put("value", entryNum);
            item.put("percentage", totalEntry > 0 ? StatCalculateUtil.toPercentage(BigDecimal.valueOf(entryNum).divide(BigDecimal.valueOf(totalEntry), 2, java.math.RoundingMode.HALF_UP)) : "0.00%");
            pieData.add(item);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("legend", legend);

        List<Map<String, Object>> series = new ArrayList<>();
        Map<String, Object> seriesItem = new LinkedHashMap<>();
        seriesItem.put("name", "入场人数");
        seriesItem.put("type", "pie");
        seriesItem.put("radius", "55%");
        seriesItem.put("center", Arrays.asList("50%", "50%"));
        seriesItem.put("data", pieData);
        series.add(seriesItem);

        result.put("series", series);
        result.put("title", "资源池入场人数分布");
        result.put("total", totalEntry);

        return Result.success(result);
    }

    @Override
    public Result<Object> monthTrendChart(Map<String, Object> params) {
        Long userId = CurrentUserContext.getUserId();
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            return Result.fail("用户信息不存在");
        }

        Integer year = params.get("year") != null ? Integer.parseInt(params.get("year").toString()) : LocalDateTime.now().getYear();
        Integer startMonth = params.get("startMonth") != null ? Integer.parseInt(params.get("startMonth").toString()) : 1;
        Integer endMonth = params.get("endMonth") != null ? Integer.parseInt(params.get("endMonth").toString()) : 12;

        List<RecruitData> dataList = queryRecruitData(params, user.getSupplierId());

        Map<String, int[]> monthData = new LinkedHashMap<>();
        for (int month = startMonth; month <= endMonth; month++) {
            monthData.put(String.format("%d-%02d", year, month), new int[]{0, 0, 0, 0, 0});
        }

        for (RecruitData data : dataList) {
            if (data.getCreateTime() == null) continue;
            int dataYear = data.getCreateTime().getYear();
            int dataMonth = data.getCreateTime().getMonthValue();
            
            if (dataYear != year || dataMonth < startMonth || dataMonth > endMonth) continue;
            
            String key = String.format("%d-%02d", dataYear, dataMonth);
            int[] values = monthData.get(key);
            if (values != null) {
                values[0] += data.getSendCvNum() != null ? data.getSendCvNum() : 0;
                values[1] += data.getPlanPassNum() != null ? data.getPlanPassNum() : 0;
                values[2] += data.getDeptPassNum() != null ? data.getDeptPassNum() : 0;
                values[3] += data.getInterviewPassNum() != null ? data.getInterviewPassNum() : 0;
                values[4] += data.getEntryNum() != null ? data.getEntryNum() : 0;
            }
        }

        List<String> xAxis = new ArrayList<>(monthData.keySet());
        List<Integer> sendCvData = new ArrayList<>();
        List<Integer> planPassData = new ArrayList<>();
        List<Integer> deptPassData = new ArrayList<>();
        List<Integer> interviewPassData = new ArrayList<>();
        List<Integer> entryData = new ArrayList<>();

        for (String key : xAxis) {
            int[] values = monthData.get(key);
            sendCvData.add(values[0]);
            planPassData.add(values[1]);
            deptPassData.add(values[2]);
            interviewPassData.add(values[3]);
            entryData.add(values[4]);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("xAxis", xAxis);

        List<Map<String, Object>> series = new ArrayList<>();
        series.add(createLineSeries("简历投递量", sendCvData, "line"));
        series.add(createLineSeries("初筛通过量", planPassData, "line"));
        series.add(createLineSeries("复筛通过量", deptPassData, "line"));
        series.add(createLineSeries("面试通过人数", interviewPassData, "line"));
        series.add(createLineSeries("实际入场人数", entryData, "line"));

        result.put("series", series);
        result.put("title", String.format("%d年度招聘趋势图", year));

        return Result.success(result);
    }

    @Override
    public Result<Object> drillDown(Map<String, Object> params) {
        Long userId = CurrentUserContext.getUserId();
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            return Result.fail("用户信息不存在");
        }

        String dimension = params.get("dimension") != null ? params.get("dimension").toString() : "supplier";
        String dimensionValue = params.get("dimensionValue") != null ? params.get("dimensionValue").toString() : "";

        List<RecruitData> dataList = queryRecruitData(params, user.getSupplierId());
        List<Map<String, Object>> result = new ArrayList<>();

        for (RecruitData data : dataList) {
            JobInfo job = jobInfoMapper.selectById(data.getJobId());
            if (job == null) continue;

            boolean match = false;
            switch (dimension) {
                case "supplier":
                    match = data.getSupplierId().toString().equals(dimensionValue);
                    break;
                case "pool":
                    match = job.getPoolId().toString().equals(dimensionValue);
                    break;
                case "xinchuang":
                    match = job.getIsXinchuang().toString().equals(dimensionValue);
                    break;
                case "contract":
                    match = data.getContractId() != null && data.getContractId().toString().equals(dimensionValue);
                    break;
                case "month":
                    if (data.getCreateTime() != null) {
                        String monthStr = String.format("%d-%02d", data.getCreateTime().getYear(), data.getCreateTime().getMonthValue());
                        match = monthStr.equals(dimensionValue);
                    }
                    break;
                default:
                    match = true;
            }

            if (!match) continue;

            Map<String, Object> item = new LinkedHashMap<>();
            item.put("dataId", data.getDataId());
            item.put("jobId", data.getJobId());
            item.put("jobCode", job.getJobCode());
            item.put("jobName", job.getJobCode());

            SupplierInfo supplier = supplierInfoMapper.selectById(data.getSupplierId());
            item.put("supplierId", data.getSupplierId());
            item.put("supplierName", supplier != null ? supplier.getSupplierName() : "");

            ResourcePool pool = resourcePoolMapper.selectById(job.getPoolId());
            item.put("poolId", job.getPoolId());
            item.put("poolName", pool != null ? pool.getPoolName() : "");

            item.put("isXinchuang", job.getIsXinchuang());
            item.put("isXinchuangText", job.getIsXinchuang() == 1 ? "信创" : "非信创");

            ContractInfo contract = contractInfoMapper.selectById(data.getContractId());
            item.put("contractId", data.getContractId());
            item.put("contractNo", contract != null ? contract.getContractNo() : "");

            item.put("sendCvNum", data.getSendCvNum());
            item.put("planPassNum", data.getPlanPassNum());
            item.put("deptPassNum", data.getDeptPassNum());
            item.put("interviewPassNum", data.getInterviewPassNum());
            item.put("entryNum", data.getEntryNum());

            int sendCv = data.getSendCvNum() != null ? data.getSendCvNum() : 0;
            int planPass = data.getPlanPassNum() != null ? data.getPlanPassNum() : 0;
            int deptPass = data.getDeptPassNum() != null ? data.getDeptPassNum() : 0;
            int interviewPass = data.getInterviewPassNum() != null ? data.getInterviewPassNum() : 0;
            int entry = data.getEntryNum() != null ? data.getEntryNum() : 0;

            Map<String, Object> rates = new LinkedHashMap<>();
            rates.put("firstScreenRate", StatCalculateUtil.toPercentage(StatCalculateUtil.calculateFirstScreenRate(planPass, sendCv)));
            rates.put("secondScreenRate", StatCalculateUtil.toPercentage(StatCalculateUtil.calculateSecondScreenRate(deptPass, planPass)));
            rates.put("interviewRate", StatCalculateUtil.toPercentage(StatCalculateUtil.calculateInterviewRate(interviewPass, deptPass)));
            rates.put("recruitSuccessRate", StatCalculateUtil.toPercentage(StatCalculateUtil.calculateRecruitSuccessRate(entry, interviewPass)));
            item.put("rates", rates);

            item.put("createTime", data.getCreateTime());
            result.add(item);
        }

        return Result.success(result, (long) result.size());
    }

    private List<RecruitData> queryRecruitData(Map<String, Object> params, Long supplierId) {
        LambdaQueryWrapper<RecruitData> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecruitData::getArchiveTag, 0);
        if (supplierId != null) {
            wrapper.eq(RecruitData::getSupplierId, supplierId);
        }

        if (params.get("startDate") != null) {
            wrapper.ge(RecruitData::getCreateTime, params.get("startDate"));
        }
        if (params.get("endDate") != null) {
            wrapper.le(RecruitData::getCreateTime, params.get("endDate"));
        }

        return recruitDataMapper.selectList(wrapper);
    }

    private Map<String, Object> createLineSeries(String name, List<BigDecimal> data) {
        Map<String, Object> series = new LinkedHashMap<>();
        series.put("name", name);
        series.put("type", "line");
        series.put("smooth", true);
        series.put("data", data.stream().map(StatCalculateUtil::toDecimalString).toArray());
        return series;
    }

    private Map<String, Object> createLineSeries(String name, List<Integer> data, String type) {
        Map<String, Object> series = new LinkedHashMap<>();
        series.put("name", name);
        series.put("type", type);
        series.put("smooth", true);
        series.put("data", data);
        return series;
    }
}