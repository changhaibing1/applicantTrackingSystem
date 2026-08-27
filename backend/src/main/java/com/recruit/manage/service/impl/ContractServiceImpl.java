package com.recruit.manage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.recruit.manage.common.BusinessException;
import com.recruit.manage.common.Result;
import lombok.extern.slf4j.Slf4j;
import com.recruit.manage.entity.ContractInfo;
import com.recruit.manage.entity.ResourcePool;
import com.recruit.manage.entity.SupplierInfo;
import com.recruit.manage.entity.SysOperLog;
import com.recruit.manage.entity.SysUser;
import com.recruit.manage.mapper.ContractInfoMapper;
import com.recruit.manage.mapper.ResourcePoolMapper;
import com.recruit.manage.mapper.SupplierInfoMapper;
import com.recruit.manage.mapper.SysUserMapper;
import com.recruit.manage.service.ContractService;
import com.recruit.manage.service.SysOperLogService;
import com.recruit.manage.utils.CurrentUserContext;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 供应商合同管理服务实现类
 * 对应API文档模块4，提供供应商合同的新增和查询功能
 * 
 * 权限控制：
 * - 仅供应商可操作合同管理模块
 * - 合同仅可新增，不可修改删除
 * - 合同列表仅返回当前登录供应商的合同
 * 
 * 设计说明：
 * - 合同编号存储在contract_info表，非岗位属性
 * - 新增合同时自动关联当前供应商ID
 * - 填报数据时通过contract_id关联合同
 */
@Slf4j
@Service
public class ContractServiceImpl implements ContractService {

    private final ContractInfoMapper contractInfoMapper;
    private final SysUserMapper sysUserMapper;
    private final ResourcePoolMapper resourcePoolMapper;
    private final SupplierInfoMapper supplierInfoMapper;

    @Resource
    private SysOperLogService sysOperLogService;

    public ContractServiceImpl(ContractInfoMapper contractInfoMapper, SysUserMapper sysUserMapper, 
                               ResourcePoolMapper resourcePoolMapper, SupplierInfoMapper supplierInfoMapper) {
        this.contractInfoMapper = contractInfoMapper;
        this.sysUserMapper = sysUserMapper;
        this.supplierInfoMapper = supplierInfoMapper;
        this.resourcePoolMapper = resourcePoolMapper;
    }

    /**
     * 新增合同
     * 
     * 供应商新增合同接口，录入合同编号，自动关联当前供应商ID
     * 合同编号在同一供应商下必须唯一
     * 
     * @param contract 合同信息（必须包含contractNo字段）
     * @return 操作结果
     */
    @Override
    @Transactional
    public Result<Object> add(ContractInfo contract) {
        Long userId = CurrentUserContext.getUserId();
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户信息不存在");
        }

        if (contract.getContractNo() == null || contract.getContractNo().trim().isEmpty()) {
            throw new BusinessException("合同编号不能为空");
        }

        if (contract.getContractName() == null || contract.getContractName().trim().isEmpty()) {
            throw new BusinessException("合同名称不能为空");
        }

        if (contract.getResourcePoolCategory() != null && !contract.getResourcePoolCategory().trim().isEmpty()) {
            validateResourcePoolCategory(contract.getResourcePoolCategory().trim());
        }

        Long supplierId;
        if (CurrentUserContext.isAdmin()) {
            if (contract.getSupplierId() == null) {
                throw new BusinessException("管理员新增合同需指定供应商ID");
            }
            supplierId = contract.getSupplierId();
        } else {
            if (user.getSupplierId() == null) {
                throw new BusinessException("供应商信息不存在");
            }
            supplierId = user.getSupplierId();
        }

        if (contractInfoMapper.selectOne(new LambdaQueryWrapper<ContractInfo>()
                .eq(ContractInfo::getSupplierId, supplierId)
                .eq(ContractInfo::getContractNo, contract.getContractNo().trim())) != null) {
            throw new BusinessException("合同编号已存在");
        }

        contract.setSupplierId(supplierId);
        contract.setContractNo(contract.getContractNo().trim());
        contract.setContractName(contract.getContractName().trim());
        if (contract.getResourcePoolCategory() != null) {
            contract.setResourcePoolCategory(contract.getResourcePoolCategory().trim());
        }

        SupplierInfo supplier = supplierInfoMapper.selectById(supplierId);
        if (supplier != null && supplier.getUsci() != null) {
            contract.setUsci(supplier.getUsci());
        }

        contract.setCreateTime(LocalDateTime.now());
        contractInfoMapper.insert(contract);

        saveOperLog("新增合同：" + contract.getContractNo() + " - " + contract.getContractName());

        return Result.success();
    }

    /**
     * 查询合同列表
     * 
     * 仅返回当前登录供应商的合同，不返回其他供应商的合同
     * 通过行级数据隔离确保数据安全
     * - 供应商账号：仅查询归属当前登录供应商自身的合同数据
     * - 后台管理员账号：不做过滤，展示全部合同编号
     * 
     * @param contractNo 合同编号（模糊查询）
     * @return 当前供应商的合同列表
     */
    @Override
    public Result<Object> list(String contractNo, String contractName, String resourcePoolCategory, Integer pageNum, Integer pageSize) {
        try {
            Long userId = CurrentUserContext.getUserId();
            if (userId == null) {
                throw new BusinessException("用户未登录");
            }
            SysUser user = sysUserMapper.selectById(userId);
            if (user == null) {
                throw new BusinessException("用户信息不存在");
            }

            Long supplierId = null;
            if (!CurrentUserContext.isAdmin()) {
                supplierId = user.getSupplierId();
                if (supplierId == null) {
                    log.warn("供应商用户[userId={}]无关联供应商，返回空合同列表", userId);
                    Map<String, Object> emptyResult = new HashMap<>();
                    emptyResult.put("data", new ArrayList<>());
                    emptyResult.put("total", 0);
                    emptyResult.put("pageNum", pageNum);
                    emptyResult.put("pageSize", pageSize);
                    return Result.success(emptyResult);
                }
            }

            List<?> contracts = contractInfoMapper.selectListWithSupplierName(supplierId, contractNo, contractName, resourcePoolCategory);
            
            int total = contracts.size();
            int start = (pageNum - 1) * pageSize;
            int end = Math.min(start + pageSize, total);
            
            List<?> pageList;
            if (start >= total) {
                pageList = new ArrayList<>();
            } else {
                pageList = new ArrayList<>(contracts.subList(start, end));
            }

            Map<String, Object> result = new HashMap<>();
            result.put("data", pageList);
            result.put("total", total);
            result.put("pageNum", pageNum);
            result.put("pageSize", pageSize);

            return Result.success(result);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("查询合同列表失败", e);
            throw new BusinessException("查询合同列表失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<Object> update(ContractInfo contract) {
        if (!CurrentUserContext.isAdmin()) {
            throw new BusinessException("无权限操作");
        }

        if (contract.getContractId() == null) {
            throw new BusinessException("合同ID不能为空");
        }

        ContractInfo existing = contractInfoMapper.selectById(contract.getContractId());
        if (existing == null) {
            throw new BusinessException("合同不存在");
        }

        if (contract.getContractName() != null && !contract.getContractName().trim().isEmpty()) {
            existing.setContractName(contract.getContractName().trim());
        } else if (contract.getContractName() != null && contract.getContractName().trim().isEmpty()) {
            throw new BusinessException("合同名称不能为空");
        }

        if (contract.getResourcePoolCategory() != null) {
            if (!contract.getResourcePoolCategory().trim().isEmpty()) {
                validateResourcePoolCategory(contract.getResourcePoolCategory().trim());
                existing.setResourcePoolCategory(contract.getResourcePoolCategory().trim());
            } else {
                existing.setResourcePoolCategory(null);
            }
        }

        if (contract.getContractNo() != null && !contract.getContractNo().trim().isEmpty()) {
            existing.setContractNo(contract.getContractNo().trim());
        }

        contractInfoMapper.updateById(existing);

        saveOperLog("修改合同：" + existing.getContractNo() + " - " + existing.getContractName());

        return Result.success();
    }

    @Override
    public Result<Object> getById(Long contractId) {
        ContractInfo contract = contractInfoMapper.selectById(contractId);
        if (contract == null) {
            throw new BusinessException("合同不存在");
        }
        return Result.success(contract);
    }

    private void validateResourcePoolCategory(String category) {
        List<ResourcePool> poolList = resourcePoolMapper.selectList(null);
        Set<String> poolNames = new HashSet<>();
        for (ResourcePool pool : poolList) {
            if (pool.getPoolName() != null) {
                poolNames.add(pool.getPoolName());
            }
        }
        if (!poolNames.contains(category)) {
            throw new BusinessException("资源池类别" + category + "不存在");
        }
    }

    @Override
    @Transactional
    public Result<Object> delete(Long contractId) {
        if (!CurrentUserContext.isAdmin()) {
            throw new BusinessException("无权限操作");
        }

        ContractInfo contract = contractInfoMapper.selectById(contractId);
        if (contract == null) {
            throw new BusinessException("合同不存在");
        }

        contractInfoMapper.deleteById(contractId);

        saveOperLog("删除合同：" + contract.getContractNo() + " - " + contract.getContractName());

        return Result.success();
    }

    @Override
    @Transactional
    public Result<Object> batchImport(MultipartFile file) {
        if (!CurrentUserContext.isAdmin()) {
            throw new BusinessException("无权限操作");
        }

        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择导入文件");
        }

        String fileName = file.getOriginalFilename();
        if (fileName == null || (!fileName.endsWith(".xlsx") && !fileName.endsWith(".xls"))) {
            throw new BusinessException("仅支持Excel文件导入");
        }

        int successCount = 0;
        int failCount = 0;
        List<Map<String, Object>> failDetails = new ArrayList<>();

        try (InputStream inputStream = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(inputStream)) {

            Sheet sheet = workbook.getSheetAt(0);
            int lastRowNum = sheet.getLastRowNum();

            Set<String> existingCodes = new HashSet<>();
            List<ContractInfo> existingContracts = contractInfoMapper.selectList(null);
            for (ContractInfo contract : existingContracts) {
                if (contract.getContractNo() != null) {
                    existingCodes.add(contract.getContractNo());
                }
            }

            Set<String> poolNames = new HashSet<>();
            List<ResourcePool> poolList = resourcePoolMapper.selectList(null);
            for (ResourcePool pool : poolList) {
                if (pool.getPoolName() != null) {
                    poolNames.add(pool.getPoolName());
                }
            }

            Map<String, Long> supplierNameMap = new HashMap<>();
            List<SupplierInfo> supplierList = supplierInfoMapper.selectList(null);
            for (SupplierInfo supplier : supplierList) {
                if (supplier.getSupplierName() != null && supplier.getSupplierId() != null) {
                    supplierNameMap.put(supplier.getSupplierName(), supplier.getSupplierId());
                }
            }

            for (int i = 1; i <= lastRowNum; i++) {
                Row row = sheet.getRow(i);
                if (row == null || isEmptyRow(row)) {
                    continue;
                }

                try {
                    String contractNo = getCellStringValue(row.getCell(0));
                    String contractName = getCellStringValue(row.getCell(1));
                    String resourcePoolCategory = getCellStringValue(row.getCell(2));
                    String supplierName = getCellStringValue(row.getCell(3));

                    List<String> errors = new ArrayList<>();

                    if (contractNo == null || contractNo.trim().isEmpty()) {
                        errors.add("合同编号不能为空");
                    } else if (existingCodes.contains(contractNo.trim())) {
                        errors.add("合同编号" + contractNo + "已存在");
                    }

                    if (contractName == null || contractName.trim().isEmpty()) {
                        errors.add("合同名称不能为空");
                    }

                    if (resourcePoolCategory != null && !resourcePoolCategory.trim().isEmpty()) {
                        if (!poolNames.contains(resourcePoolCategory.trim())) {
                            errors.add("资源池类别" + resourcePoolCategory + "不存在");
                        }
                    }

                    Long currentSupplierId = null;
                    if (supplierName != null && !supplierName.trim().isEmpty()) {
                        currentSupplierId = supplierNameMap.get(supplierName.trim());
                        if (currentSupplierId == null) {
                            errors.add("供应商" + supplierName + "不存在");
                        }
                    }

                    if (currentSupplierId == null) {
                        errors.add("供应商不能为空");
                    }

                    if (!errors.isEmpty()) {
                        failCount++;
                        Map<String, Object> detail = new HashMap<>();
                        detail.put("rowNum", i + 1);
                        detail.put("reason", String.join("；", errors));
                        failDetails.add(detail);
                        continue;
                    }

                    existingCodes.add(contractNo.trim());

                    ContractInfo contract = new ContractInfo();
                    contract.setContractNo(contractNo.trim());
                    contract.setContractName(contractName.trim());
                    if (resourcePoolCategory != null && !resourcePoolCategory.trim().isEmpty()) {
                        contract.setResourcePoolCategory(resourcePoolCategory.trim());
                    }
                    contract.setSupplierId(currentSupplierId);
                    contract.setCreateTime(LocalDateTime.now());
                    contractInfoMapper.insert(contract);

                    successCount++;
                } catch (Exception e) {
                    failCount++;
                    Map<String, Object> detail = new HashMap<>();
                    detail.put("rowNum", i + 1);
                    detail.put("reason", e.getMessage());
                    failDetails.add(detail);
                }
            }

        } catch (Exception e) {
            throw new BusinessException("导入失败：" + e.getMessage());
        }

        saveOperLog("批量导入合同：成功" + successCount + "条，失败" + failCount + "条");

        Map<String, Object> result = new HashMap<>();
        result.put("successCount", successCount);
        result.put("failCount", failCount);
        if (failCount > 0) {
            result.put("failDetails", failDetails);
        }

        return Result.success(result);
    }

    @Override
    public void downloadTemplate(HttpServletResponse response) {
        if (!CurrentUserContext.isAdmin()) {
            throw new BusinessException("无权限操作");
        }

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("合同导入模板");

            Row headerRow = sheet.createRow(0);
            String[] headers = {"合同编号", "合同名称", "资源池类别", "供应商"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
            }

            List<ResourcePool> poolList = resourcePoolMapper.selectList(null);
            String poolNames = poolList.stream()
                    .map(ResourcePool::getPoolName)
                    .reduce((a, b) -> a + "、" + b)
                    .orElse("");

            Row exampleRow = sheet.createRow(1);
            exampleRow.createCell(0).setCellValue("HT-2026001");
            exampleRow.createCell(1).setCellValue("技术服务合同");
            exampleRow.createCell(2).setCellValue("安全服务类");
            exampleRow.createCell(3).setCellValue("示例供应商");

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            String fileName = java.net.URLEncoder.encode("合同导入模板.xlsx", "UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename=" + fileName);
            workbook.write(response.getOutputStream());
            response.getOutputStream().flush();

        } catch (Exception e) {
            throw new BusinessException("生成模板失败：" + e.getMessage());
        }
    }

    private boolean isEmptyRow(Row row) {
        for (int i = 0; i < 4; i++) {
            Cell cell = row.getCell(i);
            if (cell != null && cell.getCellType() != CellType.BLANK) {
                String value = getCellStringValue(cell);
                if (value != null && !value.isEmpty()) {
                    return false;
                }
            }
        }
        return true;
    }

    private String getCellStringValue(Cell cell) {
        if (cell == null) {
            return null;
        }
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                double value = cell.getNumericCellValue();
                if (value == Math.floor(value)) {
                    return String.valueOf((long) value);
                }
                return String.valueOf(value);
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                try {
                    return cell.getStringCellValue().trim();
                } catch (Exception e) {
                    return String.valueOf(cell.getNumericCellValue());
                }
            default:
                return null;
        }
    }

    /**
     * 保存操作日志
     * 
     * @param operContent 操作内容
     */
    private void saveOperLog(String operContent) {
        try {
            SysOperLog log = new SysOperLog();
            log.setOperUserId(CurrentUserContext.getUserId());
            log.setOperUsername(CurrentUserContext.getUsername());
            log.setOperType("操作");
            log.setOperContent(operContent);
            log.setArchiveTag(0);
            sysOperLogService.save(log);
        } catch (Exception e) {
            // 日志记录失败不影响主业务
        }
    }
}