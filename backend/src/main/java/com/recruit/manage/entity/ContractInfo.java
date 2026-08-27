package com.recruit.manage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 供应商合同表
 * 对应数据库表：contract_info
 * 存储供应商合同信息，一个供应商可绑定多条合同
 */
@Data
@TableName("contract_info")
public class ContractInfo {

    /**
     * 合同ID
     */
    @TableId(type = IdType.AUTO)
    private Long contractId;

    /**
     * 所属供应商ID
     */
    private Long supplierId;

    /**
     * 统一社会信用代码（供应商关联）
     */
    private String usci;

    /**
     * 合同编号
     */
    private String contractNo;

    /**
     * 资源池类别
     */
    private String resourcePoolCategory;

    /**
     * 合同名称
     */
    private String contractName;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}