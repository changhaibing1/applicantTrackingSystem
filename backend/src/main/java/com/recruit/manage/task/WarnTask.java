package com.recruit.manage.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.recruit.manage.entity.*;
import com.recruit.manage.mapper.*;
import com.recruit.manage.service.WarnConfigService;
import com.recruit.manage.service.WarnMsgService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 预警定时任务
 * 对应API文档模块9，每日凌晨执行预警扫描和消息清理
 * 
 * 定时任务列表：
 * 1. scanWarnData(): 每日凌晨00:00扫描全量招聘数据，匹配三类预警
 * 2. cleanExpiredMsg(): 每日凌晨00:30清理超过留存期的消息
 * 
 * 预警类型：
 * 1. 岗位无简历预警：岗位发布后N天无简历投递
 * 2. 岗位入场率预警：入场率低于最低阈值
 * 3. 岗位响应率预警：响应率低于最低阈值
 */
@Component
public class WarnTask {

    private static final Logger logger = LoggerFactory.getLogger(WarnTask.class);

    private final JobInfoMapper jobInfoMapper;
    private final RecruitDataMapper recruitDataMapper;
    private final SupplierInfoMapper supplierInfoMapper;
    private final SysUserMapper sysUserMapper;
    private final WarnConfigService warnConfigService;
    private final WarnMsgService warnMsgService;

    public WarnTask(JobInfoMapper jobInfoMapper, RecruitDataMapper recruitDataMapper,
                   SupplierInfoMapper supplierInfoMapper, SysUserMapper sysUserMapper,
                   WarnConfigService warnConfigService, WarnMsgService warnMsgService) {
        this.jobInfoMapper = jobInfoMapper;
        this.recruitDataMapper = recruitDataMapper;
        this.supplierInfoMapper = supplierInfoMapper;
        this.sysUserMapper = sysUserMapper;
        this.warnConfigService = warnConfigService;
        this.warnMsgService = warnMsgService;
    }

    /**
     * 每日凌晨00:00扫描全量招聘数据，匹配三类预警
     * 
     * 扫描逻辑：
     * 1. 查询所有岗位信息
     * 2. 查询所有招聘数据并按岗位分组
     * 3. 对每个岗位进行三类预警检查
     * 4. 触发预警时生成站内消息推送给对应供应商和甲方管理员
     */
    @Scheduled(cron = "0 0 0 * * ?")
    public void scanWarnData() {
        logger.info("========== 开始执行预警扫描任务 ==========");
        
        int noCvDays = warnConfigService.getNoCvWarnDays();
        double minEntryRate = warnConfigService.getMinEntryRate();
        double minResponseRate = warnConfigService.getMinResponseRate();
        int msgKeepDays = warnConfigService.getMsgKeepDays();

        logger.info("预警配置 - 无简历预警天数: {}, 最低入场率: {}, 最低响应率: {}, 消息保留天数: {}", 
                noCvDays, minEntryRate, minResponseRate, msgKeepDays);

        List<JobInfo> allJobs = jobInfoMapper.selectList(new LambdaQueryWrapper<>());
        logger.info("共查询到 {} 个岗位", allJobs.size());

        List<RecruitData> allData = recruitDataMapper.selectList(new LambdaQueryWrapper<RecruitData>()
                .eq(RecruitData::getArchiveTag, 0));
        logger.info("共查询到 {} 条招聘数据", allData.size());

        Map<Long, List<RecruitData>> dataByJob = allData.stream()
                .collect(Collectors.groupingBy(RecruitData::getJobId));

        List<SysUser> adminUsers = sysUserMapper.selectList(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getStatus, 1));

        int warnCount = 0;
        for (JobInfo job : allJobs) {
            Long jobId = job.getJobId();
            String jobCode = job.getJobCode();
            String jobName = jobCode;

            List<RecruitData> jobDataList = dataByJob.getOrDefault(jobId, List.of());

            boolean hasNoCvWarn = checkNoCvWarn(job, jobDataList, noCvDays);
            boolean hasEntryRateWarn = checkEntryRateWarn(jobDataList, minEntryRate);
            boolean hasResponseRateWarn = checkResponseRateWarn(job, jobDataList, minResponseRate);

            if (hasNoCvWarn || hasEntryRateWarn || hasResponseRateWarn) {
                warnCount++;
                sendWarnMessages(job, jobDataList, hasNoCvWarn, hasEntryRateWarn, 
                        hasResponseRateWarn, minEntryRate, minResponseRate, adminUsers, msgKeepDays);
            }
        }

        logger.info("预警扫描完成，共触发 {} 条预警", warnCount);
        logger.info("========== 预警扫描任务执行完毕 ==========");
    }

    /**
     * 每日凌晨00:30清理超过留存期的消息
     */
    @Scheduled(cron = "0 30 0 * * ?")
    public void cleanExpiredMsg() {
        logger.info("========== 开始执行消息清理任务 ==========");
        
        warnMsgService.cleanExpiredMsg();
        
        logger.info("消息清理任务执行完毕");
    }

    /**
     * 检查岗位无简历预警
     * 
     * @param job 岗位信息
     * @param dataList 该岗位的招聘数据列表
     * @param noCvDays 预警天数阈值
     * @return 是否触发预警
     */
    private boolean checkNoCvWarn(JobInfo job, List<RecruitData> dataList, int noCvDays) {
        if (job.getPublishDate() == null) {
            return false;
        }

        LocalDate publishDate = job.getPublishDate();
        long daysSincePublish = ChronoUnit.DAYS.between(publishDate, LocalDate.now());

        int totalSendCv = dataList.stream()
                .mapToInt(d -> d.getSendCvNum() != null ? d.getSendCvNum() : 0)
                .sum();

        return daysSincePublish > noCvDays && totalSendCv == 0;
    }

    /**
     * 检查岗位入场率预警
     * 
     * @param dataList 该岗位的招聘数据列表
     * @param minEntryRate 最低入场率阈值
     * @return 是否触发预警
     */
    private boolean checkEntryRateWarn(List<RecruitData> dataList, double minEntryRate) {
        int totalSendCv = dataList.stream()
                .mapToInt(d -> d.getSendCvNum() != null ? d.getSendCvNum() : 0)
                .sum();
        
        int totalEntry = dataList.stream()
                .mapToInt(d -> d.getEntryNum() != null ? d.getEntryNum() : 0)
                .sum();

        if (totalSendCv == 0) {
            return false;
        }

        double entryRate = (double) totalEntry / totalSendCv;
        return entryRate < minEntryRate;
    }

    /**
     * 检查岗位响应率预警
     * 
     * 岗位响应率 = 被响应岗位数 ÷ 岗位需求总数
     * 被响应岗位：该岗位有简历投递（sendCvNum > 0）
     * 
     * @param job 岗位信息
     * @param dataList 该岗位的招聘数据列表
     * @param minResponseRate 最低响应率阈值
     * @return 是否触发预警
     */
    private boolean checkResponseRateWarn(JobInfo job, List<RecruitData> dataList, double minResponseRate) {
        int totalSendCv = dataList.stream()
                .mapToInt(d -> d.getSendCvNum() != null ? d.getSendCvNum() : 0)
                .sum();

        int respondedJobs = totalSendCv > 0 ? 1 : 0;
        int totalJobs = 1;

        double responseRate = respondedJobs > 0 ? (double) respondedJobs / totalJobs : 0;
        return responseRate < minResponseRate;
    }

    /**
     * 发送预警消息
     * 
     * @param job 岗位信息
     * @param dataList 该岗位的招聘数据列表
     * @param hasNoCvWarn 是否触发无简历预警
     * @param hasEntryRateWarn 是否触发入场率预警
     * @param hasResponseRateWarn 是否触发响应率预警
     * @param minEntryRate 最低入场率阈值
     * @param minResponseRate 最低响应率阈值
     * @param adminUsers 管理员用户列表
     * @param msgKeepDays 消息保留天数
     */
    private void sendWarnMessages(JobInfo job, List<RecruitData> dataList,
                                  boolean hasNoCvWarn, boolean hasEntryRateWarn, boolean hasResponseRateWarn,
                                  double minEntryRate, double minResponseRate,
                                  List<SysUser> adminUsers, int msgKeepDays) {
        StringBuilder titleBuilder = new StringBuilder("岗位预警");
        StringBuilder contentBuilder = new StringBuilder();
        
        contentBuilder.append("岗位编码: ").append(job.getJobCode()).append("\n");
        contentBuilder.append("岗位名称: ").append(job.getJobCode()).append("\n");
        
        if (hasNoCvWarn) {
            titleBuilder.append("【无简历】");
            contentBuilder.append("预警类型: 岗位无简历\n");
            contentBuilder.append("预警说明: 岗位发布后超过").append(warnConfigService.getNoCvWarnDays())
                    .append("天无简历投递，请关注该岗位招聘进度\n");
        }
        
        if (hasEntryRateWarn) {
            titleBuilder.append("【入场率低】");
            int totalSendCv = dataList.stream()
                    .mapToInt(d -> d.getSendCvNum() != null ? d.getSendCvNum() : 0)
                    .sum();
            int totalEntry = dataList.stream()
                    .mapToInt(d -> d.getEntryNum() != null ? d.getEntryNum() : 0)
                    .sum();
            double entryRate = totalSendCv > 0 ? (double) totalEntry / totalSendCv : 0;
            
            contentBuilder.append("预警类型: 入场率低于阈值\n");
            contentBuilder.append("当前入场率: ").append(String.format("%.2f%%", entryRate * 100)).append("\n");
            contentBuilder.append("最低阈值: ").append(String.format("%.2f%%", minEntryRate * 100)).append("\n");
            contentBuilder.append("简历投递量: ").append(totalSendCv).append("\n");
            contentBuilder.append("实际入场人数: ").append(totalEntry).append("\n");
        }
        
        if (hasResponseRateWarn) {
            titleBuilder.append("【响应率低】");
            int totalSendCv = dataList.stream()
                    .mapToInt(d -> d.getSendCvNum() != null ? d.getSendCvNum() : 0)
                    .sum();
            int respondedJobs = totalSendCv > 0 ? 1 : 0;
            double responseRate = respondedJobs > 0 ? (double) respondedJobs / 1 : 0;
            
            contentBuilder.append("预警类型: 响应率低于阈值\n");
            contentBuilder.append("当前响应率: ").append(String.format("%.2f%%", responseRate * 100)).append("\n");
            contentBuilder.append("最低阈值: ").append(String.format("%.2f%%", minResponseRate * 100)).append("\n");
        }
        
        contentBuilder.append("预警时间: ").append(LocalDateTime.now());

        String title = titleBuilder.toString();
        String content = contentBuilder.toString();

        final Long supplierId;
        if (!dataList.isEmpty()) {
            supplierId = dataList.get(0).getSupplierId();
        } else {
            supplierId = null;
        }

        List<Long> targetUserIds = adminUsers.stream()
                .filter(u -> supplierId == null || u.getSupplierId() == null || u.getSupplierId().equals(supplierId))
                .map(SysUser::getUserId)
                .distinct()
                .collect(Collectors.toList());

        for (Long userId : targetUserIds) {
            warnMsgService.sendWarnMsg(userId, supplierId, title, content, msgKeepDays);
            logger.info("发送预警消息给用户 {} (供应商ID: {}): {}", userId, supplierId, title);
        }
    }
}