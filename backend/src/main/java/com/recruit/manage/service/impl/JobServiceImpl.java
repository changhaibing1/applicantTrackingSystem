
package com.recruit.manage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.recruit.manage.common.BusinessException;
import com.recruit.manage.common.Result;
import com.recruit.manage.entity.JobInfo;
import com.recruit.manage.mapper.JobInfoMapper;
import com.recruit.manage.service.JobService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class JobServiceImpl implements JobService {

    private final JobInfoMapper jobInfoMapper;

    public JobServiceImpl(JobInfoMapper jobInfoMapper) {
        this.jobInfoMapper = jobInfoMapper;
    }

    @Override
    @Transactional
    public Result<Object> add(JobInfo job) {
        if (jobInfoMapper.selectOne(new LambdaQueryWrapper<JobInfo>()
                .eq(JobInfo::getJobCode, job.getJobCode())) != null) {
            throw new BusinessException("岗位编码已存在");
        }
        jobInfoMapper.insert(job);
        return Result.success();
    }

    @Override
    @Transactional
    public Result<Object> update(JobInfo job) {
        JobInfo existing = jobInfoMapper.selectById(job.getJobId());
        if (existing == null) {
            throw new BusinessException("岗位不存在");
        }

        if (!existing.getJobCode().equals(job.getJobCode()) &&
                jobInfoMapper.selectOne(new LambdaQueryWrapper<JobInfo>()
                        .eq(JobInfo::getJobCode, job.getJobCode())) != null) {
            throw new BusinessException("岗位编码已存在");
        }

        existing.setPoolId(job.getPoolId());
        existing.setJobCode(job.getJobCode());
        existing.setIsXinchuang(job.getIsXinchuang());
        existing.setPublishDate(job.getPublishDate());
        existing.setSupplierName(job.getSupplierName());
        existing.setRemark(job.getRemark());
        existing.setUpdateTime(LocalDateTime.now());
        jobInfoMapper.updateById(existing);
        return Result.success();
    }

    @Override
    @Transactional
    public Result<Object> batchEdit(Map<String, Object> params) {
        List<Long> jobIds = (List<Long>) params.get("jobIds");
        Map<String, Object> updateFields = (Map<String, Object>) params.get("updateFields");

        for (Long jobId : jobIds) {
            JobInfo job = jobInfoMapper.selectById(jobId);
            if (job != null) {
                if (updateFields.containsKey("poolId")) {
                    job.setPoolId(Long.parseLong(updateFields.get("poolId").toString()));
                }
                if (updateFields.containsKey("isXinchuang")) {
                    job.setIsXinchuang(Integer.parseInt(updateFields.get("isXinchuang").toString()));
                }
                if (updateFields.containsKey("supplierName")) {
                    job.setSupplierName(updateFields.get("supplierName").toString());
                }
                if (updateFields.containsKey("remark")) {
                    job.setRemark(updateFields.get("remark").toString());
                }
                job.setUpdateTime(LocalDateTime.now());
                jobInfoMapper.updateById(job);
            }
        }
        return Result.success();
    }

    @Override
    public Result<Object> batchImport() {
        return Result.success();
    }

    @Override
    public Result<Object> list(Map<String, Object> params) {
        int pageNum = params.get("pageNum") != null ? Integer.parseInt(params.get("pageNum").toString()) : 1;
        int pageSize = params.get("pageSize") != null ? Integer.parseInt(params.get("pageSize").toString()) : 10;

        LambdaQueryWrapper<JobInfo> wrapper = new LambdaQueryWrapper<>();
        if (params.get("jobCode") != null) {
            wrapper.like(JobInfo::getJobCode, params.get("jobCode"));
        }
        if (params.get("poolId") != null) {
            wrapper.eq(JobInfo::getPoolId, params.get("poolId"));
        }
        if (params.get("isXinchuang") != null) {
            wrapper.eq(JobInfo::getIsXinchuang, params.get("isXinchuang"));
        }

        IPage<JobInfo> page = new Page<>(pageNum, pageSize);
        IPage<JobInfo> result = jobInfoMapper.selectPage(page, wrapper);
        return Result.success(result.getRecords(), result.getTotal());
    }

    @Override
    public Result<Object> detail(Long jobId) {
        JobInfo job = jobInfoMapper.selectById(jobId);
        if (job == null) {
            throw new BusinessException("岗位不存在");
        }
        return Result.success(job);
    }
}
