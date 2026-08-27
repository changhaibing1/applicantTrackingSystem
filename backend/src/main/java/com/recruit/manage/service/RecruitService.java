
package com.recruit.manage.service;

import com.recruit.manage.common.Result;
import com.recruit.manage.entity.RecruitData;
import com.recruit.manage.entity.RecruitDraft;

import java.util.Map;

public interface RecruitService {

    Result<Object> saveDraft(RecruitDraft draft);

    Result<Object> getDraftByJob(Long jobId);

    Result<Object> deleteDraft(Long draftId);

    Result<Object> submit(RecruitData data);

    Result<Object> list(Map<String, Object> params);

    Result<Object> detail(Long dataId);

    Result<Object> quickFilterLast30Days();

    Result<Object> quickFilterNoEntry();

    Result<Object> quickFilterXinchuang();
}
