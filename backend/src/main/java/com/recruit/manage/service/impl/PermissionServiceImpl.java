package com.recruit.manage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.recruit.manage.common.Result;
import com.recruit.manage.entity.SysMenu;
import com.recruit.manage.entity.SysRole;
import com.recruit.manage.entity.SysRoleMenu;
import com.recruit.manage.entity.SysUserRole;
import com.recruit.manage.mapper.SysMenuMapper;
import com.recruit.manage.mapper.SysRoleMapper;
import com.recruit.manage.mapper.SysRoleMenuMapper;
import com.recruit.manage.mapper.SysUserRoleMapper;
import com.recruit.manage.service.PermissionService;
import com.recruit.manage.utils.CurrentUserContext;
import com.recruit.manage.vo.MenuTreeVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 权限管理服务实现类
 * 
 * 提供角色管理、菜单管理、权限分配等核心功能的具体实现。
 * 所有操作仅超级管理员可执行，通过CurrentUserContext.isSuperAdmin()判断。
 * 
 * @author recruit
 * @since 1.0.0
 */
@Service
public class PermissionServiceImpl implements PermissionService {

    @Resource
    private SysRoleMapper sysRoleMapper;

    @Resource
    private SysMenuMapper sysMenuMapper;

    @Resource
    private SysRoleMenuMapper sysRoleMenuMapper;

    @Resource
    private SysUserRoleMapper sysUserRoleMapper;

    /**
     * 超级管理员角色编码
     */
    private static final String SUPER_ADMIN_CODE = "SUPER_ADMIN";

    /**
     * 根菜单父ID
     */
    private static final long ROOT_PARENT_ID = 0;

    @Override
    public Result<List<SysRole>> getRoleList() {
        if (!CurrentUserContext.isSuperAdmin()) {
            return Result.forbidden();
        }
        List<SysRole> roles = sysRoleMapper.selectList(null);
        return Result.success(roles);
    }

    @Override
    public Result<Object> getRoleListPage(java.util.Map<String, Object> params) {
        if (!CurrentUserContext.isSuperAdmin()) {
            return Result.forbidden();
        }

        int pageNum = params.get("pageNum") != null ? Integer.parseInt(params.get("pageNum").toString()) : 1;
        int pageSize = params.get("pageSize") != null ? Integer.parseInt(params.get("pageSize").toString()) : 10;

        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        if (params.get("roleName") != null && !params.get("roleName").toString().isEmpty()) {
            wrapper.like(SysRole::getRoleName, params.get("roleName"));
        }
        if (params.get("status") != null) {
            wrapper.eq(SysRole::getStatus, Integer.parseInt(params.get("status").toString()));
        }
        wrapper.orderByDesc(SysRole::getCreateTime);

        com.baomidou.mybatisplus.extension.plugins.pagination.Page<SysRole> pageObj = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(pageNum, pageSize);
        com.baomidou.mybatisplus.core.metadata.IPage<SysRole> result = sysRoleMapper.selectPage(pageObj, wrapper);

        java.util.Map<String, Object> res = new java.util.HashMap<>();
        res.put("data", result.getRecords());
        res.put("total", result.getTotal());

        return Result.success(res);
    }

    @Override
    public Result<SysRole> getRoleById(Long roleId) {
        if (!CurrentUserContext.isSuperAdmin()) {
            return Result.forbidden();
        }
        SysRole role = sysRoleMapper.selectById(roleId);
        if (role == null) {
            return Result.fail("角色不存在");
        }
        return Result.success(role);
    }

    @Override
    @Transactional
    public Result<Object> addRole(SysRole role) {
        if (!CurrentUserContext.isSuperAdmin()) {
            return Result.forbidden();
        }

        if (role.getRoleName() == null || role.getRoleName().trim().isEmpty()) {
            return Result.fail("角色名称不能为空");
        }

        if (role.getRoleCode() == null || role.getRoleCode().trim().isEmpty()) {
            return Result.fail("角色编码不能为空");
        }

        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRole::getRoleCode, role.getRoleCode());
        if (sysRoleMapper.selectCount(wrapper) > 0) {
            return Result.fail("角色编码已存在");
        }

        role.setCreateTime(LocalDateTime.now());
        role.setUpdateTime(LocalDateTime.now());
        sysRoleMapper.insert(role);

        return Result.success();
    }

    @Override
    @Transactional
    public Result<Object> updateRole(Long roleId, SysRole role) {
        if (!CurrentUserContext.isSuperAdmin()) {
            return Result.forbidden();
        }

        SysRole existingRole = sysRoleMapper.selectById(roleId);
        if (existingRole == null) {
            return Result.fail("角色不存在");
        }

        if (SUPER_ADMIN_CODE.equals(existingRole.getRoleCode())) {
            return Result.fail("超级管理员角色不允许修改");
        }

        if (role.getRoleCode() != null && !role.getRoleCode().equals(existingRole.getRoleCode())) {
            LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SysRole::getRoleCode, role.getRoleCode());
            if (sysRoleMapper.selectCount(wrapper) > 0) {
                return Result.fail("角色编码已存在");
            }
            existingRole.setRoleCode(role.getRoleCode());
        }

        if (role.getRoleName() != null) {
            existingRole.setRoleName(role.getRoleName());
        }
        if (role.getRemark() != null) {
            existingRole.setRemark(role.getRemark());
        }
        existingRole.setUpdateTime(LocalDateTime.now());

        sysRoleMapper.updateById(existingRole);

        return Result.success();
    }

    @Override
    @Transactional
    public Result<Object> deleteRole(Long roleId) {
        if (!CurrentUserContext.isSuperAdmin()) {
            return Result.forbidden();
        }

        SysRole role = sysRoleMapper.selectById(roleId);
        if (role == null) {
            return Result.fail("角色不存在");
        }

        if (SUPER_ADMIN_CODE.equals(role.getRoleCode())) {
            return Result.fail("超级管理员角色不允许删除");
        }

        LambdaQueryWrapper<SysUserRole> userRoleWrapper = new LambdaQueryWrapper<>();
        userRoleWrapper.eq(SysUserRole::getRoleId, roleId);
        if (sysUserRoleMapper.selectCount(userRoleWrapper) > 0) {
            return Result.fail("该角色下存在用户，无法删除");
        }

        sysRoleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenu>().eq(SysRoleMenu::getRoleId, roleId));
        sysRoleMapper.deleteById(roleId);

        return Result.success();
    }

    @Override
    public Result<Object> getMenuTree() {
        if (!CurrentUserContext.isSuperAdmin()) {
            return Result.forbidden();
        }
        List<MenuTreeVO> tree = buildMenuTreeForRoleAssign();
        return Result.success(tree);
    }

    @Override
    public Result<Object> getCurrentUserMenu() {
        if (!CurrentUserContext.isSuperAdmin()) {
            Set<String> permissions = getCurrentUserPermissions();
            List<MenuTreeVO> tree = buildMenuTree(permissions);
            return Result.success(tree);
        }
        List<MenuTreeVO> tree = buildMenuTree(null);
        return Result.success(tree);
    }

    @Override
    @Transactional
    public Result<Object> assignMenuPermission(Long roleId, List<Long> menuIds) {
        if (!CurrentUserContext.isSuperAdmin()) {
            return Result.forbidden();
        }

        SysRole role = sysRoleMapper.selectById(roleId);
        if (role == null) {
            return Result.fail("角色不存在");
        }

        sysRoleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenu>().eq(SysRoleMenu::getRoleId, roleId));

        if (menuIds != null && !menuIds.isEmpty()) {
            for (Long menuId : menuIds) {
                SysRoleMenu roleMenu = new SysRoleMenu();
                roleMenu.setRoleId(roleId);
                roleMenu.setMenuId(menuId);
                sysRoleMenuMapper.insert(roleMenu);
            }
        }

        return Result.success();
    }

    @Override
    public Result<List<Long>> getRoleMenuIds(Long roleId) {
        if (!CurrentUserContext.isSuperAdmin()) {
            return Result.forbidden();
        }

        LambdaQueryWrapper<SysRoleMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRoleMenu::getRoleId, roleId);
        List<SysRoleMenu> roleMenus = sysRoleMenuMapper.selectList(wrapper);

        List<Long> menuIds = roleMenus.stream()
                .map(SysRoleMenu::getMenuId)
                .collect(Collectors.toList());

        return Result.success(menuIds);
    }

    @Override
    @Transactional
    public Result<Object> assignUserRole(Long userId, List<Long> roleIds) {
        if (!CurrentUserContext.isSuperAdmin()) {
            return Result.forbidden();
        }

        sysUserRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, userId));

        if (roleIds != null && !roleIds.isEmpty()) {
            for (Long roleId : roleIds) {
                if (sysRoleMapper.selectById(roleId) == null) {
                    return Result.fail("角色ID " + roleId + " 不存在");
                }
                SysUserRole userRole = new SysUserRole();
                userRole.setUserId(userId);
                userRole.setRoleId(roleId);
                sysUserRoleMapper.insert(userRole);
            }
        }

        return Result.success();
    }

    @Override
    public Result<List<Long>> getUserRoleIds(Long userId) {
        if (!CurrentUserContext.isSuperAdmin()) {
            return Result.forbidden();
        }

        LambdaQueryWrapper<SysUserRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUserRole::getUserId, userId);
        List<SysUserRole> userRoles = sysUserRoleMapper.selectList(wrapper);

        List<Long> roleIds = userRoles.stream()
                .map(SysUserRole::getRoleId)
                .collect(Collectors.toList());

        return Result.success(roleIds);
    }

    @Override
    public boolean hasPermission(String permission) {
        if (CurrentUserContext.isSuperAdmin()) {
            return true;
        }

        Set<String> permissions = getCurrentUserPermissions();
        if (permissions == null || permissions.isEmpty()) {
            return false;
        }

        String[] permissionArray = permission.split(",");
        for (String perm : permissionArray) {
            if (permissions.contains(perm.trim())) {
                return true;
            }
        }

        return false;
    }

    @Override
    public Set<String> getCurrentUserPermissions() {
        if (CurrentUserContext.isSuperAdmin()) {
            LambdaQueryWrapper<SysMenu> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SysMenu::getMenuType, 2);
            List<SysMenu> menus = sysMenuMapper.selectList(wrapper);
            return menus.stream()
                    .map(SysMenu::getPerms)
                    .filter(Objects::nonNull)
                    .filter(p -> !p.isEmpty())
                    .collect(Collectors.toSet());
        }

        Long userId = CurrentUserContext.getUserId();
        if (userId == null) {
            return Collections.emptySet();
        }

        LambdaQueryWrapper<SysUserRole> userRoleWrapper = new LambdaQueryWrapper<>();
        userRoleWrapper.eq(SysUserRole::getUserId, userId);
        List<SysUserRole> userRoles = sysUserRoleMapper.selectList(userRoleWrapper);

        if (userRoles.isEmpty()) {
            return Collections.emptySet();
        }

        List<Long> roleIds = userRoles.stream()
                .map(SysUserRole::getRoleId)
                .collect(Collectors.toList());

        LambdaQueryWrapper<SysRoleMenu> roleMenuWrapper = new LambdaQueryWrapper<>();
        roleMenuWrapper.in(SysRoleMenu::getRoleId, roleIds);
        List<SysRoleMenu> roleMenus = sysRoleMenuMapper.selectList(roleMenuWrapper);

        List<Long> menuIds = roleMenus.stream()
                .map(SysRoleMenu::getMenuId)
                .distinct()
                .collect(Collectors.toList());

        if (menuIds.isEmpty()) {
            return Collections.emptySet();
        }

        LambdaQueryWrapper<SysMenu> menuWrapper = new LambdaQueryWrapper<>();
        menuWrapper.in(SysMenu::getMenuId, menuIds);
        List<SysMenu> menus = sysMenuMapper.selectList(menuWrapper);

        return menus.stream()
                .map(SysMenu::getPerms)
                .filter(Objects::nonNull)
                .filter(p -> !p.isEmpty())
                .collect(Collectors.toSet());
    }

    /**
     * 构建菜单树
     * 
     * @param permissions 权限标识集合，为null时返回全量菜单
     * @return 菜单树结构
     */
    private List<MenuTreeVO> buildMenuTree(Set<String> permissions) {
        LambdaQueryWrapper<SysMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysMenu::getMenuType, 1);
        wrapper.orderByAsc(SysMenu::getSort);
        List<SysMenu> menus = sysMenuMapper.selectList(wrapper);

        Map<Long, SysMenu> sysMenuMap = new LinkedHashMap<>();
        for (SysMenu menu : menus) {
            sysMenuMap.put(menu.getMenuId(), menu);
        }

        Set<Long> accessibleMenuIds = new HashSet<>();
        if (permissions == null) {
            for (SysMenu menu : menus) {
                accessibleMenuIds.add(menu.getMenuId());
            }
        } else {
            LambdaQueryWrapper<SysMenu> allMenuWrapper = new LambdaQueryWrapper<>();
            allMenuWrapper.orderByAsc(SysMenu::getSort);
            List<SysMenu> allMenus = sysMenuMapper.selectList(allMenuWrapper);

            Map<Long, SysMenu> allSysMenuMap = new LinkedHashMap<>();
            for (SysMenu menu : allMenus) {
                allSysMenuMap.put(menu.getMenuId(), menu);
            }

            for (SysMenu menu : allMenus) {
                if (menu.getPerms() != null && !menu.getPerms().isEmpty()) {
                    if (permissions.contains(menu.getPerms())) {
                        accessibleMenuIds.add(menu.getMenuId());
                        Long parentId = menu.getParentId();
                        int maxDepth = 100;
                        int currentDepth = 0;
                        while (parentId != null && parentId != 0 && !accessibleMenuIds.contains(parentId) && currentDepth < maxDepth) {
                            accessibleMenuIds.add(parentId);
                            SysMenu parentMenu = allSysMenuMap.get(parentId);
                            if (parentMenu == null) {
                                break;
                            }
                            parentId = parentMenu.getParentId();
                            currentDepth++;
                        }
                    }
                }
            }
        }

        Map<Long, MenuTreeVO> menuMap = new LinkedHashMap<>();
        for (SysMenu menu : menus) {
            if (accessibleMenuIds.contains(menu.getMenuId())) {
                MenuTreeVO vo = MenuTreeVO.fromEntity(menu);
                menuMap.put(menu.getMenuId(), vo);
            }
        }

        List<MenuTreeVO> rootMenus = new ArrayList<>();
        Set<Long> processedIds = new HashSet<>();
        for (Map.Entry<Long, MenuTreeVO> entry : menuMap.entrySet()) {
            MenuTreeVO vo = entry.getValue();
            if (vo.isRoot()) {
                rootMenus.add(vo);
                processedIds.add(vo.getMenuId());
            } else if (vo.getParentId().equals(vo.getMenuId())) {
                rootMenus.add(vo);
                processedIds.add(vo.getMenuId());
            } else {
                MenuTreeVO parent = menuMap.get(vo.getParentId());
                if (parent != null && !parent.getMenuId().equals(vo.getMenuId())) {
                    parent.getChildren().add(vo);
                    processedIds.add(vo.getMenuId());
                } else {
                    rootMenus.add(vo);
                    processedIds.add(vo.getMenuId());
                }
            }
        }

        for (Map.Entry<Long, MenuTreeVO> entry : menuMap.entrySet()) {
            MenuTreeVO vo = entry.getValue();
            if (!processedIds.contains(vo.getMenuId())) {
                MenuTreeVO parent = menuMap.get(vo.getParentId());
                if (parent != null && !parent.getMenuId().equals(vo.getMenuId())) {
                    parent.getChildren().add(vo);
                } else {
                    rootMenus.add(vo);
                }
            }
        }

        rootMenus.sort(Comparator.comparing(MenuTreeVO::getSort));
        for (MenuTreeVO root : rootMenus) {
            root.getChildren().sort(Comparator.comparing(MenuTreeVO::getSort));
        }

        return rootMenus;
    }

    private List<MenuTreeVO> buildMenuTreeForRoleAssign() {
        LambdaQueryWrapper<SysMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysMenu::getMenuType, 1);
        wrapper.orderByAsc(SysMenu::getSort);
        List<SysMenu> menus = sysMenuMapper.selectList(wrapper);

        Map<Long, MenuTreeVO> menuMap = new LinkedHashMap<>();
        for (SysMenu menu : menus) {
            MenuTreeVO vo = MenuTreeVO.fromEntity(menu);
            menuMap.put(menu.getMenuId(), vo);
        }

        List<MenuTreeVO> rootMenus = new ArrayList<>();
        for (MenuTreeVO vo : menuMap.values()) {
            if (vo.isRoot() || vo.getParentId().equals(vo.getMenuId())) {
                rootMenus.add(vo);
            } else {
                MenuTreeVO parent = menuMap.get(vo.getParentId());
                if (parent != null && !parent.getMenuId().equals(vo.getMenuId())) {
                    parent.getChildren().add(vo);
                } else {
                    rootMenus.add(vo);
                }
            }
        }

        rootMenus.sort(Comparator.comparing(MenuTreeVO::getSort));
        for (MenuTreeVO root : rootMenus) {
            root.getChildren().sort(Comparator.comparing(MenuTreeVO::getSort));
        }

        return rootMenus;
    }
}
