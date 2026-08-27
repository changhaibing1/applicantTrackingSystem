package com.recruit.manage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 菜单权限表
 * 对应数据库表：sys_menu
 * 存储系统菜单和按钮权限信息，支持树形结构
 */
@Data
@TableName("sys_menu")
public class SysMenu {

    /**
     * 菜单ID
     */
    @TableId(type = IdType.AUTO)
    private Long menuId;

    /**
     * 父菜单ID，根菜单为0
     */
    private Long parentId;

    /**
     * 菜单名称
     */
    private String menuName;

    /**
     * 菜单类型：1菜单 2按钮
     */
    private Integer menuType;

    /**
     * 权限标识（如：role:list, user:add）
     */
    private String perms;

    /**
     * 排序号
     */
    private Integer sort;

    /**
     * 是否隐藏：0显示 1隐藏
     */
    private Integer visible;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}