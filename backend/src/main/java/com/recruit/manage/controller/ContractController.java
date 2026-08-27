package com.recruit.manage.controller;

import com.recruit.manage.annotation.RequirePermission;
import com.recruit.manage.common.Result;
import com.recruit.manage.entity.ContractInfo;
import com.recruit.manage.service.ContractService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;

/**
 * 供应商合同管理控制器
 * 
 * 对应API文档模块4，提供供应商合同的完整管理接口：
 * 
 * 合同管理：
 * 1. 新增合同 - POST /api/contract/add
 * 2. 修改合同 - PUT /api/contract/update
 * 3. 删除合同 - DELETE /api/contract/{id}
 * 4. 查询合同列表 - GET /api/contract/list
 * 5. 查询合同详情 - GET /api/contract/{id}
 * 6. 批量导入合同 - POST /api/contract/batchImport
 * 7. 下载导入模板 - GET /api/contract/downloadTemplate
 * 
 * 权限控制：
 * - 供应商：可新增合同、查询合同列表
 * - 管理员：可执行所有操作
 * - 合同列表仅返回当前登录供应商的合同（管理员可查看全部）
 * 
 * @author recruit
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/contract")
public class ContractController {

    private final ContractService contractService;

    public ContractController(ContractService contractService) {
        this.contractService = contractService;
    }

    /**
     * 新增合同
     * 
     * @param contract 合同信息（必须包含contractNo、contractName字段）
     * @return 操作结果
     */
    @RequirePermission("contract:add")
    @PostMapping("/add")
    public Result<Object> add(@RequestBody ContractInfo contract) {
        return contractService.add(contract);
    }

    /**
     * 修改合同
     * 
     * @param contract 合同信息（必须包含contractId字段）
     * @return 操作结果
     */
    @RequirePermission("contract:update")
    @PutMapping("/update")
    public Result<Object> update(@RequestBody ContractInfo contract) {
        return contractService.update(contract);
    }

    /**
     * 删除合同
     * 
     * @param id 合同ID
     * @return 操作结果
     */
    @RequirePermission("contract:delete")
    @DeleteMapping("/{id}")
    public Result<Object> delete(@PathVariable Long id) {
        return contractService.delete(id);
    }

    /**
     * 查询合同列表
     * 
     * @param contractNo 合同编号（可选，模糊匹配）
     * @param contractName 合同名称（可选，模糊匹配）
     * @param resourcePoolCategory 资源池类别（可选，精确匹配）
     * @param pageNum 页码（默认1）
     * @param pageSize 每页大小（默认10）
     * @return 当前供应商的合同列表
     */
    @RequirePermission("contract:list")
    @GetMapping("/list")
    public Result<Object> list(@RequestParam(required = false) String contractNo,
                               @RequestParam(required = false) String contractName,
                               @RequestParam(required = false) String resourcePoolCategory,
                               @RequestParam(defaultValue = "1") Integer pageNum,
                               @RequestParam(defaultValue = "10") Integer pageSize) {
        return contractService.list(contractNo, contractName, resourcePoolCategory, pageNum, pageSize);
    }

    /**
     * 查询合同详情
     * 
     * @param id 合同ID
     * @return 合同详情
     */
    @RequirePermission("contract:detail")
    @GetMapping("/{id}")
    public Result<Object> getById(@PathVariable Long id) {
        return contractService.getById(id);
    }

    /**
     * 批量导入合同
     * 
     * Excel格式要求（第一行为表头）：
     * 列1: 合同编号（必填）
     * 列2: 合同名称（必填）
     * 列3: 资源池类别（填写resource_pool表中存在的类别名称）
     * 列4: 供应商（可选）
     * 
     * @param file Excel文件
     * @return 导入结果（包含成功数、失败数、失败原因）
     */
    @RequirePermission("contract:batchImport")
    @PostMapping("/batchImport")
    public Result<Object> batchImport(@RequestParam("file") MultipartFile file) {
        return contractService.batchImport(file);
    }

    /**
     * 下载合同导入模板
     * 
     * @return Excel模板文件
     */
    @RequirePermission("contract:batchImport")
    @GetMapping("/downloadTemplate")
    public void downloadTemplate(HttpServletResponse response) {
        contractService.downloadTemplate(response);
    }
}