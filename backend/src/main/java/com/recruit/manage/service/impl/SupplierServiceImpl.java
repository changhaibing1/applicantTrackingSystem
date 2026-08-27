package com.recruit.manage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.recruit.manage.common.BusinessException;
import com.recruit.manage.common.Result;
import com.recruit.manage.entity.SupplierInfo;
import com.recruit.manage.entity.SupplierRegister;
import com.recruit.manage.entity.SysOperLog;
import com.recruit.manage.entity.SysRole;
import com.recruit.manage.entity.SysUser;
import com.recruit.manage.entity.SysUserRole;
import com.recruit.manage.mapper.SupplierInfoMapper;
import com.recruit.manage.mapper.SupplierRegisterMapper;
import com.recruit.manage.mapper.SysRoleMapper;
import com.recruit.manage.mapper.SysUserMapper;
import com.recruit.manage.mapper.SysUserRoleMapper;
import com.recruit.manage.service.SupplierService;
import com.recruit.manage.service.SysOperLogService;
import com.recruit.manage.utils.CurrentUserContext;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 供应商全生命周期管理服务实现类
 * 
 * 提供供应商从注册、审核、管理到禁用的完整生命周期管理功能：
 * 1. 供应商自主注册 - 数据写入supplier_register表，待审核状态
 * 2. 注册审核管理 - 管理员审核通过/驳回，通过时自动创建用户账号和供应商信息
 * 3. 管理员手动新增 - 直接创建供应商信息和用户账号
 * 4. 供应商信息管理 - 列表查询、编辑、启用/禁用
 * 5. 供应商自我查看 - 供应商登录后查看自身信息
 * 6. 账号状态控制 - 禁用的供应商账号无法登录系统
 * 7. 操作日志记录 - 所有操作记录到sys_oper_log表
 * 
 * @author recruit
 * @since 1.0.0
 */
@Service
public class SupplierServiceImpl implements SupplierService {

    private final SupplierRegisterMapper supplierRegisterMapper;
    private final SupplierInfoMapper supplierInfoMapper;
    private final SysUserMapper sysUserMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SysUserRoleMapper sysUserRoleMapper;
    private final PasswordEncoder passwordEncoder;

    @Resource
    private SysOperLogService sysOperLogService;

    public SupplierServiceImpl(SupplierRegisterMapper supplierRegisterMapper, SupplierInfoMapper supplierInfoMapper,
                               SysUserMapper sysUserMapper, SysRoleMapper sysRoleMapper,
                               SysUserRoleMapper sysUserRoleMapper, PasswordEncoder passwordEncoder) {
        this.supplierRegisterMapper = supplierRegisterMapper;
        this.supplierInfoMapper = supplierInfoMapper;
        this.sysUserMapper = sysUserMapper;
        this.sysRoleMapper = sysRoleMapper;
        this.sysUserRoleMapper = sysUserRoleMapper;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * 供应商自主注册接口
     * 
     * 供应商通过此接口提交注册申请，数据写入supplier_register表，
     * 审核状态初始化为0（待审核）。
     * 
     * @param register 注册信息
     * @return 操作结果
     */
    @Override
    @Transactional
    public Result<Object> register(SupplierRegister register) {
        if (register.getUsername() == null || register.getUsername().trim().isEmpty()) {
            throw new BusinessException("账号不能为空");
        }

        if (register.getPassword() == null || register.getPassword().trim().isEmpty()) {
            throw new BusinessException("密码不能为空");
        }

        if (register.getSupplierName() == null || register.getSupplierName().trim().isEmpty()) {
            throw new BusinessException("供应商名称不能为空");
        }

        if (register.getUsci() != null && !register.getUsci().trim().isEmpty()) {
            validateUsci(register.getUsci());
            checkUsciUnique(register.getUsci(), null);
        }

        if (supplierRegisterMapper.selectOne(new LambdaQueryWrapper<SupplierRegister>()
                .eq(SupplierRegister::getUsername, register.getUsername())) != null) {
            throw new BusinessException("账号已存在");
        }

        if (sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, register.getUsername())) != null) {
            throw new BusinessException("账号已存在");
        }

        register.setPassword(passwordEncoder.encode(register.getPassword()));
        register.setAuditStatus(0);
        supplierRegisterMapper.insert(register);

        saveOperLog(null, null, "注册", "供应商注册：" + register.getSupplierName());

        return Result.success();
    }

    /**
     * 获取注册列表（审核列表）
     * 
     * 管理员查看所有待审核和已审核的注册申请。
     * 
     * @param params 查询参数（pageNum, pageSize, supplierName, auditStatus）
     * @return 注册列表
     */
    @Override
    public Result<Object> getRegisterList(Map<String, Object> params) {
        int pageNum = params.get("pageNum") != null ? Integer.parseInt(params.get("pageNum").toString()) : 1;
        int pageSize = params.get("pageSize") != null ? Integer.parseInt(params.get("pageSize").toString()) : 10;

        LambdaQueryWrapper<SupplierRegister> wrapper = new LambdaQueryWrapper<>();
        if (params.get("supplierName") != null) {
            wrapper.like(SupplierRegister::getSupplierName, params.get("supplierName"));
        }
        if (params.get("usci") != null && !params.get("usci").toString().trim().isEmpty()) {
            wrapper.like(SupplierRegister::getUsci, params.get("usci"));
        }
        if (params.get("auditStatus") != null) {
            wrapper.eq(SupplierRegister::getAuditStatus, params.get("auditStatus"));
        }
        wrapper.orderByDesc(SupplierRegister::getCreateTime);

        IPage<SupplierRegister> page = new Page<>(pageNum, pageSize);
        IPage<SupplierRegister> result = supplierRegisterMapper.selectPage(page, wrapper);
        return Result.success(result.getRecords(), result.getTotal());
    }

    /**
     * 注册审核接口
     * 
     * 管理员审核供应商注册申请：
     * - 审核通过（auditStatus=1）：自动创建supplier_info记录和sys_user账号，
     *   并分配SUPPLIER角色
     * - 审核驳回（auditStatus=2）：更新审核状态和驳回原因
     * 
     * @param regId 注册记录ID
     * @param auditStatus 审核状态：1通过 2驳回
     * @param auditRemark 审核备注（驳回原因）
     * @return 操作结果
     */
    @Override
    @Transactional
    public Result<Object> audit(Long regId, Integer auditStatus, String auditRemark) {
        SupplierRegister register = supplierRegisterMapper.selectById(regId);
        if (register == null) {
            throw new BusinessException("注册记录不存在");
        }

        if (register.getAuditStatus() != 0) {
            throw new BusinessException("该申请已审核过");
        }

        if (auditStatus != 1 && auditStatus != 2) {
            throw new BusinessException("审核状态只能是1（通过）或2（驳回）");
        }

        register.setAuditStatus(auditStatus);
        register.setAuditRemark(auditRemark);
        supplierRegisterMapper.updateById(register);

        String operContent = auditStatus == 1 
                ? "审核通过供应商注册：" + register.getSupplierName()
                : "审核驳回供应商注册：" + register.getSupplierName() + "，原因：" + auditRemark;

        if (auditStatus == 1) {
            SupplierInfo supplier = new SupplierInfo();
            supplier.setSupplierName(register.getSupplierName());
            supplier.setUsci(register.getUsci());
            supplier.setContactName(register.getContactName());
            supplier.setContactPhone(register.getContactPhone());
            supplier.setAuditStatus(1);
            supplier.setStatus(1);
            supplierInfoMapper.insert(supplier);

            SysUser user = new SysUser();
            user.setSupplierId(supplier.getSupplierId());
            user.setUsername(register.getUsername());
            user.setPassword(register.getPassword());
            user.setPhone(register.getContactPhone());
            user.setRealName(register.getContactName());
            user.setStatus(1);
            sysUserMapper.insert(user);

            SysRole role = sysRoleMapper.selectOne(new LambdaQueryWrapper<SysRole>()
                    .eq(SysRole::getRoleCode, "SUPPLIER"));
            if (role != null) {
                SysUserRole userRole = new SysUserRole();
                userRole.setUserId(user.getUserId());
                userRole.setRoleId(role.getRoleId());
                sysUserRoleMapper.insert(userRole);
            }
        }

        saveOperLog(operContent);

        return Result.success();
    }

    /**
     * 管理员手动新增供应商接口
     * 
     * 管理员直接创建供应商，同步创建sys_user用户账号，
     * 并自动分配SUPPLIER角色。
     * 
     * @param supplier 供应商信息（需包含username和password字段用于创建账号）
     * @return 操作结果
     */
    @Override
    @Transactional
    public Result<Object> add(SupplierInfo supplier) {
        if (supplier.getSupplierName() == null || supplier.getSupplierName().trim().isEmpty()) {
            throw new BusinessException("供应商名称不能为空");
        }

        if (supplier.getUsci() != null && !supplier.getUsci().trim().isEmpty()) {
            validateUsci(supplier.getUsci());
            checkUsciUnique(supplier.getUsci(), null);
        }

        if (supplier.getContactName() == null || supplier.getContactName().trim().isEmpty()) {
            throw new BusinessException("联系人不能为空");
        }

        if (supplier.getContactPhone() == null || supplier.getContactPhone().trim().isEmpty()) {
            throw new BusinessException("联系电话不能为空");
        }

        Map<String, Object> extraParams = extractExtraParams(supplier);
        String username = (String) extraParams.get("username");
        String password = (String) extraParams.get("password");

        if (username == null || username.trim().isEmpty()) {
            throw new BusinessException("登录账号不能为空");
        }

        if (password == null || password.trim().isEmpty()) {
            throw new BusinessException("登录密码不能为空");
        }

        if (supplierInfoMapper.selectOne(new LambdaQueryWrapper<SupplierInfo>()
                .eq(SupplierInfo::getSupplierName, supplier.getSupplierName())) != null) {
            throw new BusinessException("供应商已存在");
        }

        if (sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username)) != null) {
            throw new BusinessException("账号已存在");
        }

        supplier.setAuditStatus(1);
        supplier.setStatus(1);
        supplierInfoMapper.insert(supplier);

        SysUser user = new SysUser();
        user.setSupplierId(supplier.getSupplierId());
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setPhone(supplier.getContactPhone());
        user.setRealName(supplier.getContactName());
        user.setStatus(1);
        sysUserMapper.insert(user);

        SysRole role = sysRoleMapper.selectOne(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getRoleCode, "SUPPLIER"));
        if (role != null) {
            SysUserRole userRole = new SysUserRole();
            userRole.setUserId(user.getUserId());
            userRole.setRoleId(role.getRoleId());
            sysUserRoleMapper.insert(userRole);
        }

        saveOperLog("新增供应商：" + supplier.getSupplierName());

        return Result.success();
    }

    /**
     * 获取供应商列表
     * 
     * 支持分页查询和条件筛选（供应商名称、状态）。
     * 供应商账号只能查询自己的数据，管理员可查询全量数据。
     * 
     * @param params 查询参数（pageNum, pageSize, supplierName, status）
     * @return 供应商列表
     */
    @Override
    public Result<Object> list(Map<String, Object> params) {
        int pageNum = params.get("pageNum") != null ? Integer.parseInt(params.get("pageNum").toString()) : 1;
        int pageSize = params.get("pageSize") != null ? Integer.parseInt(params.get("pageSize").toString()) : 10;

        LambdaQueryWrapper<SupplierInfo> wrapper = new LambdaQueryWrapper<>();
        
        if (!CurrentUserContext.isAdmin() && CurrentUserContext.isSupplier()) {
            Long supplierId = CurrentUserContext.getSupplierId();
            if (supplierId != null) {
                wrapper.eq(SupplierInfo::getSupplierId, supplierId);
            }
        } else {
            if (params.get("supplierName") != null && !params.get("supplierName").toString().trim().isEmpty()) {
                wrapper.like(SupplierInfo::getSupplierName, params.get("supplierName"));
            }
            if (params.get("usci") != null && !params.get("usci").toString().trim().isEmpty()) {
                wrapper.like(SupplierInfo::getUsci, params.get("usci"));
            }
        }
        
        if (params.get("status") != null && !params.get("status").toString().trim().isEmpty()) {
            wrapper.eq(SupplierInfo::getStatus, params.get("status"));
        }
        wrapper.orderByDesc(SupplierInfo::getCreateTime);

        IPage<SupplierInfo> page = new Page<>(pageNum, pageSize);
        IPage<SupplierInfo> result = supplierInfoMapper.selectPage(page, wrapper);
        return Result.success(result.getRecords(), result.getTotal());
    }

    /**
     * 编辑供应商信息接口
     * 
     * 管理员编辑供应商基本信息。
     * 
     * @param supplier 供应商信息
     * @return 操作结果
     */
    @Override
    @Transactional
    public Result<Object> update(SupplierInfo supplier) {
        if (supplier.getSupplierId() == null) {
            throw new BusinessException("供应商ID不能为空");
        }

        SupplierInfo existing = supplierInfoMapper.selectById(supplier.getSupplierId());
        if (existing == null) {
            throw new BusinessException("供应商不存在");
        }

        if (supplier.getSupplierName() != null) {
            existing.setSupplierName(supplier.getSupplierName());
        }
        if (supplier.getUsci() != null) {
            if (!supplier.getUsci().trim().isEmpty()) {
                validateUsci(supplier.getUsci());
                checkUsciUnique(supplier.getUsci(), supplier.getSupplierId());
            }
            existing.setUsci(supplier.getUsci().trim().isEmpty() ? null : supplier.getUsci());
        }
        if (supplier.getContactName() != null) {
            existing.setContactName(supplier.getContactName());
        }
        if (supplier.getContactPhone() != null) {
            existing.setContactPhone(supplier.getContactPhone());
        }
        existing.setUpdateTime(LocalDateTime.now());
        supplierInfoMapper.updateById(existing);

        SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getSupplierId, supplier.getSupplierId()));
        if (user != null) {
            if (supplier.getContactPhone() != null) {
                user.setPhone(supplier.getContactPhone());
            }
            if (supplier.getContactName() != null) {
                user.setRealName(supplier.getContactName());
            }
            sysUserMapper.updateById(user);
        }

        saveOperLog("编辑供应商：" + existing.getSupplierName());

        return Result.success();
    }

    /**
     * 启用/禁用供应商接口
     * 
     * 禁用供应商时同步禁用其关联的用户账号，禁用账号无法登录系统。
     * 
     * @param supplierId 供应商ID
     * @param status 状态：0禁用 1启用
     * @return 操作结果
     */
    @Override
    @Transactional
    public Result<Object> status(Long supplierId, Integer status) {
        SupplierInfo supplier = supplierInfoMapper.selectById(supplierId);
        if (supplier == null) {
            throw new BusinessException("供应商不存在");
        }

        if (status != 0 && status != 1) {
            throw new BusinessException("状态只能是0（禁用）或1（启用）");
        }

        supplier.setStatus(status);
        supplier.setUpdateTime(LocalDateTime.now());
        supplierInfoMapper.updateById(supplier);

        SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getSupplierId, supplierId));
        if (user != null) {
            user.setStatus(status);
            sysUserMapper.updateById(user);
        }

        String operContent = status == 1 
                ? "启用供应商：" + supplier.getSupplierName()
                : "禁用供应商：" + supplier.getSupplierName();
        saveOperLog(operContent);

        return Result.success();
    }

    /**
     * 删除供应商接口
     * 
     * 删除供应商时同步删除其关联的用户账号和用户角色关系。
     * 
     * @param supplierId 供应商ID
     * @return 操作结果
     */
    @Override
    @Transactional
    public Result<Object> delete(Long supplierId) {
        SupplierInfo supplier = supplierInfoMapper.selectById(supplierId);
        if (supplier == null) {
            throw new BusinessException("供应商不存在");
        }

        SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getSupplierId, supplierId));
        if (user != null) {
            sysUserRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>()
                    .eq(SysUserRole::getUserId, user.getUserId()));
            sysUserMapper.deleteById(user.getUserId());
        }

        supplierInfoMapper.deleteById(supplierId);

        saveOperLog("删除供应商：" + supplier.getSupplierName());

        return Result.success();
    }

    /**
     * 供应商查看自身信息接口
     * 
     * 供应商用户登录后可查看自己的供应商信息。
     * 
     * @return 供应商信息
     */
    @Override
    public Result<Object> selfInfo() {
        Long userId = CurrentUserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        if (user.getSupplierId() == null) {
            throw new BusinessException("非供应商用户");
        }

        SupplierInfo supplier = supplierInfoMapper.selectById(user.getSupplierId());
        if (supplier == null) {
            throw new BusinessException("供应商信息不存在");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("supplierId", supplier.getSupplierId());
        result.put("supplierName", supplier.getSupplierName());
        result.put("usci", supplier.getUsci());
        result.put("contactName", supplier.getContactName());
        result.put("contactPhone", supplier.getContactPhone());
        result.put("username", user.getUsername());
        result.put("realName", user.getRealName());

        return Result.success(result);
    }

    /**
     * 保存操作日志
     * 
     * @param operContent 操作内容
     */
    private void saveOperLog(String operContent) {
        Long userId = CurrentUserContext.getUserId();
        String username = CurrentUserContext.getUsername();
        saveOperLog(userId, username, "操作", operContent);
    }

    /**
     * 保存操作日志
     * 
     * @param userId 用户ID（可为null，用于注册操作）
     * @param username 用户名（可为null，用于注册操作）
     * @param operType 操作类型
     * @param operContent 操作内容
     */
    private void saveOperLog(Long userId, String username, String operType, String operContent) {
        try {
            SysOperLog log = new SysOperLog();
            if (userId != null) {
                log.setOperUserId(userId);
            }
            if (username != null) {
                log.setOperUsername(username);
            }
            log.setOperType(operType);
            log.setOperContent(operContent);
            log.setArchiveTag(0);
            sysOperLogService.save(log);
        } catch (Exception e) {
            // 日志记录失败不影响主业务
        }
    }

    /**
     * 从SupplierInfo对象中提取额外参数（username, password）
     * 
     * @param supplier 供应商对象
     * @return 额外参数映射
     */
    private Map<String, Object> extractExtraParams(SupplierInfo supplier) {
        Map<String, Object> params = new HashMap<>();
        try {
            java.lang.reflect.Field usernameField = SupplierInfo.class.getDeclaredField("username");
            usernameField.setAccessible(true);
            params.put("username", usernameField.get(supplier));

            java.lang.reflect.Field passwordField = SupplierInfo.class.getDeclaredField("password");
            passwordField.setAccessible(true);
            params.put("password", passwordField.get(supplier));
        } catch (Exception e) {
            // 忽略反射异常
        }
        return params;
    }

    /**
     * 校验统一社会信用代码格式
     * 
     * 统一社会信用代码为18位：
     * - 第1位：登记管理部门代码
     * - 第2-7位：机构类别代码
     * - 第8位：机构组织形式代码
     * - 第9-17位：组织机构代码
     * - 第18位：校验码（数字或X）
     */
    private void validateUsci(String usci) {
        if (usci == null || usci.trim().isEmpty()) {
            return;
        }
        usci = usci.trim();
        if (usci.length() != 18) {
            throw new BusinessException("统一社会信用代码必须为18位");
        }
        if (!usci.matches("[0-9A-HJ-NPQRTUWXY][0-9]{6}[0-9A-HJ-NPQRTUWXY]{10}[0-9A-HJ-NPQRTUWXY]")) {
            throw new BusinessException("统一社会信用代码格式不正确");
        }
    }

    /**
     * 校验USCI唯一性
     */
    private void checkUsciUnique(String usci, Long excludeSupplierId) {
        LambdaQueryWrapper<SupplierInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SupplierInfo::getUsci, usci.trim());
        if (excludeSupplierId != null) {
            wrapper.ne(SupplierInfo::getSupplierId, excludeSupplierId);
        }
        if (supplierInfoMapper.selectOne(wrapper) != null) {
            throw new BusinessException("统一社会信用代码已存在");
        }

        LambdaQueryWrapper<SupplierRegister> regWrapper = new LambdaQueryWrapper<>();
        regWrapper.eq(SupplierRegister::getUsci, usci.trim());
        if (supplierRegisterMapper.selectOne(regWrapper) != null) {
            throw new BusinessException("统一社会信用代码已被注册申请占用");
        }
    }
}