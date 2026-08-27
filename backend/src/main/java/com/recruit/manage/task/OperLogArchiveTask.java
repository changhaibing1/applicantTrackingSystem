package com.recruit.manage.task;

import com.recruit.manage.service.OperLogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 日志归档定时任务
 * 对应API文档模块10，每年自动将满1年的日志迁移至归档表
 * 
 * 定时任务：
 * - executeArchive(): 每年1月1日凌晨01:00执行日志归档
 * 
 * 归档规则：
 * - 将sys_oper_log表中满1年的日志迁移至archive_oper_log归档表
 * - 删除sys_oper_log表中已归档的日志
 * - 归档日志仅可查询导出，不可删除修改
 */
@Component
public class OperLogArchiveTask {

    private static final Logger logger = LoggerFactory.getLogger(OperLogArchiveTask.class);

    private final OperLogService operLogService;

    public OperLogArchiveTask(OperLogService operLogService) {
        this.operLogService = operLogService;
    }

    /**
     * 每年1月1日凌晨01:00执行日志归档
     * 
     * 归档逻辑：
     * 1. 查询sys_oper_log表中创建时间早于1年前的日志
     * 2. 将这些日志迁移至archive_oper_log归档表
     * 3. 删除sys_oper_log表中已归档的日志
     * 4. 更新归档标记
     */
    @Scheduled(cron = "0 0 1 1 1 ?")
    public void executeArchive() {
        logger.info("========== 开始执行年度日志归档任务 ==========");
        
        try {
            int count = operLogService.executeArchive();
            
            logger.info("年度日志归档任务执行完毕，共归档 {} 条日志", count);
        } catch (Exception e) {
            logger.error("年度日志归档任务执行失败", e);
        }
        
        logger.info("========== 年度日志归档任务执行完毕 ==========");
    }
}