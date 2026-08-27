
package com.recruit.manage.service;

import com.recruit.manage.common.Result;
import com.recruit.manage.entity.SupplierInfo;
import com.recruit.manage.entity.SupplierRegister;

import java.util.Map;

public interface SupplierService {

    Result<Object> register(SupplierRegister register);

    Result<Object> getRegisterList(Map<String, Object> params);

    Result<Object> audit(Long regId, Integer auditStatus, String auditRemark);

    Result<Object> add(SupplierInfo supplier);

    Result<Object> list(Map<String, Object> params);

    Result<Object> update(SupplierInfo supplier);

    Result<Object> status(Long supplierId, Integer status);

    Result<Object> selfInfo();

    Result<Object> delete(Long supplierId);
}
