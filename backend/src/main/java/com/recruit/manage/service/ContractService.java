
package com.recruit.manage.service;

import com.recruit.manage.common.Result;
import com.recruit.manage.entity.ContractInfo;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;

public interface ContractService {

    Result<Object> add(ContractInfo contract);

    Result<Object> update(ContractInfo contract);

    Result<Object> delete(Long contractId);

    Result<Object> list(String contractNo, String contractName, String resourcePoolCategory, Integer pageNum, Integer pageSize);

    Result<Object> getById(Long contractId);

    Result<Object> batchImport(MultipartFile file);

    void downloadTemplate(HttpServletResponse response);
}
