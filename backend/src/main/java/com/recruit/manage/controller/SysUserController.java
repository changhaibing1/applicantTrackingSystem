package com.recruit.manage.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.recruit.manage.annotation.RequirePermission;
import com.recruit.manage.common.BusinessException;
import com.recruit.manage.common.Result;
import com.recruit.manage.entity.SysRole;
import com.recruit.manage.entity.SysUser;
import com.recruit.manage.entity.SysUserRole;
import com.recruit.manage.mapper.SysRoleMapper;
import com.recruit.manage.mapper.SysUserMapper;
import com.recruit.manage.mapper.SysUserRoleMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/user")
public class SysUserController {

    @Resource
    private SysUserMapper sysUserMapper;

    @Resource
    private SysRoleMapper sysRoleMapper;

    @Resource
    private SysUserRoleMapper sysUserRoleMapper;

    @Resource
    private PasswordEncoder passwordEncoder;

    @RequirePermission("user:list")
    @GetMapping("/list")
    public Result<Object> getUserList(@RequestParam Map<String, Object> params) {
        int pageNum = params.get("pageNum") != null ? Integer.parseInt(params.get("pageNum").toString()) : 1;
        int pageSize = params.get("pageSize") != null ? Integer.parseInt(params.get("pageSize").toString()) : 10;

        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        if (params.get("username") != null && !params.get("username").toString().isEmpty()) {
            wrapper.like(SysUser::getUsername, params.get("username"));
        }
        if (params.get("realName") != null && !params.get("realName").toString().isEmpty()) {
            wrapper.like(SysUser::getRealName, params.get("realName"));
        }
        if (params.get("status") != null) {
            wrapper.eq(SysUser::getStatus, Integer.parseInt(params.get("status").toString()));
        }
        if (params.get("roleId") != null) {
            Long roleId = Long.parseLong(params.get("roleId").toString());
            List<Long> userIds = sysUserRoleMapper.selectList(new LambdaQueryWrapper<SysUserRole>()
                    .eq(SysUserRole::getRoleId, roleId))
                    .stream()
                    .map(SysUserRole::getUserId)
                    .collect(Collectors.toList());
            if (!userIds.isEmpty()) {
                wrapper.in(SysUser::getUserId, userIds);
            } else {
                wrapper.eq(SysUser::getUserId, -1L);
            }
        }
        wrapper.orderByDesc(SysUser::getCreateTime);

        Page<SysUser> pageObj = new Page<>(pageNum, pageSize);
        IPage<SysUser> result = sysUserMapper.selectPage(pageObj, wrapper);

        List<Map<String, Object>> userList = result.getRecords().stream().map(user -> {
            Map<String, Object> map = new HashMap<>();
            map.put("userId", user.getUserId());
            map.put("username", user.getUsername());
            map.put("realName", user.getRealName());
            map.put("phone", user.getPhone());
            map.put("email", user.getEmail());
            map.put("status", user.getStatus());
            map.put("createTime", user.getCreateTime());

            List<SysUserRole> userRoles = sysUserRoleMapper.selectList(new LambdaQueryWrapper<SysUserRole>()
                    .eq(SysUserRole::getUserId, user.getUserId()));
            List<String> roleNames = userRoles.stream()
                    .map(ur -> {
                        SysRole role = sysRoleMapper.selectById(ur.getRoleId());
                        return role != null ? role.getRoleName() : "";
                    })
                    .collect(Collectors.toList());
            map.put("roleNames", String.join(", ", roleNames));

            return map;
        }).collect(Collectors.toList());

        Map<String, Object> res = new HashMap<>();
        res.put("data", userList);
        res.put("total", result.getTotal());

        return Result.success(res);
    }

    @RequirePermission("user:list")
    @GetMapping("/{userId}")
    public Result<Object> getUserById(@PathVariable Long userId) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            return Result.fail("用户不存在");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("userId", user.getUserId());
        result.put("username", user.getUsername());
        result.put("realName", user.getRealName());
        result.put("phone", user.getPhone());
        result.put("email", user.getEmail());
        result.put("status", user.getStatus());
        result.put("remark", user.getRemark());

        List<Long> roleIds = sysUserRoleMapper.selectList(new LambdaQueryWrapper<SysUserRole>()
                .eq(SysUserRole::getUserId, userId))
                .stream()
                .map(SysUserRole::getRoleId)
                .collect(Collectors.toList());
        result.put("roleIds", roleIds);

        return Result.success(result);
    }

    @RequirePermission("user:add")
    @PostMapping
    public Result<Object> addUser(@RequestBody Map<String, Object> params) {
        String username = params.get("username") != null ? params.get("username").toString() : "";
        String password = params.get("password") != null ? params.get("password").toString() : "";
        String realName = params.get("realName") != null ? params.get("realName").toString() : "";
        String phone = params.get("phone") != null ? params.get("phone").toString() : "";
        String email = params.get("email") != null ? params.get("email").toString() : "";
        String remark = params.get("remark") != null ? params.get("remark").toString() : "";
        Integer status = params.get("status") != null ? Integer.parseInt(params.get("status").toString()) : 1;
        @SuppressWarnings("unchecked")
        List<Long> roleIds = (List<Long>) params.get("roleIds");

        if (username.isEmpty()) {
            return Result.fail("账号不能为空");
        }
        if (password.isEmpty()) {
            return Result.fail("密码不能为空");
        }
        if (realName.isEmpty()) {
            return Result.fail("昵称不能为空");
        }

        if (sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username)) != null) {
            return Result.fail("账号已存在");
        }

        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setRealName(realName);
        user.setPhone(phone);
        user.setEmail(email);
        user.setRemark(remark);
        user.setStatus(status);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        sysUserMapper.insert(user);

        if (roleIds != null && !roleIds.isEmpty()) {
            for (Long roleId : roleIds) {
                SysUserRole userRole = new SysUserRole();
                userRole.setUserId(user.getUserId());
                userRole.setRoleId(roleId);
                sysUserRoleMapper.insert(userRole);
            }
        }

        return Result.success();
    }

    @RequirePermission("user:edit")
    @PutMapping("/{userId}")
    public Result<Object> updateUser(@PathVariable Long userId, @RequestBody Map<String, Object> params) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            return Result.fail("用户不存在");
        }

        String realName = params.get("realName") != null ? params.get("realName").toString() : "";
        String phone = params.get("phone") != null ? params.get("phone").toString() : "";
        String email = params.get("email") != null ? params.get("email").toString() : "";
        String remark = params.get("remark") != null ? params.get("remark").toString() : "";
        Integer status = params.get("status") != null ? Integer.parseInt(params.get("status").toString()) : null;
        String password = params.get("password") != null ? params.get("password").toString() : "";
        @SuppressWarnings("unchecked")
        List<Long> roleIds = (List<Long>) params.get("roleIds");

        if (realName.isEmpty()) {
            return Result.fail("昵称不能为空");
        }

        if (!password.isEmpty()) {
            user.setPassword(passwordEncoder.encode(password));
        }
        user.setRealName(realName);
        user.setPhone(phone);
        user.setEmail(email);
        user.setRemark(remark);
        if (status != null) {
            user.setStatus(status);
        }
        user.setUpdateTime(LocalDateTime.now());
        sysUserMapper.updateById(user);

        if (roleIds != null) {
            sysUserRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, userId));
            for (Long roleId : roleIds) {
                SysUserRole userRole = new SysUserRole();
                userRole.setUserId(userId);
                userRole.setRoleId(roleId);
                sysUserRoleMapper.insert(userRole);
            }
        }

        return Result.success();
    }

    @RequirePermission("user:delete")
    @DeleteMapping("/{userId}")
    public Result<Object> deleteUser(@PathVariable Long userId) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            return Result.fail("用户不存在");
        }

        sysUserRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, userId));

        user.setStatus(0);
        sysUserMapper.updateById(user);

        return Result.success();
    }

    @RequirePermission("user:assign")
    @PostMapping("/{userId}/role")
    public Result<Object> assignUserRole(@PathVariable Long userId, @RequestBody Map<String, List<Long>> params) {
        List<Long> roleIds = params.get("roleIds");

        sysUserRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, userId));

        if (roleIds != null && !roleIds.isEmpty()) {
            for (Long roleId : roleIds) {
                SysUserRole userRole = new SysUserRole();
                userRole.setUserId(userId);
                userRole.setRoleId(roleId);
                sysUserRoleMapper.insert(userRole);
            }
        }

        return Result.success();
    }

    @RequirePermission("user:list")
    @GetMapping("/role/list")
    public Result<List<SysRole>> getRoleList() {
        List<SysRole> roles = sysRoleMapper.selectList(null);
        return Result.success(roles);
    }
}
