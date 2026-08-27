package com.recruit.manage.service.impl;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.write.style.column.LongestMatchColumnWidthStyleStrategy;
import com.recruit.manage.handler.TemplateHeaderStyleHandler;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.recruit.manage.common.BusinessException;
import com.recruit.manage.common.Result;
import com.recruit.manage.dto.ExcelExportDTO;
import com.recruit.manage.dto.ExcelImportDTO;
import com.recruit.manage.entity.*;
import com.recruit.manage.listener.ExcelImportListener;
import com.recruit.manage.mapper.*;
import com.recruit.manage.service.ExcelService;
import com.recruit.manage.utils.CurrentUserContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Excel导入导出服务实现类
 * 对应API文档模块8，提供招聘数据的批量导入、报表导出、模板管理功能
 * 
 * 核心功能：
 * 1. 批量导入：使用EasyExcel读取Excel，逐行校验，校验通过批量入库
 * 2. 报表导出：明细报表和汇总报表，支持筛选条件，自动行级隔离
 * 3. 模板管理：支持自定义导入导出模板表头配置
 */
@Slf4j
@Service
public class ExcelServiceImpl implements ExcelService {

    private final RecruitDataMapper recruitDataMapper;
    private final JobInfoMapper jobInfoMapper;
    private final ContractInfoMapper contractInfoMapper;
    private final SupplierInfoMapper supplierInfoMapper;
    private final ResourcePoolMapper resourcePoolMapper;
    private final SysUserMapper sysUserMapper;
    private final SysExcelTemplateMapper sysExcelTemplateMapper;

    private static final String ERROR_LOG_DIR = "/tmp/excel_error_logs/";

    public ExcelServiceImpl(RecruitDataMapper recruitDataMapper, JobInfoMapper jobInfoMapper,
                            ContractInfoMapper contractInfoMapper, SupplierInfoMapper supplierInfoMapper,
                            ResourcePoolMapper resourcePoolMapper, SysUserMapper sysUserMapper,
                            SysExcelTemplateMapper sysExcelTemplateMapper) {
        this.recruitDataMapper = recruitDataMapper;
        this.jobInfoMapper = jobInfoMapper;
        this.contractInfoMapper = contractInfoMapper;
        this.supplierInfoMapper = supplierInfoMapper;
        this.resourcePoolMapper = resourcePoolMapper;
        this.sysUserMapper = sysUserMapper;
        this.sysExcelTemplateMapper = sysExcelTemplateMapper;
        
        File dir = new File(ERROR_LOG_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    @Override
    @Transactional
    public Result<Object> batchImport(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择要导入的文件");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || 
            (!originalFilename.endsWith(".xlsx") && !originalFilename.endsWith(".xls"))) {
            throw new BusinessException("仅支持Excel文件格式(.xlsx, .xls)");
        }

        Long userId = CurrentUserContext.getUserId();
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户信息不存在");
        }

        ExcelImportListener listener = new ExcelImportListener(jobInfoMapper, supplierInfoMapper, contractInfoMapper, resourcePoolMapper);

        try {
            EasyExcel.read(file.getInputStream(), ExcelImportDTO.class, listener)
                    .sheet()
                    .doRead();
        } catch (IOException e) {
            log.error("Excel读取失败", e);
            throw new BusinessException("Excel文件读取失败：" + e.getMessage());
        }

        List<ExcelImportDTO> validDataList = listener.getValidDataList();
        List<Map<String, Object>> errorList = listener.getErrorList();

        String errorLogPath = null;
        if (!errorList.isEmpty()) {
            errorLogPath = saveErrorLog(errorList);
        }

        if (!validDataList.isEmpty()) {
            batchSaveData(validDataList, user.getSupplierId(), userId);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("total", listener.getSuccessCount() + listener.getErrorCount());
        result.put("successCount", listener.getSuccessCount());
        result.put("failureCount", listener.getErrorCount());
        result.put("errorLogFileName", errorLogPath);
        if (!errorList.isEmpty()) {
            result.put("failDetails", errorList);
        }

        return Result.success(result);
    }

    /**
     * 批量保存校验通过的数据
     * 
     * @param dataList 校验通过的数据列表
     * @param supplierId 供应商ID
     * @param userId 用户ID
     */
    private void batchSaveData(List<ExcelImportDTO> dataList, Long supplierId, Long userId) {
        List<RecruitData> recruitDataList = new ArrayList<>();
        
        for (ExcelImportDTO dto : dataList) {
            JobInfo job = jobInfoMapper.selectOne(new LambdaQueryWrapper<JobInfo>()
                    .eq(JobInfo::getJobCode, dto.getJobCode().trim()));
            if (job == null) {
                continue;
            }

            SupplierInfo supplier = supplierInfoMapper.selectOne(new LambdaQueryWrapper<SupplierInfo>()
                    .eq(SupplierInfo::getSupplierName, dto.getSupplierName().trim()));
            if (supplier == null) {
                continue;
            }

            Long currentSupplierId = supplier.getSupplierId();
            if (supplierId != null && !supplierId.equals(currentSupplierId)) {
                continue;
            }

            RecruitData data = new RecruitData();
            data.setSupplierId(currentSupplierId);
            data.setJobId(job.getJobId());
            
            if (dto.getContractNo() != null && !dto.getContractNo().trim().isEmpty()) {
                ContractInfo contract = contractInfoMapper.selectOne(new LambdaQueryWrapper<ContractInfo>()
                        .eq(ContractInfo::getContractNo, dto.getContractNo().trim()));
                if (contract != null) {
                    data.setContractId(contract.getContractId());
                    data.setContractNo(contract.getContractNo());
                }
            }
            
            data.setSendCvNum(dto.getSendCvNum() != null ? dto.getSendCvNum() : 0);
            data.setPlanPassNum(dto.getPlanPassNum() != null ? dto.getPlanPassNum() : 0);
            data.setDeptPassNum(dto.getDeptPassNum() != null ? dto.getDeptPassNum() : 0);
            data.setInterviewDay(dto.getInterviewDay() != null ? dto.getInterviewDay() : 0);
            data.setInterviewPassNum(dto.getInterviewPassNum() != null ? dto.getInterviewPassNum() : 0);
            data.setEntryNum(dto.getEntryNum() != null ? dto.getEntryNum() : 0);
            data.setRemark(dto.getRemark());
            data.setResourcePoolCategory(dto.getResourcePoolCategory());
            data.setCreateUser(userId);
            data.setArchiveTag(0);
            data.setCreateTime(LocalDateTime.now());
            data.setUpdateTime(LocalDateTime.now());

            recruitDataList.add(data);
        }

        if (!recruitDataList.isEmpty()) {
            for (RecruitData data : recruitDataList) {
                recruitDataMapper.insert(data);
            }
        }
    }

    /**
     * 保存导入错误日志到文件
     * 
     * @param errorList 错误信息列表
     * @return 错误日志文件路径
     */
    private String saveErrorLog(List<Map<String, Object>> errorList) {
        String fileName = "import_error_" + System.currentTimeMillis() + ".txt";
        String filePath = ERROR_LOG_DIR + fileName;

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("===== Excel导入错误日志 =====\n");
            writer.write("生成时间：" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) + "\n");
            writer.write("错误总数：" + errorList.size() + "\n");
            writer.write("============================\n\n");

            for (Map<String, Object> error : errorList) {
                Integer rowNum = (Integer) error.get("rowNum");
                String reason = (String) error.get("reason");
                
                writer.write("第 " + rowNum + " 行：\n");
                writer.write("  - " + reason + "\n");
                writer.write("\n");
            }
        } catch (IOException e) {
            log.error("保存错误日志失败", e);
            return null;
        }

        return fileName;
    }

    @Override
    public void downloadImportErrorLog(String fileName, HttpServletResponse response) {
        String filePath = ERROR_LOG_DIR + fileName;
        File file = new File(filePath);
        
        if (!file.exists()) {
            throw new BusinessException("错误日志文件不存在");
        }

        try {
            response.setContentType("text/plain");
            response.setCharacterEncoding("UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename=" + 
                    URLEncoder.encode(fileName, "UTF-8"));

            try (InputStream in = new FileInputStream(file);
                 OutputStream out = response.getOutputStream()) {
                byte[] buffer = new byte[1024];
                int len;
                while ((len = in.read(buffer)) != -1) {
                    out.write(buffer, 0, len);
                }
            }
        } catch (IOException e) {
            log.error("下载错误日志失败", e);
            throw new BusinessException("下载错误日志失败");
        }
    }

    @Override
    public void exportDetailReport(Map<String, Object> params, HttpServletResponse response) {
        Long userId = CurrentUserContext.getUserId();
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户信息不存在");
        }

        List<RecruitData> dataList = queryRecruitData(params, user.getSupplierId());

        List<ExcelExportDTO> exportList = convertToExportDTO(dataList);

        try {
            String fileName = "明细报表_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".xlsx";
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename=" + 
                    URLEncoder.encode(fileName, "UTF-8"));

            EasyExcel.write(response.getOutputStream(), ExcelExportDTO.class)
                    .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy())
                    .sheet("明细报表")
                    .doWrite(exportList);
        } catch (IOException e) {
            log.error("导出明细报表失败", e);
            throw new BusinessException("导出明细报表失败");
        }
    }

    @Override
    public void exportSummaryReport(Map<String, Object> params, HttpServletResponse response) {
        Long userId = CurrentUserContext.getUserId();
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户信息不存在");
        }

        List<RecruitData> dataList = queryRecruitData(params, user.getSupplierId());

        List<Map<String, Object>> summaryList = generateSummary(dataList);

        try {
            String fileName = "汇总报表_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".xlsx";
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename=" + 
                    URLEncoder.encode(fileName, "UTF-8"));

            List<String> headers = Arrays.asList("岗位编码", "岗位名称", "资源池", "资源池类型", "供应商", "合同编号",
                    "简历投递量", "企划初筛通过量", "用人复筛通过量", "面试通过人数", "实际入场人数");
            
            EasyExcel.write(response.getOutputStream())
                    .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy())
                    .sheet("汇总报表")
                    .head(Collections.singletonList(headers))
                    .doWrite(summaryList.stream()
                            .map(m -> Arrays.asList(
                                    m.get("jobCode"), m.get("jobName"), m.get("poolName"), m.get("resourcePoolCategory"),
                                    m.get("supplierName"), m.get("contractNo"), m.get("sendCvNum"), m.get("planPassNum"), 
                                    m.get("deptPassNum"), m.get("interviewPassNum"), m.get("entryNum")
                            ))
                            .collect(Collectors.toList()));
        } catch (IOException e) {
            log.error("导出汇总报表失败", e);
            throw new BusinessException("导出汇总报表失败");
        }
    }

    /**
     * 查询招聘数据（应用行级隔离）
     * 
     * @param params 查询参数
     * @param supplierId 供应商ID（为null时查询所有数据，用于管理员）
     * @return 数据列表
     */
    private List<RecruitData> queryRecruitData(Map<String, Object> params, Long supplierId) {
        LambdaQueryWrapper<RecruitData> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecruitData::getArchiveTag, 0);
        if (supplierId != null) {
            wrapper.eq(RecruitData::getSupplierId, supplierId);
        }

        if (params.get("jobCode") != null && !params.get("jobCode").toString().trim().isEmpty()) {
            wrapper.apply("EXISTS (SELECT 1 FROM job_info j WHERE j.job_id = recruit_data.job_id AND j.job_code LIKE '%' + {0} + '%')",
                    params.get("jobCode").toString().trim());
        }
        if (params.get("poolId") != null && !params.get("poolId").toString().trim().isEmpty()) {
            wrapper.apply("EXISTS (SELECT 1 FROM job_info j WHERE j.job_id = recruit_data.job_id AND j.pool_id = {0})",
                    params.get("poolId"));
        }
        if (params.get("isXinchuang") != null && !params.get("isXinchuang").toString().trim().isEmpty()) {
            wrapper.apply("EXISTS (SELECT 1 FROM job_info j WHERE j.job_id = recruit_data.job_id AND j.is_xinchuang = {0})",
                    params.get("isXinchuang"));
        }
        if (params.get("contractId") != null && !params.get("contractId").toString().trim().isEmpty()) {
            wrapper.eq(RecruitData::getContractId, params.get("contractId"));
        }
        if (params.get("contractNo") != null && !params.get("contractNo").toString().trim().isEmpty()) {
            wrapper.like(RecruitData::getContractNo, params.get("contractNo").toString().trim());
        }
        if (params.get("resourcePoolCategory") != null && !params.get("resourcePoolCategory").toString().trim().isEmpty()) {
            wrapper.like(RecruitData::getResourcePoolCategory, params.get("resourcePoolCategory").toString().trim());
        }
        if (params.get("supplierName") != null && !params.get("supplierName").toString().trim().isEmpty()) {
            wrapper.apply("EXISTS (SELECT 1 FROM supplier_info s WHERE s.supplier_id = recruit_data.supplier_id AND s.supplier_name LIKE '%' + {0} + '%')",
                    params.get("supplierName").toString().trim());
        }
        if (params.get("startDate") != null) {
            wrapper.ge(RecruitData::getCreateTime, params.get("startDate"));
        }
        if (params.get("endDate") != null) {
            wrapper.le(RecruitData::getCreateTime, params.get("endDate"));
        }

        return recruitDataMapper.selectList(wrapper);
    }

    /**
     * 转换为导出DTO
     * 
     * @param dataList 招聘数据列表
     * @return 导出DTO列表
     */
    private List<ExcelExportDTO> convertToExportDTO(List<RecruitData> dataList) {
        List<ExcelExportDTO> result = new ArrayList<>();
        int rowNum = 1;

        for (RecruitData data : dataList) {
            ExcelExportDTO dto = new ExcelExportDTO();
            dto.setRowNum(rowNum++);

            JobInfo job = jobInfoMapper.selectById(data.getJobId());
            if (job != null) {
                dto.setJobCode(job.getJobCode());
                dto.setJobName(job.getJobCode());
                dto.setIsXinchuang(job.getIsXinchuang() == 1 ? "是" : "否");
                
                ResourcePool pool = resourcePoolMapper.selectById(job.getPoolId());
                if (pool != null) {
                    dto.setPoolName(pool.getPoolName());
                }
            }

            SupplierInfo supplier = supplierInfoMapper.selectById(data.getSupplierId());
            if (supplier != null) {
                dto.setSupplierName(supplier.getSupplierName());
            }

            if (data.getContractId() != null) {
                ContractInfo contract = contractInfoMapper.selectById(data.getContractId());
                if (contract != null) {
                    dto.setContractNo(contract.getContractNo());
                }
            }

            dto.setSendCvNum(data.getSendCvNum());
            dto.setPlanPassNum(data.getPlanPassNum());
            dto.setDeptPassNum(data.getDeptPassNum());
            dto.setInterviewDay(data.getInterviewDay());
            dto.setInterviewPassNum(data.getInterviewPassNum());
            dto.setEntryNum(data.getEntryNum());
            dto.setRemark(data.getRemark());
            dto.setResourcePoolCategory(data.getResourcePoolCategory());
            dto.setCreateTime(data.getCreateTime() != null ? 
                    data.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : null);

            result.add(dto);
        }

        return result;
    }

    /**
     * 生成汇总数据
     * 
     * @param dataList 招聘数据列表
     * @return 汇总数据列表
     */
    private List<Map<String, Object>> generateSummary(List<RecruitData> dataList) {
        Map<String, Map<String, Object>> summaryMap = new LinkedHashMap<>();

        for (RecruitData data : dataList) {
            JobInfo job = jobInfoMapper.selectById(data.getJobId());
            if (job == null) continue;

            String key = job.getJobCode() + "_" + data.getSupplierId();
            Map<String, Object> summary = summaryMap.computeIfAbsent(key, k -> {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("jobCode", job.getJobCode());
                m.put("jobName", job.getJobCode());
                
                ResourcePool pool = resourcePoolMapper.selectById(job.getPoolId());
                m.put("poolName", pool != null ? pool.getPoolName() : "");
                m.put("resourcePoolCategory", data.getResourcePoolCategory() != null ? data.getResourcePoolCategory() : "");
                
                SupplierInfo supplier = supplierInfoMapper.selectById(data.getSupplierId());
                m.put("supplierName", supplier != null ? supplier.getSupplierName() : "");
                
                String contractNo = data.getContractNo();
                if (contractNo == null && data.getContractId() != null) {
                    ContractInfo contract = contractInfoMapper.selectById(data.getContractId());
                    if (contract != null) {
                        contractNo = contract.getContractNo();
                    }
                }
                m.put("contractNo", contractNo != null ? contractNo : "");
                
                m.put("sendCvNum", 0);
                m.put("planPassNum", 0);
                m.put("deptPassNum", 0);
                m.put("interviewPassNum", 0);
                m.put("entryNum", 0);
                return m;
            });

            summary.put("sendCvNum", (Integer) summary.get("sendCvNum") + (data.getSendCvNum() != null ? data.getSendCvNum() : 0));
            summary.put("planPassNum", (Integer) summary.get("planPassNum") + (data.getPlanPassNum() != null ? data.getPlanPassNum() : 0));
            summary.put("deptPassNum", (Integer) summary.get("deptPassNum") + (data.getDeptPassNum() != null ? data.getDeptPassNum() : 0));
            summary.put("interviewPassNum", (Integer) summary.get("interviewPassNum") + (data.getInterviewPassNum() != null ? data.getInterviewPassNum() : 0));
            summary.put("entryNum", (Integer) summary.get("entryNum") + (data.getEntryNum() != null ? data.getEntryNum() : 0));
        }

        return new ArrayList<>(summaryMap.values());
    }

    @Override
    public void downloadImportTemplate(HttpServletResponse response) {
        log.info("开始下载导入模板");
        try {
            List<String> headers = Arrays.asList("供应商", "合同编号", "岗位编码", "资源池类型", "简历投递量", "企划初筛通过", "用人复筛通过",
                    "平均耗时(天)", "面试通过人数", "实际入场人数", "说明");

            List<List<String>> templateData = new ArrayList<>();
            templateData.add(Arrays.asList("深圳市法本信息技术股份有限公司", "CBIT-2024-1-ZC-JC-01086", "TEST-2026002", "", "10", "8", "5",
                    "3", "3", "2", "示例数据，请删除此行后填写真实数据"));

            log.info("准备写入Excel文件，headers: {}, dataSize: {}", headers.size(), templateData.size());
            
            TemplateHeaderStyleHandler.writeTemplate(response, headers, templateData);
                    
            log.info("导入模板下载成功");
        } catch (Exception e) {
            log.error("下载导入模板失败", e);
            throw new BusinessException("下载导入模板失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<Object> saveTemplate(Integer templateType, String templateName, String headerJson) {
        if (templateType == null || templateName == null || headerJson == null) {
            throw new BusinessException("模板类型、名称和表头配置不能为空");
        }

        SysExcelTemplate template = new SysExcelTemplate();
        template.setTemplateType(templateType);
        template.setTemplateName(templateName);
        template.setHeaderJson(headerJson);
        template.setCreateTime(LocalDateTime.now());
        template.setUpdateTime(LocalDateTime.now());

        sysExcelTemplateMapper.insert(template);

        return Result.success("模板保存成功");
    }

    @Override
    public Result<Object> getTemplateList() {
        List<SysExcelTemplate> list = sysExcelTemplateMapper.selectList(new LambdaQueryWrapper<>());
        return Result.success(list, (long) list.size());
    }

    @Override
    public Result<Object> getTemplateById(Long templateId) {
        SysExcelTemplate template = sysExcelTemplateMapper.selectById(templateId);
        if (template == null) {
            throw new BusinessException("模板不存在");
        }
        return Result.success(template);
    }

    @Override
    @Transactional
    public Result<Object> deleteTemplate(Long templateId) {
        SysExcelTemplate template = sysExcelTemplateMapper.selectById(templateId);
        if (template == null) {
            throw new BusinessException("模板不存在");
        }

        sysExcelTemplateMapper.deleteById(templateId);
        return Result.success("模板删除成功");
    }
}