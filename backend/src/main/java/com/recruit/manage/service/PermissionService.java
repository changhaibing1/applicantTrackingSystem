package com.recruit.manage.service;

import com.recruit.manage.common.Result;
import com.recruit.manage.entity.SysMenu;
import com.recruit.manage.entity.SysRole;

import java.util.List;
import java.util.Set;

/**
 * 权限管理服务接口
 * 
 * 提供角色管理、菜单管理、权限分配等核心功能，包括：
 * 1. 角色CRUD操作
 * 2. 菜单树查询
 * 3. 角色菜单权限分配
 * 4. 用户角色分配
 * 5. 按钮级权限校验
 * 6. 动态权限菜单列表
 * 
 * @author recruit
 * @since 1.0.0
 */
public interface PermissionService {

    /**
     * 获取角色列表
     * 
     * @return 角色列表
     */
    Result<List<SysRole>> getRoleList();

    /**
     * 获取角色列表（分页）
     * 
     * @param params 查询参数（包含pageNum, pageSize, roleName, status等）
     * @return 分页角色列表
     */
    Result<Object> getRoleListPage(java.util.Map<String, Object> params);

    /**
     * 获取角色详情
     * 
     * @param roleId 角色ID
     * @return 角色详情
     */
    Result<SysRole> getRoleById(Long roleId);

    /**
     * 新增角色
     * 
     * @param role 角色信息
     * @return 操作结果
     */
    Result<Object> addRole(SysRole role);

    /**
     * 修改角色
     * 
     * @param roleId 角色ID
     * @param role 角色信息
     * @return 操作结果
     */
    Result<Object> updateRole(Long roleId, SysRole role);

    /**
     * 删除角色
     * 
     * @param roleId 角色ID
     * @return 操作结果
     */
    Result<Object> deleteRole(Long roleId);

    /**
     * 获取菜单树（全量）
     * 
     * @return 菜单树结构
     */
    Result<Object> getMenuTree();

    /**
     * 获取当前用户权限菜单列表
     * 根据用户角色动态返回有权限的菜单
     * 
     * @return 权限菜单树结构
     */
    Result<Object> getCurrentUserMenu();

    /**
     * 为角色分配菜单权限
     * 
     * @param roleId 角色ID
     * @param menuIds 菜单ID列表
     * @return 操作结果
     */
    Result<Object> assignMenuPermission(Long roleId, List<Long> menuIds);

    /**
     * 获取角色已分配的菜单ID列表
     * 
     * @param roleId 角色ID
     * @return 菜单ID列表
     */
    Result<List<Long>> getRoleMenuIds(Long roleId);

    /**
     * 为用户分配角色
     * 
     * @param userId 用户ID
     * @param roleIds 角色ID列表
     * @return 操作结果
     */
    Result<Object> assignUserRole(Long userId, List<Long> roleIds);

    /**
     * 获取用户已分配的角色ID列表
     * 
     * @param userId 用户ID
     * @return 角色ID列表
     */
    Result<List<Long>> getUserRoleIds(Long userId);

    /**
     * 校验用户是否具有指定权限
     * 
     * @param permission 权限标识
     * @return true表示有权限，false表示无权限
     */
    boolean hasPermission(String permission);

    /**
     * 获取当前用户的所有权限标识集合
     * 
     * @return 权限标识集合
     */
    Set<String> getCurrentUserPermissions();
}
