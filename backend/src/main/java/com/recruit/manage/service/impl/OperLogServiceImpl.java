package com.recruit.manage.service.impl;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.write.style.column.LongestMatchColumnWidthStyleStrategy;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.recruit.manage.common.Result;
import com.recruit.manage.entity.ArchiveOperLog;
import com.recruit.manage.entity.SysOperLog;
import com.recruit.manage.service.ArchiveOperLogService;
import com.recruit.manage.service.OperLogService;
import com.recruit.manage.service.SysOperLogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 操作日志服务实现类
 * 对应API文档模块10，提供日志查询、导出和归档功能
 * 
 * 日志归档规则：
 * - 每年自动将满1年的日志迁移至archive_oper_log归档表
 * - 归档日志仅可查询导出，不可删除修改
 */
@Service
public class OperLogServiceImpl implements OperLogService {

    private static final Logger logger = LoggerFactory.getLogger(OperLogServiceImpl.class);

    private final SysOperLogService sysOperLogService;
    private final ArchiveOperLogService archiveOperLogService;

    public OperLogServiceImpl(SysOperLogService sysOperLogService, ArchiveOperLogService archiveOperLogService) {
        this.sysOperLogService = sysOperLogService;
        this.archiveOperLogService = archiveOperLogService;
    }

    @Override
    public Result<Object> queryCurrentLogs(Map<String, Object> params) {
        int pageNum = params.get("pageNum") != null ? Integer.parseInt(params.get("pageNum").toString()) : 1;
        int pageSize = params.get("pageSize") != null ? Integer.parseInt(params.get("pageSize").toString()) : 10;

        LambdaQueryWrapper<SysOperLog> wrapper = buildQueryWrapper(params);
        wrapper.eq(SysOperLog::getArchiveTag, 0);
        wrapper.orderByDesc(SysOperLog::getCreateTime);

        Page<SysOperLog> pageObj = new Page<>(pageNum, pageSize);
        IPage<SysOperLog> result = sysOperLogService.page(pageObj, wrapper);

        return Result.success(result.getRecords(), result.getTotal());
    }

    @Override
    public Result<Object> queryArchiveLogs(Map<String, Object> params) {
        int pageNum = params.get("pageNum") != null ? Integer.parseInt(params.get("pageNum").toString()) : 1;
        int pageSize = params.get("pageSize") != null ? Integer.parseInt(params.get("pageSize").toString()) : 10;

        LambdaQueryWrapper<ArchiveOperLog> wrapper = buildArchiveQueryWrapper(params);
        wrapper.orderByDesc(ArchiveOperLog::getCreateTime);

        Page<ArchiveOperLog> pageObj = new Page<>(pageNum, pageSize);
        IPage<ArchiveOperLog> result = archiveOperLogService.page(pageObj, wrapper);

        return Result.success(result.getRecords(), result.getTotal());
    }

    @Override
    public Result<Object> getLogById(Long logId) {
        SysOperLog log = sysOperLogService.getById(logId);
        if (log != null) {
            return Result.success(log);
        }
        
        ArchiveOperLog archiveLog = archiveOperLogService.getById(logId);
        if (archiveLog != null) {
            return Result.success(archiveLog);
        }
        
        return Result.fail("日志记录不存在");
    }

    @Override
    public byte[] exportCurrentLogs(Map<String, Object> params) {
        LambdaQueryWrapper<SysOperLog> wrapper = buildQueryWrapper(params);
        wrapper.eq(SysOperLog::getArchiveTag, 0);
        wrapper.orderByDesc(SysOperLog::getCreateTime);

        List<SysOperLog> logs = sysOperLogService.list(wrapper);
        return exportLogsToExcel(logs);
    }

    @Override
    public byte[] exportArchiveLogs(Map<String, Object> params) {
        LambdaQueryWrapper<ArchiveOperLog> wrapper = buildArchiveQueryWrapper(params);
        wrapper.orderByDesc(ArchiveOperLog::getCreateTime);

        List<ArchiveOperLog> logs = archiveOperLogService.list(wrapper);
        return exportArchiveLogsToExcel(logs);
    }

    @Override
    @Transactional
    public int executeArchive() {
        LocalDateTime oneYearAgo = LocalDateTime.now().minusYears(1);
        
        logger.info("========== 开始执行日志归档任务 ==========");
        logger.info("归档时间点: {}, 将归档此时间之前的日志", oneYearAgo);

        LambdaQueryWrapper<SysOperLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysOperLog::getArchiveTag, 0);
        wrapper.lt(SysOperLog::getCreateTime, oneYearAgo);

        List<SysOperLog> logsToArchive = sysOperLogService.list(wrapper);
        int count = logsToArchive.size();

        logger.info("查询到 {} 条需要归档的日志", count);

        if (count > 0) {
            List<ArchiveOperLog> archiveLogs = logsToArchive.stream()
                    .map(this::convertToArchiveLog)
                    .collect(Collectors.toList());

            archiveOperLogService.saveBatch(archiveLogs);

            sysOperLogService.remove(wrapper);

            logger.info("成功归档 {} 条日志", count);
        }

        logger.info("========== 日志归档任务执行完毕 ==========");

        return count;
    }

    private LambdaQueryWrapper<SysOperLog> buildQueryWrapper(Map<String, Object> params) {
        LambdaQueryWrapper<SysOperLog> wrapper = new LambdaQueryWrapper<>();

        if (params.get("operUserId") != null) {
            wrapper.eq(SysOperLog::getOperUserId, Long.parseLong(params.get("operUserId").toString()));
        }
        if (params.get("operType") != null && !params.get("operType").toString().isEmpty()) {
            wrapper.eq(SysOperLog::getOperType, params.get("operType").toString());
        }
        if (params.get("operModule") != null && !params.get("operModule").toString().isEmpty()) {
            wrapper.eq(SysOperLog::getOperModule, params.get("operModule").toString());
        }
        if (params.get("operResult") != null && !params.get("operResult").toString().isEmpty()) {
            wrapper.eq(SysOperLog::getOperResult, params.get("operResult").toString());
        }
        if (params.get("operUsername") != null && !params.get("operUsername").toString().isEmpty()) {
            wrapper.like(SysOperLog::getOperUsername, params.get("operUsername").toString());
        }
        if (params.get("startTime") != null) {
            wrapper.ge(SysOperLog::getCreateTime, params.get("startTime").toString());
        }
        if (params.get("endTime") != null) {
            wrapper.le(SysOperLog::getCreateTime, params.get("endTime").toString());
        }

        return wrapper;
    }

    private LambdaQueryWrapper<ArchiveOperLog> buildArchiveQueryWrapper(Map<String, Object> params) {
        LambdaQueryWrapper<ArchiveOperLog> wrapper = new LambdaQueryWrapper<>();

        if (params.get("operUserId") != null) {
            wrapper.eq(ArchiveOperLog::getOperUserId, Long.parseLong(params.get("operUserId").toString()));
        }
        if (params.get("operType") != null && !params.get("operType").toString().isEmpty()) {
            wrapper.eq(ArchiveOperLog::getOperType, params.get("operType").toString());
        }
        if (params.get("operModule") != null && !params.get("operModule").toString().isEmpty()) {
            wrapper.eq(ArchiveOperLog::getOperModule, params.get("operModule").toString());
        }
        if (params.get("operResult") != null && !params.get("operResult").toString().isEmpty()) {
            wrapper.eq(ArchiveOperLog::getOperResult, params.get("operResult").toString());
        }
        if (params.get("operUsername") != null && !params.get("operUsername").toString().isEmpty()) {
            wrapper.like(ArchiveOperLog::getOperUsername, params.get("operUsername").toString());
        }
        if (params.get("startTime") != null) {
            wrapper.ge(ArchiveOperLog::getCreateTime, params.get("startTime").toString());
        }
        if (params.get("endTime") != null) {
            wrapper.le(ArchiveOperLog::getCreateTime, params.get("endTime").toString());
        }

        return wrapper;
    }

    private ArchiveOperLog convertToArchiveLog(SysOperLog log) {
        ArchiveOperLog archiveLog = new ArchiveOperLog();
        archiveLog.setOperUserId(log.getOperUserId());
        archiveLog.setOperUsername(log.getOperUsername());
        archiveLog.setOperIp(log.getOperIp());
        archiveLog.setOperType(log.getOperType());
        archiveLog.setOperModule(log.getOperModule());
        archiveLog.setOperContent(log.getOperContent());
        archiveLog.setOperResult(log.getOperResult());
        archiveLog.setBeforeData(log.getBeforeData());
        archiveLog.setAfterData(log.getAfterData());
        archiveLog.setErrorMsg(log.getErrorMsg());
        archiveLog.setCreateTime(log.getCreateTime());
        archiveLog.setArchiveTag(1);
        return archiveLog;
    }

    private byte[] exportLogsToExcel(List<SysOperLog> logs) {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            EasyExcel.write(outputStream, SysOperLog.class)
                    .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy())
                    .sheet("操作日志")
                    .doWrite(logs);
            return outputStream.toByteArray();
        } catch (IOException e) {
            logger.error("导出日志Excel失败", e);
            throw new RuntimeException("导出日志Excel失败", e);
        }
    }

    private byte[] exportArchiveLogsToExcel(List<ArchiveOperLog> logs) {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            EasyExcel.write(outputStream, ArchiveOperLog.class)
                    .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy())
                    .sheet("归档日志")
                    .doWrite(logs);
            return outputStream.toByteArray();
        } catch (IOException e) {
            logger.error("导出归档日志Excel失败", e);
            throw new RuntimeException("导出归档日志Excel失败", e);
        }
    }
}