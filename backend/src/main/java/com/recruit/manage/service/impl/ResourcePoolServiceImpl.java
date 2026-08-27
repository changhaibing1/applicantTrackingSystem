package com.recruit.manage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.recruit.manage.common.BusinessException;
import com.recruit.manage.common.Result;
import com.recruit.manage.entity.JobInfo;
import com.recruit.manage.entity.ResourcePool;
import com.recruit.manage.entity.SysOperLog;
import com.recruit.manage.mapper.JobInfoMapper;
import com.recruit.manage.mapper.ResourcePoolMapper;
import com.recruit.manage.service.ResourcePoolService;
import com.recruit.manage.service.SysOperLogService;
import com.recruit.manage.utils.CurrentUserContext;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 资源池与岗位基础信息管理服务实现类
 * 对应API文档模块3，提供资源池分类和岗位信息的完整管理功能
 * 
 * 权限控制：
 * - 甲方管理员（ADMIN/SUPER_ADMIN）：可执行所有操作
 * - 供应商（SUPPLIER）：仅可查询岗位列表，不可编辑
 */
@Service
public class ResourcePoolServiceImpl implements ResourcePoolService {

    private final ResourcePoolMapper resourcePoolMapper;
    private final JobInfoMapper jobInfoMapper;

    @Resource
    private SysOperLogService sysOperLogService;

    public ResourcePoolServiceImpl(ResourcePoolMapper resourcePoolMapper, JobInfoMapper jobInfoMapper) {
        this.resourcePoolMapper = resourcePoolMapper;
        this.jobInfoMapper = jobInfoMapper;
    }

    @Override
    public Result<Object> getResourcePoolList() {
        List<ResourcePool> list = resourcePoolMapper.selectList(
                new LambdaQueryWrapper<ResourcePool>()
                        .orderByDesc(ResourcePool::getCreateTime)
        );
        return Result.success(list);
    }

    @Override
    public Result<Object> getResourcePoolById(Long poolId) {
        ResourcePool resourcePool = resourcePoolMapper.selectById(poolId);
        if (resourcePool == null) {
            throw new BusinessException("资源池不存在");
        }
        return Result.success(resourcePool);
    }

    @Override
    @Transactional
    public Result<Object> addResourcePool(ResourcePool resourcePool) {
        if (!CurrentUserContext.isAdmin()) {
            throw new BusinessException("无权限操作");
        }

        if (resourcePool.getPoolName() == null || resourcePool.getPoolName().trim().isEmpty()) {
            throw new BusinessException("资源池名称不能为空");
        }

        resourcePool.setCreateTime(LocalDateTime.now());
        resourcePoolMapper.insert(resourcePool);

        saveOperLog("新增资源池：" + resourcePool.getPoolName());

        return Result.success();
    }

    @Override
    @Transactional
    public Result<Object> updateResourcePool(ResourcePool resourcePool) {
        if (!CurrentUserContext.isAdmin()) {
            throw new BusinessException("无权限操作");
        }

        if (resourcePool.getPoolId() == null) {
            throw new BusinessException("资源池ID不能为空");
        }

        ResourcePool existing = resourcePoolMapper.selectById(resourcePool.getPoolId());
        if (existing == null) {
            throw new BusinessException("资源池不存在");
        }

        if (resourcePool.getPoolName() != null && !resourcePool.getPoolName().trim().isEmpty()) {
            existing.setPoolName(resourcePool.getPoolName());
        }
        resourcePoolMapper.updateById(existing);

        saveOperLog("修改资源池：" + existing.getPoolName());

        return Result.success();
    }

    @Override
    @Transactional
    public Result<Object> deleteResourcePool(Long poolId) {
        if (!CurrentUserContext.isAdmin()) {
            throw new BusinessException("无权限操作");
        }

        ResourcePool resourcePool = resourcePoolMapper.selectById(poolId);
        if (resourcePool == null) {
            throw new BusinessException("资源池不存在");
        }

        long jobCount = jobInfoMapper.selectCount(new LambdaQueryWrapper<JobInfo>()
                .eq(JobInfo::getPoolId, poolId));
        if (jobCount > 0) {
            throw new BusinessException("该资源池下存在岗位，无法删除");
        }

        resourcePoolMapper.deleteById(poolId);

        saveOperLog("删除资源池：" + resourcePool.getPoolName());

        return Result.success();
    }

    @Override
    public Result<Object> getJobList(Map<String, Object> params) {
        int pageNum = params.get("pageNum") != null ? Integer.parseInt(params.get("pageNum").toString()) : 1;
        int pageSize = params.get("pageSize") != null ? Integer.parseInt(params.get("pageSize").toString()) : 10;

        LambdaQueryWrapper<JobInfo> wrapper = new LambdaQueryWrapper<>();

        if (params.get("resourcePoolId") != null) {
            wrapper.eq(JobInfo::getPoolId, Long.parseLong(params.get("resourcePoolId").toString()));
        }
        if (params.get("poolId") != null) {
            wrapper.eq(JobInfo::getPoolId, Long.parseLong(params.get("poolId").toString()));
        }
        if (params.get("isXinchuang") != null) {
            wrapper.eq(JobInfo::getIsXinchuang, Integer.parseInt(params.get("isXinchuang").toString()));
        }
        if (params.get("jobCode") != null && !params.get("jobCode").toString().trim().isEmpty()) {
            wrapper.like(JobInfo::getJobCode, params.get("jobCode"));
        }
        if (params.get("publishDateStart") != null) {
            wrapper.ge(JobInfo::getPublishDate, LocalDate.parse(params.get("publishDateStart").toString()));
        }
        if (params.get("publishDateEnd") != null) {
            wrapper.le(JobInfo::getPublishDate, LocalDate.parse(params.get("publishDateEnd").toString()));
        }

        wrapper.orderByDesc(JobInfo::getPublishDate);
        wrapper.orderByDesc(JobInfo::getCreateTime);

        IPage<JobInfo> page = new Page<>(pageNum, pageSize);
        IPage<JobInfo> result = jobInfoMapper.selectPage(page, wrapper);

        List<JobInfo> records = result.getRecords();
        for (JobInfo job : records) {
            if (job.getPoolId() != null) {
                ResourcePool pool = resourcePoolMapper.selectById(job.getPoolId());
                if (pool != null) {
                    job.setPoolName(pool.getPoolName());
                }
            }
        }

        return Result.success(records, result.getTotal());
    }

    @Override
    public Result<Object> getJobById(Long jobId) {
        JobInfo jobInfo = jobInfoMapper.selectById(jobId);
        if (jobInfo == null) {
            throw new BusinessException("岗位不存在");
        }

        if (jobInfo.getPoolId() != null) {
            ResourcePool pool = resourcePoolMapper.selectById(jobInfo.getPoolId());
            if (pool != null) {
                jobInfo.setPoolName(pool.getPoolName());
            }
        }

        return Result.success(jobInfo);
    }

    @Override
    @Transactional
    public Result<Object> addJob(JobInfo jobInfo) {
        if (!CurrentUserContext.isAdmin()) {
            throw new BusinessException("无权限操作");
        }

        if (jobInfo.getJobCode() == null || jobInfo.getJobCode().trim().isEmpty()) {
            throw new BusinessException("岗位编码不能为空");
        }

        validateJobInfo(jobInfo, null);

        jobInfo.setCreateTime(LocalDateTime.now());
        jobInfo.setUpdateTime(LocalDateTime.now());
        jobInfoMapper.insert(jobInfo);

        saveOperLog("新增岗位：" + jobInfo.getJobCode());

        return Result.success();
    }

    @Override
    @Transactional
    public Result<Object> updateJob(JobInfo jobInfo) {
        if (!CurrentUserContext.isAdmin()) {
            throw new BusinessException("无权限操作");
        }

        if (jobInfo.getJobId() == null) {
            throw new BusinessException("岗位ID不能为空");
        }

        JobInfo existing = jobInfoMapper.selectById(jobInfo.getJobId());
        if (existing == null) {
            throw new BusinessException("岗位不存在");
        }

        validateJobInfo(jobInfo, existing.getJobId());

        if (jobInfo.getPoolId() != null) {
            existing.setPoolId(jobInfo.getPoolId());
        }
        if (jobInfo.getJobCode() != null && !jobInfo.getJobCode().trim().isEmpty()) {
            existing.setJobCode(jobInfo.getJobCode());
        }
        if (jobInfo.getIsXinchuang() != null) {
            existing.setIsXinchuang(jobInfo.getIsXinchuang());
        }
        if (jobInfo.getPublishDate() != null) {
            existing.setPublishDate(jobInfo.getPublishDate());
        }
        if (jobInfo.getSupplierName() != null) {
            existing.setSupplierName(jobInfo.getSupplierName());
        }
        if (jobInfo.getRemark() != null) {
            existing.setRemark(jobInfo.getRemark());
        }
        existing.setUpdateTime(LocalDateTime.now());
        jobInfoMapper.updateById(existing);

        saveOperLog("修改岗位：" + existing.getJobCode());

        return Result.success();
    }

    @Override
    @Transactional
    public Result<Object> deleteJob(Long jobId) {
        if (!CurrentUserContext.isAdmin()) {
            throw new BusinessException("无权限操作");
        }

        JobInfo jobInfo = jobInfoMapper.selectById(jobId);
        if (jobInfo == null) {
            throw new BusinessException("岗位不存在");
        }

        jobInfoMapper.deleteById(jobId);

        saveOperLog("删除岗位：" + jobInfo.getJobCode());

        return Result.success();
    }

    @Override
    @Transactional
    public Result<Object> batchEditJob(List<JobInfo> jobList) {
        if (!CurrentUserContext.isAdmin()) {
            throw new BusinessException("无权限操作");
        }

        if (jobList == null || jobList.isEmpty()) {
            throw new BusinessException("岗位列表不能为空");
        }

        for (JobInfo jobInfo : jobList) {
            if (jobInfo.getJobId() == null) {
                throw new BusinessException("岗位ID不能为空");
            }

            JobInfo existing = jobInfoMapper.selectById(jobInfo.getJobId());
            if (existing == null) {
                throw new BusinessException("岗位不存在：" + jobInfo.getJobId());
            }

            validateJobInfo(jobInfo, jobInfo.getJobId());

            if (jobInfo.getPoolId() != null) {
                existing.setPoolId(jobInfo.getPoolId());
            }
            if (jobInfo.getJobCode() != null && !jobInfo.getJobCode().trim().isEmpty()) {
                existing.setJobCode(jobInfo.getJobCode());
            }
            if (jobInfo.getIsXinchuang() != null) {
                existing.setIsXinchuang(jobInfo.getIsXinchuang());
            }
            if (jobInfo.getPublishDate() != null) {
                existing.setPublishDate(jobInfo.getPublishDate());
            }
            if (jobInfo.getSupplierName() != null) {
                existing.setSupplierName(jobInfo.getSupplierName());
            }
            if (jobInfo.getRemark() != null) {
                existing.setRemark(jobInfo.getRemark());
            }
            existing.setUpdateTime(LocalDateTime.now());
            jobInfoMapper.updateById(existing);
        }

        saveOperLog("批量编辑岗位：共" + jobList.size() + "条");

        return Result.success();
    }

    @Override
    @Transactional
    public Result<Object> batchImportJob(MultipartFile file) {
        if (!CurrentUserContext.isAdmin()) {
            throw new BusinessException("无权限操作");
        }

        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择导入文件");
        }

        String fileName = file.getOriginalFilename();
        if (fileName == null || (!fileName.endsWith(".xlsx") && !fileName.endsWith(".xls"))) {
            throw new BusinessException("仅支持Excel文件导入");
        }

        int successCount = 0;
        int failCount = 0;
        List<Map<String, Object>> failDetails = new java.util.ArrayList<>();

        try (InputStream inputStream = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(inputStream)) {

            Sheet sheet = workbook.getSheetAt(0);
            int lastRowNum = sheet.getLastRowNum();

            Set<String> existingCodes = new HashSet<>();
            List<JobInfo> existingJobs = jobInfoMapper.selectList(null);
            for (JobInfo job : existingJobs) {
                if (job.getJobCode() != null) {
                    existingCodes.add(job.getJobCode());
                }
            }

            Map<String, Long> poolNameToIdMap = new HashMap<>();
            List<ResourcePool> poolList = resourcePoolMapper.selectList(null);
            for (ResourcePool pool : poolList) {
                poolNameToIdMap.put(pool.getPoolName(), pool.getPoolId());
            }

            Set<String> importCodes = new HashSet<>();

            for (int i = 1; i <= lastRowNum; i++) {
                Row row = sheet.getRow(i);
                if (row == null || isEmptyRow(row)) {
                    continue;
                }

                try {
                    String jobCode = getCellStringValue(row.getCell(0));
                    String poolName = getCellStringValue(row.getCell(1));
                    String xinchuangStr = getCellStringValue(row.getCell(2));
                    LocalDate publishDate = getCellDateValue(row.getCell(3));
                    String remark = getCellStringValue(row.getCell(4));

                    List<String> errors = new java.util.ArrayList<>();

                    if (jobCode == null || jobCode.trim().isEmpty()) {
                        errors.add("岗位编码不能为空");
                    } else if (existingCodes.contains(jobCode)) {
                        errors.add("岗位编码" + jobCode + "已存在");
                    } else if (importCodes.contains(jobCode)) {
                        errors.add("岗位编码" + jobCode + "重复");
                    }

                    if (poolName == null || poolName.trim().isEmpty()) {
                        errors.add("资源池不能为空");
                    } else if (!poolNameToIdMap.containsKey(poolName)) {
                        errors.add("资源池" + poolName + "不存在");
                    }

                    if (xinchuangStr != null && !xinchuangStr.isEmpty()) {
                        if (!"是".equals(xinchuangStr) && !"否".equals(xinchuangStr)) {
                            errors.add("信创标识只能是是或否");
                        }
                    }

                    if (publishDate == null) {
                        errors.add("发布日期不能为空");
                    }

                    if (!errors.isEmpty()) {
                        failCount++;
                        Map<String, Object> detail = new HashMap<>();
                        detail.put("rowNum", i + 1);
                        detail.put("reason", String.join("；", errors));
                        failDetails.add(detail);
                        continue;
                    }

                    importCodes.add(jobCode);

                    JobInfo jobInfo = new JobInfo();
                    jobInfo.setJobCode(jobCode);
                    jobInfo.setPoolId(poolNameToIdMap.get(poolName));
                    jobInfo.setIsXinchuang("是".equals(xinchuangStr) ? 1 : 0);
                    jobInfo.setPublishDate(publishDate);
                    jobInfo.setRemark(remark);
                    jobInfo.setCreateTime(LocalDateTime.now());
                    jobInfo.setUpdateTime(LocalDateTime.now());
                    jobInfoMapper.insert(jobInfo);

                    successCount++;
                } catch (Exception e) {
                    failCount++;
                    Map<String, Object> detail = new HashMap<>();
                    detail.put("rowNum", i + 1);
                    detail.put("reason", e.getMessage());
                    failDetails.add(detail);
                }
            }

        } catch (Exception e) {
            throw new BusinessException("导入失败：" + e.getMessage());
        }

        saveOperLog("批量导入岗位：成功" + successCount + "条，失败" + failCount + "条");

        Map<String, Object> result = new HashMap<>();
        result.put("successCount", successCount);
        result.put("failCount", failCount);
        if (failCount > 0) {
            result.put("failDetails", failDetails);
        }

        return Result.success(result);
    }

    private boolean isEmptyRow(Row row) {
        for (int i = 0; i < 5; i++) {
            Cell cell = row.getCell(i);
            if (cell != null && cell.getCellType() != CellType.BLANK) {
                String value = getCellStringValue(cell);
                if (value != null && !value.isEmpty()) {
                    return false;
                }
            }
        }
        return true;
    }

    private void validateJobInfo(JobInfo jobInfo, Long excludeJobId) {
        if (jobInfo.getJobCode() != null && !jobInfo.getJobCode().trim().isEmpty()) {
            LambdaQueryWrapper<JobInfo> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(JobInfo::getJobCode, jobInfo.getJobCode());
            if (excludeJobId != null) {
                wrapper.ne(JobInfo::getJobId, excludeJobId);
            }
            if (jobInfoMapper.selectOne(wrapper) != null) {
                throw new BusinessException("岗位编码已存在");
            }
        }

        if (jobInfo.getIsXinchuang() != null && jobInfo.getIsXinchuang() != 0 && jobInfo.getIsXinchuang() != 1) {
            throw new BusinessException("是否信创只能是0（否）或1（是）");
        }
    }

    private JobInfo parseExcelRow(Row row) {
        JobInfo jobInfo = new JobInfo();

        jobInfo.setPoolId(getCellLongValue(row.getCell(0)));
        jobInfo.setJobCode(getCellStringValue(row.getCell(1)));
        jobInfo.setIsXinchuang(getCellIntValue(row.getCell(2)));
        jobInfo.setPublishDate(getCellDateValue(row.getCell(3)));
        jobInfo.setSupplierName(getCellStringValue(row.getCell(4)));
        jobInfo.setRemark(getCellStringValue(row.getCell(5)));

        return jobInfo;
    }

    private String getCellStringValue(Cell cell) {
        if (cell == null) {
            return null;
        }
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                double value = cell.getNumericCellValue();
                if (value == Math.floor(value)) {
                    return String.valueOf((long) value);
                }
                return String.valueOf(value);
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                try {
                    return cell.getStringCellValue().trim();
                } catch (Exception e) {
                    return String.valueOf(cell.getNumericCellValue());
                }
            default:
                return null;
        }
    }

    private Integer getCellIntValue(Cell cell) {
        if (cell == null) {
            return null;
        }
        switch (cell.getCellType()) {
            case NUMERIC:
                return (int) cell.getNumericCellValue();
            case STRING:
                try {
                    return Integer.parseInt(cell.getStringCellValue().trim());
                } catch (Exception e) {
                    return null;
                }
            default:
                return null;
        }
    }

    private Long getCellLongValue(Cell cell) {
        if (cell == null) {
            return null;
        }
        switch (cell.getCellType()) {
            case NUMERIC:
                return (long) cell.getNumericCellValue();
            case STRING:
                try {
                    return Long.parseLong(cell.getStringCellValue().trim());
                } catch (Exception e) {
                    return null;
                }
            default:
                return null;
        }
    }

    private LocalDate getCellDateValue(Cell cell) {
        if (cell == null) {
            return null;
        }
        switch (cell.getCellType()) {
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getLocalDateTimeCellValue().toLocalDate();
                }
                return null;
            case STRING:
                try {
                    String value = cell.getStringCellValue().trim();
                    if (!value.isEmpty()) {
                        return LocalDate.parse(value, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                    }
                } catch (Exception e) {
                    return null;
                }
            default:
                return null;
        }
    }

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

    @Override
    public Result<Object> downloadJobImportTemplate() {
        if (!CurrentUserContext.isAdmin()) {
            throw new BusinessException("无权限操作");
        }

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("岗位导入模板");

            Row headerRow = sheet.createRow(0);
            String[] headers = {"岗位编码", "资源池", "信创标识", "发布日期", "备注"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
            }

            List<ResourcePool> poolList = resourcePoolMapper.selectList(null);
            String poolNames = poolList.stream()
                    .map(ResourcePool::getPoolName)
                    .reduce((a, b) -> a + "、" + b)
                    .orElse("");

            Row exampleRow = sheet.createRow(1);
            exampleRow.createCell(0).setCellValue("TEST-2026001");
            exampleRow.createCell(1).setCellValue("安全服务类");
            exampleRow.createCell(2).setCellValue("是");
            exampleRow.createCell(3).setCellValue("2026-07-23");
            exampleRow.createCell(4).setCellValue("示例数据，请删除此行后填写真实数据");

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);

            Map<String, Object> result = new HashMap<>();
            result.put("template", outputStream.toByteArray());

            return Result.success(result);
        } catch (Exception e) {
            throw new BusinessException("生成模板失败：" + e.getMessage());
        }
    }
}