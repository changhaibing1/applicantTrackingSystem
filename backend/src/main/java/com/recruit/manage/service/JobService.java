
package com.recruit.manage.service;

import com.recruit.manage.common.Result;
import com.recruit.manage.entity.JobInfo;

import java.util.Map;

public interface JobService {

    Result<Object> add(JobInfo job);

    Result<Object> update(JobInfo job);

    Result<Object> batchEdit(Map<String, Object> params);

    Result<Object> batchImport();

    Result<Object> list(Map<String, Object> params);

    Result<Object> detail(Long jobId);
}
