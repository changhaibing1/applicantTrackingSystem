package com.recruit.manage.service;

import com.recruit.manage.common.Result;

import java.util.Map;

public interface DashboardService {

    Result<Object> overview(Map<String, Object> params);

    Result<Object> supplierCv(Map<String, Object> params);

    Result<Object> conversionRate(Map<String, Object> params);

    Result<Object> poolRatio(Map<String, Object> params);

    Result<Object> monthTrend(Map<String, Object> params);
}