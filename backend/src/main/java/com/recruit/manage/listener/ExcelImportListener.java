package com.recruit.manage.listener;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.recruit.manage.dto.ExcelImportDTO;
import com.recruit.manage.entity.ContractInfo;
import com.recruit.manage.entity.JobInfo;
import com.recruit.manage.entity.ResourcePool;
import com.recruit.manage.entity.SupplierInfo;
import com.recruit.manage.mapper.ContractInfoMapper;
import com.recruit.manage.mapper.JobInfoMapper;
import com.recruit.manage.mapper.ResourcePoolMapper;
import com.recruit.manage.mapper.SupplierInfoMapper;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public class ExcelImportListener extends AnalysisEventListener<ExcelImportDTO> {

    private final JobInfoMapper jobInfoMapper;
    private final SupplierInfoMapper supplierInfoMapper;
    private final ContractInfoMapper contractInfoMapper;
    private final ResourcePoolMapper resourcePoolMapper;

    private final List<ExcelImportDTO> validDataList = new ArrayList<>();
    private final List<Map<String, Object>> errorList = new ArrayList<>();

    private int successCount = 0;
    private int errorCount = 0;

    public ExcelImportListener(JobInfoMapper jobInfoMapper, SupplierInfoMapper supplierInfoMapper, 
                               ContractInfoMapper contractInfoMapper, ResourcePoolMapper resourcePoolMapper) {
        this.jobInfoMapper = jobInfoMapper;
        this.supplierInfoMapper = supplierInfoMapper;
        this.contractInfoMapper = contractInfoMapper;
        this.resourcePoolMapper = resourcePoolMapper;
    }

    @Override
    public void invoke(ExcelImportDTO data, AnalysisContext context) {
        int rowNum = context.readRowHolder().getRowIndex() + 1;
        data.setRowNum(rowNum);

        if (isHeaderRow(rowNum)) {
            log.info("跳过表头行: 第{}行", rowNum);
            return;
        }

        if (isExampleRow(data)) {
            log.info("跳过示例行: 第{}行", rowNum);
            return;
        }

        if (isEmptyRow(data)) {
            log.info("跳过空行: 第{}行", rowNum);
            return;
        }

        List<String> errors = validateRow(data);

        if (errors.isEmpty()) {
            validDataList.add(data);
            successCount++;
        } else {
            Map<String, Object> error = new ConcurrentHashMap<>();
            error.put("rowNum", rowNum);
            error.put("reason", String.join("；", errors));
            errorList.add(error);
            errorCount++;
        }
    }

    private boolean isHeaderRow(int rowNum) {
        return rowNum == 1;
    }

    private boolean isExampleRow(ExcelImportDTO data) {
        if (data.getRemark() != null && data.getRemark().contains("示例")) {
            return true;
        }
        if (data.getSupplierName() != null && data.getSupplierName().contains("示例")) {
            return true;
        }
        if (data.getJobCode() != null && data.getJobCode().contains("TEST")) {
            return true;
        }
        return false;
    }

    private boolean isEmptyRow(ExcelImportDTO data) {
        return (data.getSupplierName() == null || data.getSupplierName().trim().isEmpty())
                && (data.getContractNo() == null || data.getContractNo().trim().isEmpty())
                && (data.getJobCode() == null || data.getJobCode().trim().isEmpty())
                && (data.getSendCvNumStr() == null || data.getSendCvNumStr().trim().isEmpty())
                && (data.getPlanPassNumStr() == null || data.getPlanPassNumStr().trim().isEmpty())
                && (data.getDeptPassNumStr() == null || data.getDeptPassNumStr().trim().isEmpty())
                && (data.getInterviewDayStr() == null || data.getInterviewDayStr().trim().isEmpty())
                && (data.getInterviewPassNumStr() == null || data.getInterviewPassNumStr().trim().isEmpty())
                && (data.getEntryNumStr() == null || data.getEntryNumStr().trim().isEmpty())
                && (data.getResourcePoolCategory() == null || data.getResourcePoolCategory().trim().isEmpty())
                && (data.getRemark() == null || data.getRemark().trim().isEmpty());
    }

    private List<String> validateRow(ExcelImportDTO data) {
        List<String> errors = new ArrayList<>();

        if (data.getSupplierName() == null || data.getSupplierName().trim().isEmpty()) {
            errors.add("第A列(供应商)：不能为空");
        } else {
            SupplierInfo supplier = supplierInfoMapper.selectOne(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SupplierInfo>()
                    .eq(SupplierInfo::getSupplierName, data.getSupplierName().trim()));
            if (supplier == null) {
                errors.add("第A列(供应商)：不存在该供应商: " + data.getSupplierName());
            } else {
                data.setSupplierName(supplier.getSupplierName());
            }
        }

        if (data.getContractNo() != null && !data.getContractNo().trim().isEmpty()) {
            ContractInfo contract = contractInfoMapper.selectOne(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<ContractInfo>()
                    .eq(ContractInfo::getContractNo, data.getContractNo().trim()));
            if (contract == null) {
                errors.add("第B列(合同编号)：不存在该合同编号: " + data.getContractNo());
            }
        }

        if (data.getResourcePoolCategory() != null && !data.getResourcePoolCategory().trim().isEmpty()) {
            ResourcePool pool = resourcePoolMapper.selectOne(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<ResourcePool>()
                    .eq(ResourcePool::getPoolName, data.getResourcePoolCategory().trim()));
            if (pool == null) {
                errors.add("第D列(资源池类型)：不存在该资源池类型: " + data.getResourcePoolCategory());
            } else {
                data.setResourcePoolCategory(pool.getPoolName());
            }
        }

        if (data.getJobCode() == null || data.getJobCode().trim().isEmpty()) {
            errors.add("第C列(岗位编码)：不能为空");
        } else {
            JobInfo job = jobInfoMapper.selectOne(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<JobInfo>()
                    .eq(JobInfo::getJobCode, data.getJobCode().trim()));
            if (job == null) {
                errors.add("第C列(岗位编码)：不存在该岗位编码: " + data.getJobCode());
            }
        }

        if (data.getSendCvNumStr() == null || data.getSendCvNumStr().trim().isEmpty()) {
            errors.add("第E列(简历投递量)：不能为空");
        } else {
            Integer parsed = parseInteger(data.getSendCvNumStr().trim(), "第E列(简历投递量)");
            if (parsed == null) {
                errors.add("第E列(简历投递量)：必须输入数字，当前值: " + data.getSendCvNumStr());
            } else if (parsed < 0) {
                errors.add("第E列(简历投递量)：不能为负数");
            } else {
                data.setSendCvNum(parsed);
            }
        }

        if (data.getPlanPassNumStr() != null && !data.getPlanPassNumStr().trim().isEmpty()) {
            Integer parsed = parseInteger(data.getPlanPassNumStr().trim(), "第F列(企划初筛通过)");
            if (parsed == null) {
                errors.add("第F列(企划初筛通过)：必须输入数字，当前值: " + data.getPlanPassNumStr());
            } else if (parsed < 0) {
                errors.add("第F列(企划初筛通过)：不能为负数");
            } else {
                data.setPlanPassNum(parsed);
            }
        }

        if (data.getDeptPassNumStr() != null && !data.getDeptPassNumStr().trim().isEmpty()) {
            Integer parsed = parseInteger(data.getDeptPassNumStr().trim(), "第G列(用人复筛通过)");
            if (parsed == null) {
                errors.add("第G列(用人复筛通过)：必须输入数字，当前值: " + data.getDeptPassNumStr());
            } else if (parsed < 0) {
                errors.add("第G列(用人复筛通过)：不能为负数");
            } else {
                data.setDeptPassNum(parsed);
            }
        }

        if (data.getInterviewDayStr() != null && !data.getInterviewDayStr().trim().isEmpty()) {
            Integer parsed = parseInteger(data.getInterviewDayStr().trim(), "第H列(平均耗时(天))");
            if (parsed == null) {
                errors.add("第H列(平均耗时(天))：必须输入数字，当前值: " + data.getInterviewDayStr());
            } else if (parsed < 0) {
                errors.add("第H列(平均耗时(天))：不能为负数");
            } else {
                data.setInterviewDay(parsed);
            }
        }

        if (data.getInterviewPassNumStr() != null && !data.getInterviewPassNumStr().trim().isEmpty()) {
            Integer parsed = parseInteger(data.getInterviewPassNumStr().trim(), "第I列(面试通过人数)");
            if (parsed == null) {
                errors.add("第I列(面试通过人数)：必须输入数字，当前值: " + data.getInterviewPassNumStr());
            } else if (parsed < 0) {
                errors.add("第I列(面试通过人数)：不能为负数");
            } else {
                data.setInterviewPassNum(parsed);
            }
        }

        if (data.getEntryNumStr() != null && !data.getEntryNumStr().trim().isEmpty()) {
            Integer parsed = parseInteger(data.getEntryNumStr().trim(), "第J列(实际入场人数)");
            if (parsed == null) {
                errors.add("第J列(实际入场人数)：必须输入数字，当前值: " + data.getEntryNumStr());
            } else if (parsed < 0) {
                errors.add("第J列(实际入场人数)：不能为负数");
            } else {
                data.setEntryNum(parsed);
            }
        }

        if (!errors.isEmpty()) {
            return errors;
        }

        int sendCv = data.getSendCvNum() != null ? data.getSendCvNum() : 0;
        int planPass = data.getPlanPassNum() != null ? data.getPlanPassNum() : 0;
        int deptPass = data.getDeptPassNum() != null ? data.getDeptPassNum() : 0;
        int interviewPass = data.getInterviewPassNum() != null ? data.getInterviewPassNum() : 0;
        int entry = data.getEntryNum() != null ? data.getEntryNum() : 0;

        if (planPass > sendCv) {
            errors.add("企划初筛通过量(" + planPass + ")不能大于简历投递量(" + sendCv + ")");
        }
        if (deptPass > planPass) {
            errors.add("用人复筛通过量(" + deptPass + ")不能大于企划初筛通过量(" + planPass + ")");
        }
        if (interviewPass > deptPass) {
            errors.add("面试通过人数(" + interviewPass + ")不能大于用人复筛通过量(" + deptPass + ")");
        }
        if (entry > interviewPass) {
            errors.add("实际入场人数(" + entry + ")不能大于面试通过人数(" + interviewPass + ")");
        }

        return errors;
    }

    private Integer parseInteger(String value, String fieldName) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        log.info("Excel导入完成，总行数: {}, 成功: {}, 失败: {}",
                successCount + errorCount, successCount, errorCount);
    }

    @Override
    public void invokeHeadMap(Map<Integer, String> headMap, AnalysisContext context) {
        log.info("读取Excel表头: {}", headMap);
    }

    public List<ExcelImportDTO> getValidDataList() {
        return validDataList;
    }

    public List<Map<String, Object>> getErrorList() {
        return errorList;
    }

    public int getSuccessCount() {
        return successCount;
    }

    public int getErrorCount() {
        return errorCount;
    }
}