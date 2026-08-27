package com.recruit.manage;

import com.recruit.manage.common.Result;
import com.recruit.manage.entity.*;
import com.recruit.manage.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@SpringBootTest
public class EntityMappingTest {

    @Resource
    private SysRoleService sysRoleService;

    @Resource
    private SysUserService sysUserService;

    @Resource
    private SysUserRoleService sysUserRoleService;

    @Resource
    private SysMenuService sysMenuService;

    @Resource
    private SupplierInfoService supplierInfoService;

    @Resource
    private SupplierRegisterService supplierRegisterService;

    @Resource
    private ResourcePoolService resourcePoolService;

    @Resource
    private JobInfoService jobInfoService;

    @Resource
    private ContractInfoService contractInfoService;

    @Resource
    private RecruitDraftService recruitDraftService;

    @Resource
    private RecruitDataService recruitDataService;

    @Resource
    private SysWarnMsgService sysWarnMsgService;

    @Resource
    private SysOperLogService sysOperLogService;

    @Resource
    private SysExcelTemplateService sysExcelTemplateService;

    @Resource
    private SysConfigService sysConfigService;

    @Resource
    private ArchiveRecruitDataService archiveRecruitDataService;

    @Resource
    private ArchiveOperLogService archiveOperLogService;

    @Test
    public void testSysRoleMapping() {
        List<SysRole> roles = sysRoleService.list();
        assert roles != null && roles.size() >= 3;
        SysRole role = roles.get(0);
        assert role.getRoleId() != null;
        assert role.getRoleName() != null;
        assert role.getRoleCode() != null;
        System.out.println("✓ SysRole 映射测试通过，查询到 " + roles.size() + " 条记录");
    }

    @Test
    public void testSysUserMapping() {
        List<SysUser> users = sysUserService.list();
        assert users != null && users.size() >= 1;
        SysUser user = users.get(0);
        assert user.getUserId() != null;
        assert user.getUsername() != null;
        assert user.getPassword() != null;
        System.out.println("✓ SysUser 映射测试通过，查询到 " + users.size() + " 条记录");
    }

    @Test
    public void testSysUserRoleMapping() {
        List<SysUserRole> userRoles = sysUserRoleService.list();
        assert userRoles != null && userRoles.size() >= 1;
        SysUserRole ur = userRoles.get(0);
        assert ur.getId() != null;
        assert ur.getUserId() != null;
        assert ur.getRoleId() != null;
        System.out.println("✓ SysUserRole 映射测试通过，查询到 " + userRoles.size() + " 条记录");
    }

    @Test
    public void testSysMenuMapping() {
        List<SysMenu> menus = sysMenuService.list();
        assert menus != null && menus.size() > 0;
        SysMenu menu = menus.get(0);
        assert menu.getMenuId() != null;
        assert menu.getMenuName() != null;
        System.out.println("✓ SysMenu 映射测试通过，查询到 " + menus.size() + " 条记录");
    }

    @Test
    public void testSupplierInfoCRUD() {
        SupplierInfo supplier = new SupplierInfo();
        supplier.setSupplierName("测试供应商");
        supplier.setContactName("测试联系人");
        supplier.setContactPhone("13900139000");
        supplier.setAuditStatus(1);
        supplier.setStatus(1);

        boolean saved = supplierInfoService.save(supplier);
        assert saved;
        assert supplier.getSupplierId() != null;

        SupplierInfo found = supplierInfoService.getById(supplier.getSupplierId());
        assert found != null;
        assert "测试供应商".equals(found.getSupplierName());

        found.setSupplierName("更新后的供应商");
        boolean updated = supplierInfoService.updateById(found);
        assert updated;

        SupplierInfo updatedSupplier = supplierInfoService.getById(supplier.getSupplierId());
        assert "更新后的供应商".equals(updatedSupplier.getSupplierName());

        boolean deleted = supplierInfoService.removeById(supplier.getSupplierId());
        assert deleted;

        assert supplierInfoService.getById(supplier.getSupplierId()) == null;
        System.out.println("✓ SupplierInfo CRUD 测试通过");
    }

    @Test
    public void testSupplierRegisterMapping() {
        List<SupplierRegister> registers = supplierRegisterService.list();
        assert registers != null;
        System.out.println("✓ SupplierRegister 映射测试通过，查询到 " + registers.size() + " 条记录");
    }

    @Test
    public void testResourcePoolMapping() {
        Result<Object> result = resourcePoolService.getResourcePoolList();
        @SuppressWarnings("unchecked")
        List<ResourcePool> pools = (List<ResourcePool>) result.getData();
        assert pools != null && pools.size() >= 3;
        ResourcePool pool = pools.get(0);
        assert pool.getPoolId() != null;
        assert pool.getPoolName() != null;
        System.out.println("✓ ResourcePool 映射测试通过，查询到 " + pools.size() + " 条记录");
    }

    @Test
    public void testJobInfoCRUD() {
        JobInfo job = new JobInfo();
        job.setPoolId(1L);
        job.setJobCode("TEST-JOB-" + System.currentTimeMillis());
        job.setIsXinchuang(0);
        job.setPublishDate(LocalDate.now());
        job.setSupplierName("测试供应商");
        job.setRemark("测试岗位");

        boolean saved = jobInfoService.save(job);
        assert saved;
        assert job.getJobId() != null;

        JobInfo found = jobInfoService.getById(job.getJobId());
        assert found != null;
        assert job.getJobCode().equals(found.getJobCode());

        boolean deleted = jobInfoService.removeById(job.getJobId());
        assert deleted;
        System.out.println("✓ JobInfo CRUD 测试通过");
    }

    @Test
    public void testContractInfoCRUD() {
        ContractInfo contract = new ContractInfo();
        contract.setSupplierId(1L);
        contract.setContractNo("TEST-CONTRACT-" + System.currentTimeMillis());

        boolean saved = contractInfoService.save(contract);
        assert saved;
        assert contract.getContractId() != null;

        ContractInfo found = contractInfoService.getById(contract.getContractId());
        assert found != null;
        assert contract.getContractNo().equals(found.getContractNo());

        boolean deleted = contractInfoService.removeById(contract.getContractId());
        assert deleted;
        System.out.println("✓ ContractInfo CRUD 测试通过");
    }

    @Test
    public void testRecruitDraftCRUD() {
        RecruitDraft draft = new RecruitDraft();
        draft.setSupplierId(1L);
        draft.setJobId(1L);
        draft.setSendCvNum(10);
        draft.setPlanPassNum(5);
        draft.setDeptPassNum(3);
        draft.setInterviewDay(2);
        draft.setInterviewPassNum(2);
        draft.setEntryNum(1);

        boolean saved = recruitDraftService.save(draft);
        assert saved;
        assert draft.getDraftId() != null;

        RecruitDraft found = recruitDraftService.getById(draft.getDraftId());
        assert found != null;
        assert found.getSendCvNum().equals(10);

        boolean deleted = recruitDraftService.removeById(draft.getDraftId());
        assert deleted;
        System.out.println("✓ RecruitDraft CRUD 测试通过");
    }

    @Test
    public void testRecruitDataCRUD() {
        RecruitData data = new RecruitData();
        data.setSupplierId(1L);
        data.setJobId(1L);
        data.setSendCvNum(10);
        data.setPlanPassNum(5);
        data.setDeptPassNum(3);
        data.setInterviewDay(2);
        data.setInterviewPassNum(2);
        data.setEntryNum(1);
        data.setCreateUser(1L);
        data.setArchiveTag(0);

        boolean saved = recruitDataService.save(data);
        assert saved;
        assert data.getDataId() != null;

        RecruitData found = recruitDataService.getById(data.getDataId());
        assert found != null;
        assert found.getSendCvNum().equals(10);
        assert found.getArchiveTag().equals(0);

        boolean deleted = recruitDataService.removeById(data.getDataId());
        assert deleted;
        System.out.println("✓ RecruitData CRUD 测试通过");
    }

    @Test
    public void testSysWarnMsgMapping() {
        SysWarnMsg msg = new SysWarnMsg();
        msg.setReceiveUserId(1L);
        msg.setMsgTitle("测试消息");
        msg.setMsgContent("测试消息内容");
        msg.setReadTag(0);
        msg.setExpireTime(LocalDateTime.now().plusDays(30));

        boolean saved = sysWarnMsgService.save(msg);
        assert saved;
        assert msg.getMsgId() != null;

        boolean deleted = sysWarnMsgService.removeById(msg.getMsgId());
        assert deleted;
        System.out.println("✓ SysWarnMsg 映射测试通过");
    }

    @Test
    public void testSysOperLogMapping() {
        SysOperLog log = new SysOperLog();
        log.setOperUserId(1L);
        log.setOperUsername("admin");
        log.setOperIp("127.0.0.1");
        log.setOperType("测试");
        log.setOperContent("测试操作日志");
        log.setArchiveTag(0);

        boolean saved = sysOperLogService.save(log);
        assert saved;
        assert log.getLogId() != null;

        boolean deleted = sysOperLogService.removeById(log.getLogId());
        assert deleted;
        System.out.println("✓ SysOperLog 映射测试通过");
    }

    @Test
    public void testSysExcelTemplateMapping() {
        SysExcelTemplate template = new SysExcelTemplate();
        template.setTemplateType(1);
        template.setTemplateName("测试模板");
        template.setHeaderJson("{\"columns\": []}");

        boolean saved = sysExcelTemplateService.save(template);
        assert saved;
        assert template.getTemplateId() != null;

        boolean deleted = sysExcelTemplateService.removeById(template.getTemplateId());
        assert deleted;
        System.out.println("✓ SysExcelTemplate 映射测试通过");
    }

    @Test
    public void testSysConfigMapping() {
        List<SysConfig> configs = sysConfigService.list();
        assert configs != null && configs.size() >= 5;
        SysConfig config = configs.get(0);
        assert config.getConfigId() != null;
        assert config.getConfigKey() != null;
        assert config.getConfigValue() != null;
        System.out.println("✓ SysConfig 映射测试通过，查询到 " + configs.size() + " 条记录");
    }

    @Test
    public void testArchiveRecruitDataMapping() {
        ArchiveRecruitData data = new ArchiveRecruitData();
        data.setSupplierId(1L);
        data.setJobId(1L);
        data.setSendCvNum(10);
        data.setPlanPassNum(5);
        data.setDeptPassNum(3);
        data.setInterviewDay(2);
        data.setInterviewPassNum(2);
        data.setEntryNum(1);
        data.setCreateUser(1L);
        data.setArchiveTag(1);

        boolean saved = archiveRecruitDataService.save(data);
        assert saved;
        assert data.getDataId() != null;

        ArchiveRecruitData found = archiveRecruitDataService.getById(data.getDataId());
        assert found != null;
        assert found.getArchiveTag().equals(1);

        boolean deleteSuccess = true;
        try {
            archiveRecruitDataService.removeById(data.getDataId());
        } catch (Exception e) {
            deleteSuccess = false;
        }
        assert !deleteSuccess : "归档表删除操作应该被拦截";
        System.out.println("✓ ArchiveRecruitData 映射测试通过（只读）");
    }

    @Test
    public void testArchiveOperLogMapping() {
        ArchiveOperLog log = new ArchiveOperLog();
        log.setOperUserId(1L);
        log.setOperUsername("admin");
        log.setOperIp("127.0.0.1");
        log.setOperType("测试");
        log.setOperContent("测试归档日志");
        log.setArchiveTag(1);

        boolean saved = archiveOperLogService.save(log);
        assert saved;
        assert log.getLogId() != null;

        ArchiveOperLog found = archiveOperLogService.getById(log.getLogId());
        assert found != null;
        assert found.getArchiveTag().equals(1);

        boolean deleteSuccess = true;
        try {
            archiveOperLogService.removeById(log.getLogId());
        } catch (Exception e) {
            deleteSuccess = false;
        }
        assert !deleteSuccess : "归档表删除操作应该被拦截";
        System.out.println("✓ ArchiveOperLog 映射测试通过（只读）");
    }

    @Test
    public void testAllMappings() {
        System.out.println("===== 实体类与表结构映射验证 =====");
        
        testSysRoleMapping();
        testSysUserMapping();
        testSysUserRoleMapping();
        testSysMenuMapping();
        testSupplierInfoCRUD();
        testSupplierRegisterMapping();
        testResourcePoolMapping();
        testJobInfoCRUD();
        testContractInfoCRUD();
        testRecruitDraftCRUD();
        testRecruitDataCRUD();
        testSysWarnMsgMapping();
        testSysOperLogMapping();
        testSysExcelTemplateMapping();
        testSysConfigMapping();
        testArchiveRecruitDataMapping();
        testArchiveOperLogMapping();

        System.out.println("===== 全部 17 张表映射验证完成 =====");
    }
}