package com.recruit.manage.controller;

import com.recruit.manage.annotation.RequirePermission;
import com.recruit.manage.common.Result;
import com.recruit.manage.entity.SysRole;
import com.recruit.manage.service.PermissionService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 权限管理控制器
 * 
 * 对应API文档模块14，提供角色管理、菜单管理、权限分配等接口。
 * 所有接口仅超级管理员可操作。
 * 
 * @author recruit
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/permission")
public class PermissionController {

    @Resource
    private PermissionService permissionService;

    /**
     * 获取角色列表
     * 
     * @return 角色列表
     */
    @RequirePermission("role:list")
    @GetMapping("/role/list")
    public Result<List<SysRole>> getRoleList() {
        return permissionService.getRoleList();
    }

    /**
     * 获取角色列表（分页）
     * 
     * @param params 查询参数
     * @return 分页角色列表
     */
    @RequirePermission("role:list")
    @GetMapping("/role/list/page")
    public Result<Object> getRoleListPage(@RequestParam Map<String, Object> params) {
        return permissionService.getRoleListPage(params);
    }

    /**
     * 获取角色详情
     * 
     * @param roleId 角色ID
     * @return 角色详情
     */
    @RequirePermission("role:list")
    @GetMapping("/role/{roleId}")
    public Result<SysRole> getRoleById(@PathVariable Long roleId) {
        return permissionService.getRoleById(roleId);
    }

    /**
     * 新增角色
     * 
     * @param role 角色信息
     * @return 操作结果
     */
    @RequirePermission("role:add")
    @PostMapping("/role")
    public Result<Object> addRole(@RequestBody SysRole role) {
        return permissionService.addRole(role);
    }

    /**
     * 修改角色
     * 
     * @param roleId 角色ID
     * @param role 角色信息
     * @return 操作结果
     */
    @RequirePermission("role:edit")
    @PutMapping("/role/{roleId}")
    public Result<Object> updateRole(@PathVariable Long roleId, @RequestBody SysRole role) {
        return permissionService.updateRole(roleId, role);
    }

    /**
     * 删除角色
     * 
     * @param roleId 角色ID
     * @return 操作结果
     */
    @RequirePermission("role:delete")
    @DeleteMapping("/role/{roleId}")
    public Result<Object> deleteRole(@PathVariable Long roleId) {
        return permissionService.deleteRole(roleId);
    }

    /**
     * 获取菜单树（全量）
     * 仅超级管理员可访问
     * 
     * @return 菜单树结构
     */
    @RequirePermission("menu:list")
    @GetMapping("/menu/tree")
    public Result<Object> getMenuTree() {
        return permissionService.getMenuTree();
    }

    /**
     * 获取当前用户权限菜单列表
     * 根据用户角色动态返回有权限的菜单
     * 
     * @return 权限菜单树结构
     */
    @GetMapping("/menu/current")
    public Result<Object> getCurrentUserMenu() {
        return permissionService.getCurrentUserMenu();
    }

    /**
     * 为角色分配菜单权限
     * 
     * @param roleId 角色ID
     * @param params 包含menuIds的参数
     * @return 操作结果
     */
    @RequirePermission("role:assign")
    @PostMapping("/role/{roleId}/menu")
    public Result<Object> assignMenuPermission(@PathVariable Long roleId, @RequestBody Map<String, List<Long>> params) {
        List<Long> menuIds = params.get("menuIds");
        return permissionService.assignMenuPermission(roleId, menuIds);
    }

    /**
     * 获取角色已分配的菜单ID列表
     * 
     * @param roleId 角色ID
     * @return 菜单ID列表
     */
    @RequirePermission("role:list")
    @GetMapping("/role/{roleId}/menu")
    public Result<List<Long>> getRoleMenuIds(@PathVariable Long roleId) {
        return permissionService.getRoleMenuIds(roleId);
    }

    /**
     * 为用户分配角色
     * 
     * @param userId 用户ID
     * @param params 包含roleIds的参数
     * @return 操作结果
     */
    @RequirePermission("user:assign")
    @PostMapping("/user/{userId}/role")
    public Result<Object> assignUserRole(@PathVariable Long userId, @RequestBody Map<String, List<Long>> params) {
        List<Long> roleIds = params.get("roleIds");
        return permissionService.assignUserRole(userId, roleIds);
    }

    /**
     * 获取用户已分配的角色ID列表
     * 
     * @param userId 用户ID
     * @return 角色ID列表
     */
    @RequirePermission("user:list")
    @GetMapping("/user/{userId}/role")
    public Result<List<Long>> getUserRoleIds(@PathVariable Long userId) {
        return permissionService.getUserRoleIds(userId);
    }

    /**
     * 获取当前用户的权限标识集合
     * 
     * @return 权限标识集合
     */
    @GetMapping("/permissions")
    public Result<Object> getCurrentUserPermissions() {
        return Result.success(permissionService.getCurrentUserPermissions());
    }
}
