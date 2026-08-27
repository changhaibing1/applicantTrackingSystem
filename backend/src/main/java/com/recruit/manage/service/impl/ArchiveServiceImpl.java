package com.recruit.manage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.recruit.manage.common.Result;
import com.recruit.manage.entity.ArchiveRecruitData;
import com.recruit.manage.entity.RecruitData;
import com.recruit.manage.entity.SysOperLog;
import com.recruit.manage.service.ArchiveRecruitDataService;
import com.recruit.manage.service.ArchiveService;
import com.recruit.manage.service.RecruitDataService;
import com.recruit.manage.service.SysOperLogService;
import com.recruit.manage.utils.CurrentUserContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 招聘数据归档服务实现类
 * 对应API文档模块11，提供招聘数据归档和归档数据查询功能
 * 
 * 归档规则：
 * - 按月归档：归档指定年份月份的所有招聘数据
 * - 按年归档：归档指定年份的所有招聘数据
 * - 归档数据迁移至archive_recruit_data表
 * - 当期表数据标记为已归档(archive_tag=1)
 * - 归档操作自动写入操作日志
 * - 归档数据仅可查询，不可修改删除
 */
@Service
public class ArchiveServiceImpl implements ArchiveService {

    private static final Logger logger = LoggerFactory.getLogger(ArchiveServiceImpl.class);

    private final RecruitDataService recruitDataService;
    private final ArchiveRecruitDataService archiveRecruitDataService;
    private final SysOperLogService sysOperLogService;

    public ArchiveServiceImpl(RecruitDataService recruitDataService, 
                             ArchiveRecruitDataService archiveRecruitDataService,
                             SysOperLogService sysOperLogService) {
        this.recruitDataService = recruitDataService;
        this.archiveRecruitDataService = archiveRecruitDataService;
        this.sysOperLogService = sysOperLogService;
    }

    @Override
    @Transactional
    public Result<Object> executeRecruitArchive(Map<String, Object> params) {
        String periodType = params.get("periodType") != null ? params.get("periodType").toString() : "monthly";
        int year = params.get("year") != null ? Integer.parseInt(params.get("year").toString()) : LocalDateTime.now().getYear();
        int month = params.get("month") != null ? Integer.parseInt(params.get("month").toString()) : LocalDateTime.now().getMonthValue();

        logger.info("========== 开始执行招聘数据归档任务 ==========");
        logger.info("归档类型: {}, 年份: {}, 月份: {}", periodType, year, month);

        LocalDateTime startTime;
        LocalDateTime endTime;
        String operContent;

        if ("yearly".equalsIgnoreCase(periodType)) {
            startTime = LocalDateTime.of(year, 1, 1, 0, 0, 0);
            endTime = LocalDateTime.of(year + 1, 1, 1, 0, 0, 0);
            operContent = String.format("按年归档 - %d年度招聘数据", year);
        } else {
            YearMonth yearMonth = YearMonth.of(year, month);
            startTime = yearMonth.atDay(1).atStartOfDay();
            endTime = yearMonth.plusMonths(1).atDay(1).atStartOfDay();
            operContent = String.format("按月归档 - %d年%d月招聘数据", year, month);
        }

        LambdaQueryWrapper<RecruitData> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecruitData::getArchiveTag, 0);
        wrapper.ge(RecruitData::getCreateTime, startTime);
        wrapper.lt(RecruitData::getCreateTime, endTime);

        List<RecruitData> dataToArchive = recruitDataService.list(wrapper);
        int count = dataToArchive.size();

        logger.info("查询到 {} 条需要归档的招聘数据", count);

        if (count > 0) {
            List<ArchiveRecruitData> archiveDataList = dataToArchive.stream()
                    .map(this::convertToArchiveData)
                    .collect(Collectors.toList());

            archiveRecruitDataService.saveBatch(archiveDataList);

            for (RecruitData data : dataToArchive) {
                data.setArchiveTag(1);
            }
            recruitDataService.updateBatchById(dataToArchive);

            logger.info("成功归档 {} 条招聘数据", count);
        }

        saveArchiveOperLog(count, periodType, year, month, startTime, endTime, operContent);

        logger.info("========== 招聘数据归档任务执行完毕 ==========");

        return Result.success("成功归档 " + count + " 条招聘数据");
    }

    @Override
    public Result<Object> queryArchiveRecruitData(Map<String, Object> params) {
        int page = params.get("page") != null ? Integer.parseInt(params.get("page").toString()) : 1;
        int size = params.get("size") != null ? Integer.parseInt(params.get("size").toString()) : 10;

        LambdaQueryWrapper<ArchiveRecruitData> wrapper = buildArchiveQueryWrapper(params);
        wrapper.orderByDesc(ArchiveRecruitData::getCreateTime);

        Page<ArchiveRecruitData> pageObj = new Page<>(page, size);
        IPage<ArchiveRecruitData> result = archiveRecruitDataService.page(pageObj, wrapper);

        return Result.success(result.getRecords(), result.getTotal());
    }

    @Override
    public Result<Object> getArchiveRecruitData(Long dataId) {
        ArchiveRecruitData data = archiveRecruitDataService.getById(dataId);
        if (data == null) {
            return Result.fail("归档数据不存在");
        }
        return Result.success(data);
    }

    @Override
    public Result<Object> getArchiveStats() {
        Map<String, Object> stats = new HashMap<>();

        long totalCount = archiveRecruitDataService.count();
        stats.put("totalArchiveCount", totalCount);

        LambdaQueryWrapper<ArchiveRecruitData> currentMonthWrapper = new LambdaQueryWrapper<>();
        YearMonth currentMonth = YearMonth.now();
        currentMonthWrapper.ge(ArchiveRecruitData::getCreateTime, currentMonth.atDay(1).atStartOfDay());
        stats.put("currentMonthCount", archiveRecruitDataService.count(currentMonthWrapper));

        return Result.success(stats);
    }

    /**
     * 将RecruitData转换为ArchiveRecruitData
     */
    private ArchiveRecruitData convertToArchiveData(RecruitData data) {
        ArchiveRecruitData archiveData = new ArchiveRecruitData();
        archiveData.setSupplierId(data.getSupplierId());
        archiveData.setJobId(data.getJobId());
        archiveData.setContractId(data.getContractId());
        archiveData.setSendCvNum(data.getSendCvNum());
        archiveData.setPlanPassNum(data.getPlanPassNum());
        archiveData.setDeptPassNum(data.getDeptPassNum());
        archiveData.setInterviewDay(data.getInterviewDay());
        archiveData.setInterviewPassNum(data.getInterviewPassNum());
        archiveData.setEntryNum(data.getEntryNum());
        archiveData.setRemark(data.getRemark());
        archiveData.setCreateUser(data.getCreateUser());
        archiveData.setCreateTime(data.getCreateTime());
        archiveData.setUpdateTime(data.getUpdateTime());
        archiveData.setArchiveTag(1);
        return archiveData;
    }

    /**
     * 构建归档数据查询条件
     */
    private LambdaQueryWrapper<ArchiveRecruitData> buildArchiveQueryWrapper(Map<String, Object> params) {
        LambdaQueryWrapper<ArchiveRecruitData> wrapper = new LambdaQueryWrapper<>();

        if (params.get("supplierId") != null) {
            wrapper.eq(ArchiveRecruitData::getSupplierId, Long.parseLong(params.get("supplierId").toString()));
        }
        if (params.get("jobId") != null) {
            wrapper.eq(ArchiveRecruitData::getJobId, Long.parseLong(params.get("jobId").toString()));
        }
        if (params.get("startTime") != null) {
            wrapper.ge(ArchiveRecruitData::getCreateTime, params.get("startTime").toString());
        }
        if (params.get("endTime") != null) {
            wrapper.le(ArchiveRecruitData::getCreateTime, params.get("endTime").toString());
        }

        return wrapper;
    }

    /**
     * 保存归档操作日志
     */
    private void saveArchiveOperLog(int count, String periodType, int year, int month,
                                    LocalDateTime startTime, LocalDateTime endTime, String operContent) {
        SysOperLog operLog = new SysOperLog();
        operLog.setOperUserId(CurrentUserContext.getUserId());
        operLog.setOperUsername(CurrentUserContext.getUsername());
        operLog.setOperIp("127.0.0.1");
        operLog.setOperType("归档");
        operLog.setOperContent(operContent);
        operLog.setBeforeData(String.format("{\"periodType\":\"%s\",\"year\":%d,\"month\":%d,\"startTime\":\"%s\",\"endTime\":\"%s\"}",
                periodType, year, month, startTime, endTime));
        operLog.setAfterData(String.format("{\"archiveCount\":%d}", count));
        operLog.setCreateTime(LocalDateTime.now());
        operLog.setArchiveTag(0);

        sysOperLogService.save(operLog);

        logger.info("归档操作日志已记录 - 用户: {}, 归档数量: {}", operLog.getOperUsername(), count);
    }
}