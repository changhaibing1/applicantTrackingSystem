package com.recruit.manage.controller;

import com.recruit.manage.annotation.RequirePermission;
import com.recruit.manage.common.Result;
import com.recruit.manage.entity.SupplierInfo;
import com.recruit.manage.entity.SupplierRegister;
import com.recruit.manage.service.SupplierService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 供应商全生命周期管理控制器
 * 
 * 对应API文档模块2，提供供应商从注册、审核到管理的完整生命周期管理接口：
 * 1. 供应商自主注册 - POST /api/supplier/register
 * 2. 注册审核列表 - GET /api/supplier/register/list
 * 3. 注册审核 - PUT /api/supplier/audit
 * 4. 管理员手动新增 - POST /api/supplier/add
 * 5. 供应商列表 - GET /api/supplier/list
 * 6. 编辑供应商 - PUT /api/supplier/update
 * 7. 启用/禁用 - PUT /api/supplier/status
 * 8. 供应商查看自身信息 - GET /api/supplier/selfInfo
 * 
 * @author recruit
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/supplier")
public class SupplierController {

    private final SupplierService supplierService;

    public SupplierController(SupplierService supplierService) {
        this.supplierService = supplierService;
    }

    /**
     * 供应商自主注册接口
     * 
     * 供应商通过此接口提交注册申请，数据写入supplier_register表，
     * 审核状态初始化为0（待审核），无需登录即可访问。
     * 
     * @param register 注册信息（包含username, password, supplierName, contactName, contactPhone）
     * @return 操作结果
     */
    @PostMapping("/register")
    public Result<Object> register(@RequestBody SupplierRegister register) {
        return supplierService.register(register);
    }

    /**
     * 获取注册列表（审核列表）
     * 
     * 管理员查看所有待审核和已审核的注册申请。
     * 
     * @param params 查询参数（pageNum, pageSize, supplierName, auditStatus）
     * @return 注册列表
     */
    @RequirePermission("supplier:audit")
    @GetMapping("/register/list")
    public Result<Object> getRegisterList(@RequestParam Map<String, Object> params) {
        return supplierService.getRegisterList(params);
    }

    /**
     * 注册审核接口
     * 
     * 管理员审核供应商注册申请：
     * - 审核通过（auditStatus=1）：自动创建supplier_info记录和sys_user账号
     * - 审核驳回（auditStatus=2）：更新审核状态和驳回原因
     * 
     * @param params 审核参数（regId, auditStatus, auditRemark）
     * @return 操作结果
     */
    @RequirePermission("supplier:audit:pass")
    @PutMapping("/audit")
    public Result<Object> audit(@RequestBody Map<String, Object> params) {
        return supplierService.audit(
                Long.parseLong(params.get("regId").toString()),
                Integer.parseInt(params.get("auditStatus").toString()),
                params.get("auditRemark") != null ? params.get("auditRemark").toString() : null
        );
    }

    /**
     * 管理员手动新增供应商接口
     * 
     * 管理员直接创建供应商，同步创建sys_user用户账号，并分配SUPPLIER角色。
     * 
     * @param supplier 供应商信息（包含supplierName, contactName, contactPhone, username, password）
     * @return 操作结果
     */
    @RequirePermission("supplier:add")
    @PostMapping("/add")
    public Result<Object> add(@RequestBody SupplierInfo supplier) {
        return supplierService.add(supplier);
    }

    /**
     * 获取供应商列表
     * 
     * 支持分页查询和条件筛选（供应商名称、状态）。
     * 
     * @param params 查询参数（pageNum, pageSize, supplierName, status）
     * @return 供应商列表
     */
    @RequirePermission("supplier:list")
    @GetMapping("/list")
    public Result<Object> list(@RequestParam Map<String, Object> params) {
        return supplierService.list(params);
    }

    /**
     * 编辑供应商信息接口
     * 
     * 管理员编辑供应商基本信息。
     * 
     * @param supplier 供应商信息（必须包含supplierId）
     * @return 操作结果
     */
    @RequirePermission("supplier:update")
    @PutMapping("/update")
    public Result<Object> update(@RequestBody SupplierInfo supplier) {
        return supplierService.update(supplier);
    }

    /**
     * 启用/禁用供应商接口
     * 
     * 禁用供应商时同步禁用其关联的用户账号，禁用账号无法登录系统。
     * 
     * @param params 参数（supplierId, status）
     * @return 操作结果
     */
    @RequirePermission("supplier:status")
    @PutMapping("/status")
    public Result<Object> status(@RequestBody Map<String, Object> params) {
        return supplierService.status(
                Long.parseLong(params.get("supplierId").toString()),
                Integer.parseInt(params.get("status").toString())
        );
    }

    /**
     * 供应商查看自身信息接口
     * 
     * 供应商用户登录后可查看自己的供应商信息。
     * 
     * @return 供应商信息
     */
    @RequirePermission("supplier:selfInfo")
    @GetMapping("/selfInfo")
    public Result<Object> selfInfo() {
        return supplierService.selfInfo();
    }

    /**
     * 删除供应商接口
     * 
     * 删除供应商时同步删除其关联的用户账号和用户角色关系。
     * 
     * @param supplierId 供应商ID
     * @return 操作结果
     */
    @RequirePermission("supplier:delete")
    @DeleteMapping("/{supplierId}")
    public Result<Object> delete(@PathVariable Long supplierId) {
        return supplierService.delete(supplierId);
    }
}