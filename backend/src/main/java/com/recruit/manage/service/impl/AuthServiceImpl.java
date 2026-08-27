package com.recruit.manage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.recruit.manage.common.BusinessException;
import com.recruit.manage.common.Result;
import com.recruit.manage.entity.SysOperLog;
import com.recruit.manage.entity.SysRole;
import com.recruit.manage.entity.SysUser;
import com.recruit.manage.entity.SysUserRole;
import com.recruit.manage.mapper.SysRoleMapper;
import com.recruit.manage.mapper.SysUserMapper;
import com.recruit.manage.mapper.SysUserRoleMapper;
import com.recruit.manage.service.AuthService;
import com.recruit.manage.service.SmsService;
import com.recruit.manage.service.SysOperLogService;
import com.recruit.manage.utils.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper sysUserMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SysUserRoleMapper sysUserRoleMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final SmsService smsService;
    private final SysOperLogService sysOperLogService;

    private final Map<String, String> verifyCodeStore = new ConcurrentHashMap<>();
    private final Map<String, Long> verifyCodeExpire = new ConcurrentHashMap<>();

    public AuthServiceImpl(SysUserMapper sysUserMapper, SysRoleMapper sysRoleMapper,
                           SysUserRoleMapper sysUserRoleMapper, PasswordEncoder passwordEncoder, 
                           JwtUtil jwtUtil, SmsService smsService, SysOperLogService sysOperLogService) {
        this.sysUserMapper = sysUserMapper;
        this.sysRoleMapper = sysRoleMapper;
        this.sysUserRoleMapper = sysUserRoleMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.smsService = smsService;
        this.sysOperLogService = sysOperLogService;
    }

    @Override
    @Transactional
    public Result<Object> login(String username, String password) {
        SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username));

        if (user == null) {
            throw new BusinessException("账号不存在");
        }

        if (user.getStatus() == 0) {
            throw new BusinessException("账号已禁用");
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new BusinessException("密码错误");
        }

        String roleCode = getRoleCodeByUserId(user.getUserId());
        String roleName = getRoleNameByRoleCode(roleCode);
        String token = jwtUtil.generateToken(user.getUserId(), user.getUsername(), user.getSupplierId(), roleCode);

        user.setLastLoginTime(LocalDateTime.now());
        sysUserMapper.updateById(user);

        saveOperLog(user.getUserId(), user.getUsername(), "登录", "账号密码登录成功");

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userId", user.getUserId());
        result.put("username", user.getUsername());
        result.put("roleCode", roleCode);
        result.put("roleName", roleName);
        result.put("supplierId", user.getSupplierId());
        result.put("realName", user.getRealName());

        return Result.success(result);
    }

    @Override
    @Transactional
    public Result<Object> smsLogin(String phone, String code) {
        if (!smsService.verifySmsCode(phone, code)) {
            throw new BusinessException("验证码错误或已过期");
        }

        SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getPhone, phone));

        if (user == null) {
            throw new BusinessException("手机号未注册");
        }

        if (user.getStatus() == 0) {
            throw new BusinessException("账号已禁用");
        }

        String roleCode = getRoleCodeByUserId(user.getUserId());
        String roleName = getRoleNameByRoleCode(roleCode);
        String token = jwtUtil.generateToken(user.getUserId(), user.getUsername(), user.getSupplierId(), roleCode);

        user.setLastLoginTime(LocalDateTime.now());
        sysUserMapper.updateById(user);

        saveOperLog(user.getUserId(), user.getUsername(), "登录", "短信验证码登录成功");

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userId", user.getUserId());
        result.put("username", user.getUsername());
        result.put("roleCode", roleCode);
        result.put("roleName", roleName);
        result.put("supplierId", user.getSupplierId());
        result.put("realName", user.getRealName());

        return Result.success(result);
    }

    @Override
    public Result<Object> getSmsCode(String phone) {
        SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getPhone, phone));

        if (user == null) {
            throw new BusinessException("手机号未注册");
        }

        return smsService.sendSmsCode(phone);
    }

    @Override
    @Transactional
    public Result<Object> resetPwd(String phone, String code, String newPassword) {
        if (!smsService.verifySmsCode(phone, code)) {
            throw new BusinessException("验证码错误或已过期");
        }

        SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getPhone, phone));

        if (user == null) {
            throw new BusinessException("手机号未注册");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        sysUserMapper.updateById(user);

        saveOperLog(user.getUserId(), user.getUsername(), "修改", "重置密码成功");

        return Result.success();
    }

    @Override
    public Result<Object> logout() {
        Long userId = getCurrentUserId();
        String username = getCurrentUsername();
        
        if (userId != null) {
            saveOperLog(userId, username, "登录", "退出登录");
        }
        
        return Result.success();
    }

    @Override
    public Result<Object> getUserInfo() {
        Long userId = getCurrentUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        String roleCode = getRoleCodeByUserId(userId);
        String roleName = getRoleNameByRoleCode(roleCode);

        Map<String, Object> result = new HashMap<>();
        result.put("userId", user.getUserId());
        result.put("username", user.getUsername());
        result.put("realName", user.getRealName());
        result.put("phone", user.getPhone());
        result.put("roleCode", roleCode);
        result.put("roleName", roleName);
        result.put("status", user.getStatus());
        result.put("createTime", user.getCreateTime());
        result.put("lastLoginTime", user.getLastLoginTime());

        return Result.success(result);
    }

    @Override
    @Transactional
    public Result<Object> changePwd(String oldPassword, String newPassword) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException("旧密码错误");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        sysUserMapper.updateById(user);

        saveOperLog(userId, user.getUsername(), "修改", "修改密码成功");

        return Result.success();
    }

    @Override
    public Result<Object> getSecurityInfo() {
        Long userId = getCurrentUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("userId", user.getUserId());
        result.put("username", user.getUsername());
        result.put("phone", user.getPhone());
        result.put("email", user.getEmail());
        result.put("status", user.getStatus());

        return Result.success(result);
    }

    @Override
    public Result<Object> sendVerifyCode(String type, String target) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        String code = String.valueOf((int) ((Math.random() * 9 + 1) * 100000));
        String key = userId + ":" + type + ":" + target;
        verifyCodeStore.put(key, code);
        verifyCodeExpire.put(key, System.currentTimeMillis() + 300000);

        Map<String, Object> result = new HashMap<>();
        result.put("code", code);
        return Result.success(result);
    }

    @Override
    @Transactional
    public Result<Object> changePhone(String newPhone, String code) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        String key = userId + ":phone:" + newPhone;
        String storedCode = verifyCodeStore.get(key);
        Long expireTime = verifyCodeExpire.get(key);

        if (storedCode == null || expireTime == null || System.currentTimeMillis() > expireTime) {
            throw new BusinessException("验证码已过期，请重新获取");
        }
        if (!storedCode.equals(code)) {
            throw new BusinessException("验证码错误");
        }

        SysUser existUser = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getPhone, newPhone));
        if (existUser != null && !existUser.getUserId().equals(userId)) {
            throw new BusinessException("该手机号已被绑定");
        }

        verifyCodeStore.remove(key);
        verifyCodeExpire.remove(key);

        user.setPhone(newPhone);
        user.setUpdateTime(LocalDateTime.now());
        sysUserMapper.updateById(user);

        saveOperLog(userId, user.getUsername(), "修改", "修改手机号成功");

        return Result.success();
    }

    @Override
    @Transactional
    public Result<Object> changeEmail(String newEmail, String code) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        String key = userId + ":email:" + newEmail;
        String storedCode = verifyCodeStore.get(key);
        Long expireTime = verifyCodeExpire.get(key);

        if (storedCode == null || expireTime == null || System.currentTimeMillis() > expireTime) {
            throw new BusinessException("验证码已过期，请重新获取");
        }
        if (!storedCode.equals(code)) {
            throw new BusinessException("验证码错误");
        }

        verifyCodeStore.remove(key);
        verifyCodeExpire.remove(key);

        user.setEmail(newEmail);
        user.setUpdateTime(LocalDateTime.now());
        sysUserMapper.updateById(user);

        saveOperLog(userId, user.getUsername(), "修改", "修改邮箱成功");

        return Result.success();
    }

    @Override
    @Transactional
    public Result<Object> deactivateAccount(String password) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new BusinessException("密码错误");
        }

        user.setStatus(0);
        user.setUpdateTime(LocalDateTime.now());
        sysUserMapper.updateById(user);

        saveOperLog(userId, user.getUsername(), "修改", "注销账号");

        return Result.success();
    }

    private String getRoleCodeByUserId(Long userId) {
        SysUserRole userRole = sysUserRoleMapper.selectOne(new LambdaQueryWrapper<SysUserRole>()
                .eq(SysUserRole::getUserId, userId));

        if (userRole == null) {
            throw new BusinessException("用户未分配角色");
        }

        SysRole role = sysRoleMapper.selectById(userRole.getRoleId());
        return role != null ? role.getRoleCode() : null;
    }

    private String getRoleNameByRoleCode(String roleCode) {
        SysRole role = sysRoleMapper.selectOne(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getRoleCode, roleCode));
        return role != null ? role.getRoleName() : null;
    }

    private void saveOperLog(Long userId, String username, String operType, String operContent) {
        SysOperLog log = new SysOperLog();
        log.setOperUserId(userId);
        log.setOperUsername(username);
        log.setOperType(operType);
        log.setOperContent(operContent);
        log.setArchiveTag(0);
        sysOperLogService.save(log);
    }

    private Long getCurrentUserId() {
        try {
            Object principal = org.springframework.security.core.context.SecurityContextHolder
                    .getContext().getAuthentication().getPrincipal();
            if (principal instanceof com.recruit.manage.filter.JwtAuthenticationFilter.UserPrincipal) {
                return ((com.recruit.manage.filter.JwtAuthenticationFilter.UserPrincipal) principal).getUserId();
            }
        } catch (Exception e) {
            // ignore
        }
        return null;
    }

    private String getCurrentUsername() {
        try {
            Object principal = org.springframework.security.core.context.SecurityContextHolder
                    .getContext().getAuthentication().getPrincipal();
            if (principal instanceof com.recruit.manage.filter.JwtAuthenticationFilter.UserPrincipal) {
                return ((com.recruit.manage.filter.JwtAuthenticationFilter.UserPrincipal) principal).getUsername();
            }
        } catch (Exception e) {
            // ignore
        }
        return null;
    }
}