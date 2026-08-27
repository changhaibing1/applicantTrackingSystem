package com.recruit.manage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 资源池分类表
 * 对应数据库表：resource_pool
 * 存储岗位资源池分类信息，用于岗位的分类管理
 */
@Data
@TableName("resource_pool")
public class ResourcePool {

    /**
     * 资源池ID
     */
    @TableId(value = "pool_id", type = IdType.AUTO)
    private Long poolId;

    /**
     * 资源池名称
     */
    @TableField("pool_name")
    private String poolName;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private LocalDateTime createTime;
}