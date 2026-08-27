package com.recruit.manage.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ContractListDTO {

    private Long contractId;

    private Long supplierId;

    private String supplierName;

    private String contractNo;

    private String resourcePoolCategory;

    private String contractName;

    private LocalDateTime createTime;
}