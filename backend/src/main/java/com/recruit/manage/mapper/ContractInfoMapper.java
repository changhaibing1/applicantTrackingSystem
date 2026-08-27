package com.recruit.manage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.annotation.InterceptorIgnore;
import com.recruit.manage.dto.ContractListDTO;
import com.recruit.manage.entity.ContractInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ContractInfoMapper extends BaseMapper<ContractInfo> {

    @InterceptorIgnore(dataPermission = "1")
    List<ContractListDTO> selectListWithSupplierName(@Param("supplierId") Long supplierId, 
                                                     @Param("contractNo") String contractNo,
                                                     @Param("contractName") String contractName,
                                                     @Param("resourcePoolCategory") String resourcePoolCategory);
}