package com.recruit.manage;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.recruit.manage.entity.RecruitData;
import com.recruit.manage.entity.RecruitDraft;
import com.recruit.manage.entity.ContractInfo;
import com.recruit.manage.filter.JwtAuthenticationFilter;
import com.recruit.manage.service.RecruitDataService;
import com.recruit.manage.service.RecruitDraftService;
import com.recruit.manage.service.ContractInfoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;

@SpringBootTest
public class DataPermissionTest {

    @Resource
    private RecruitDataService recruitDataService;

    @Resource
    private RecruitDraftService recruitDraftService;

    @Resource
    private ContractInfoService contractInfoService;

    private Long supplier1Id = 100L;
    private Long supplier2Id = 200L;
    private Long adminUserId = 1L;
    private Long supplier1UserId = 101L;
    private Long supplier2UserId = 201L;

    @BeforeEach
    public void setUp() {
        SecurityContextHolder.clearContext();
        cleanTestData();
        initTestData();
    }

    @AfterEach
    public void tearDown() {
        SecurityContextHolder.clearContext();
        cleanTestData();
    }

    private void initTestData() {
        for (int i = 0; i < 5; i++) {
            RecruitData data1 = new RecruitData();
            data1.setSupplierId(supplier1Id);
            data1.setJobId(1L);
            data1.setSendCvNum(10 + i);
            data1.setPlanPassNum(5 + i);
            data1.setDeptPassNum(3 + i);
            data1.setInterviewDay(2);
            data1.setInterviewPassNum(2 + i);
            data1.setEntryNum(1 + i);
            data1.setCreateUser(supplier1UserId);
            data1.setArchiveTag(0);
            recruitDataService.save(data1);

            RecruitData data2 = new RecruitData();
            data2.setSupplierId(supplier2Id);
            data2.setJobId(1L);
            data2.setSendCvNum(100 + i);
            data2.setPlanPassNum(50 + i);
            data2.setDeptPassNum(30 + i);
            data2.setInterviewDay(3);
            data2.setInterviewPassNum(20 + i);
            data2.setEntryNum(10 + i);
            data2.setCreateUser(supplier2UserId);
            data2.setArchiveTag(0);
            recruitDataService.save(data2);
        }

        for (int i = 0; i < 3; i++) {
            RecruitDraft draft1 = new RecruitDraft();
            draft1.setSupplierId(supplier1Id);
            draft1.setJobId((long) (i + 1));
            draft1.setSendCvNum(10 + i);
            draft1.setRemark("供应商1草稿" + i);
            recruitDraftService.save(draft1);

            RecruitDraft draft2 = new RecruitDraft();
            draft2.setSupplierId(supplier2Id);
            draft2.setJobId((long) (i + 1));
            draft2.setSendCvNum(100 + i);
            draft2.setRemark("供应商2草稿" + i);
            recruitDraftService.save(draft2);
        }

        for (int i = 0; i < 2; i++) {
            ContractInfo contract1 = new ContractInfo();
            contract1.setSupplierId(supplier1Id);
            contract1.setContractNo("CONTRACT-001-" + i);
            contractInfoService.save(contract1);

            ContractInfo contract2 = new ContractInfo();
            contract2.setSupplierId(supplier2Id);
            contract2.setContractNo("CONTRACT-002-" + i);
            contractInfoService.save(contract2);
        }
    }

    private void cleanTestData() {
        LambdaQueryWrapper<RecruitData> dataWrapper = new LambdaQueryWrapper<>();
        dataWrapper.eq(RecruitData::getSupplierId, supplier1Id)
                   .or()
                   .eq(RecruitData::getSupplierId, supplier2Id);
        recruitDataService.remove(dataWrapper);

        LambdaQueryWrapper<RecruitDraft> draftWrapper = new LambdaQueryWrapper<>();
        draftWrapper.eq(RecruitDraft::getSupplierId, supplier1Id)
                    .or()
                    .eq(RecruitDraft::getSupplierId, supplier2Id);
        recruitDraftService.remove(draftWrapper);

        LambdaQueryWrapper<ContractInfo> contractWrapper = new LambdaQueryWrapper<>();
        contractWrapper.eq(ContractInfo::getSupplierId, supplier1Id)
                       .or()
                       .eq(ContractInfo::getSupplierId, supplier2Id);
        contractInfoService.remove(contractWrapper);
    }

    private void setSupplierContext(Long userId, String username, Long supplierId) {
        JwtAuthenticationFilter.UserPrincipal principal = 
            new JwtAuthenticationFilter.UserPrincipal(userId, username, supplierId, "SUPPLIER");
        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
            principal, null, Collections.singletonList(new SimpleGrantedAuthority("ROLE_SUPPLIER"))
        );
        SecurityContextHolder.getContext().setAuthentication(authToken);
    }

    private void setAdminContext(Long userId, String username) {
        JwtAuthenticationFilter.UserPrincipal principal = 
            new JwtAuthenticationFilter.UserPrincipal(userId, username, null, "ADMIN");
        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
            principal, null, Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN"))
        );
        SecurityContextHolder.getContext().setAuthentication(authToken);
    }

    private void setSuperAdminContext(Long userId, String username) {
        JwtAuthenticationFilter.UserPrincipal principal = 
            new JwtAuthenticationFilter.UserPrincipal(userId, username, null, "SUPER_ADMIN");
        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
            principal, null, Collections.singletonList(new SimpleGrantedAuthority("ROLE_SUPER_ADMIN"))
        );
        SecurityContextHolder.getContext().setAuthentication(authToken);
    }

    @Test
    public void testSupplierQueryOwnDataOnly() {
        System.out.println("===== 测试供应商仅能查询自身数据 =====");

        setSupplierContext(supplier1UserId, "supplier1", supplier1Id);

        List<RecruitData> dataList = recruitDataService.list();
        assert dataList.size() == 5 : "供应商1应查询到5条自己的数据，实际查询到: " + dataList.size();
        for (RecruitData data : dataList) {
            assert data.getSupplierId().equals(supplier1Id) : "供应商1查询到了其他供应商的数据: supplierId=" + data.getSupplierId();
        }
        System.out.println("✓ 供应商1查询RecruitData - 正确隔离");

        List<RecruitDraft> draftList = recruitDraftService.list();
        assert draftList.size() == 3 : "供应商1应查询到3条自己的草稿数据，实际查询到: " + draftList.size();
        for (RecruitDraft draft : draftList) {
            assert draft.getSupplierId().equals(supplier1Id) : "供应商1查询到了其他供应商的草稿数据";
        }
        System.out.println("✓ 供应商1查询RecruitDraft - 正确隔离");

        List<ContractInfo> contractList = contractInfoService.list();
        assert contractList.size() == 2 : "供应商1应查询到2条自己的合同数据，实际查询到: " + contractList.size();
        for (ContractInfo contract : contractList) {
            assert contract.getSupplierId().equals(supplier1Id) : "供应商1查询到了其他供应商的合同数据";
        }
        System.out.println("✓ 供应商1查询ContractInfo - 正确隔离");

        setSupplierContext(supplier2UserId, "supplier2", supplier2Id);

        List<RecruitData> dataList2 = recruitDataService.list();
        assert dataList2.size() == 5 : "供应商2应查询到5条自己的数据，实际查询到: " + dataList2.size();
        for (RecruitData data : dataList2) {
            assert data.getSupplierId().equals(supplier2Id) : "供应商2查询到了其他供应商的数据";
        }
        System.out.println("✓ 供应商2查询RecruitData - 正确隔离");

        System.out.println("===== 供应商查询自身数据测试通过 =====");
    }

    @Test
    public void testAdminQueryAllData() {
        System.out.println("===== 测试管理员可查询全量数据 =====");

        setAdminContext(adminUserId, "admin");

        List<RecruitData> dataList = recruitDataService.list();
        assert dataList.size() == 10 : "管理员应查询到全部10条数据，实际查询到: " + dataList.size();
        System.out.println("✓ 管理员查询RecruitData - 全量数据");

        List<RecruitDraft> draftList = recruitDraftService.list();
        assert draftList.size() == 6 : "管理员应查询到全部6条草稿数据，实际查询到: " + draftList.size();
        System.out.println("✓ 管理员查询RecruitDraft - 全量数据");

        List<ContractInfo> contractList = contractInfoService.list();
        assert contractList.size() == 4 : "管理员应查询到全部4条合同数据，实际查询到: " + contractList.size();
        System.out.println("✓ 管理员查询ContractInfo - 全量数据");

        System.out.println("===== 管理员查询全量数据测试通过 =====");
    }

    @Test
    public void testSuperAdminQueryAllData() {
        System.out.println("===== 测试超级管理员可查询全量数据 =====");

        setSuperAdminContext(adminUserId, "superadmin");

        List<RecruitData> dataList = recruitDataService.list();
        assert dataList.size() == 10 : "超级管理员应查询到全部10条数据，实际查询到: " + dataList.size();
        System.out.println("✓ 超级管理员查询RecruitData - 全量数据");

        System.out.println("===== 超级管理员查询全量数据测试通过 =====");
    }

    @Test
    public void testSupplierCannotModifyOtherSupplierData() {
        System.out.println("===== 测试供应商无法修改其他供应商数据 =====");

        SecurityContextHolder.clearContext();
        setAdminContext(adminUserId, "admin");
        RecruitData supplier2Data = recruitDataService.list(new LambdaQueryWrapper<RecruitData>()
            .eq(RecruitData::getSupplierId, supplier2Id)).get(0);
        Long supplier2DataId = supplier2Data.getDataId();
        Integer originalEntryNum = supplier2Data.getEntryNum();

        SecurityContextHolder.clearContext();
        setSupplierContext(supplier1UserId, "supplier1", supplier1Id);

        supplier2Data.setEntryNum(999);
        recruitDataService.updateById(supplier2Data);

        SecurityContextHolder.clearContext();
        setAdminContext(adminUserId, "admin");
        RecruitData updatedData = recruitDataService.getById(supplier2DataId);
        assert updatedData.getEntryNum().equals(originalEntryNum) : "供应商1不应该能修改供应商2的数据，但数据被修改了";
        System.out.println("✓ 供应商1修改供应商2数据 - 被拦截");

        SecurityContextHolder.clearContext();
        setSupplierContext(supplier1UserId, "supplier1", supplier1Id);
        recruitDataService.removeById(supplier2DataId);

        SecurityContextHolder.clearContext();
        setAdminContext(adminUserId, "admin");
        RecruitData deletedData = recruitDataService.getById(supplier2DataId);
        assert deletedData != null : "供应商1不应该能删除供应商2的数据，但数据被删除了";
        System.out.println("✓ 供应商1删除供应商2数据 - 被拦截");

        SecurityContextHolder.clearContext();
        setSupplierContext(supplier1UserId, "supplier1", supplier1Id);
        LambdaUpdateWrapper<RecruitData> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(RecruitData::getSupplierId, supplier2Id)
                     .set(RecruitData::getRemark, "恶意修改");
        recruitDataService.update(updateWrapper);

        SecurityContextHolder.clearContext();
        setAdminContext(adminUserId, "admin");
        List<RecruitData> list = recruitDataService.list(new LambdaQueryWrapper<RecruitData>()
            .eq(RecruitData::getSupplierId, supplier2Id));
        for (RecruitData data : list) {
            assert data.getRemark() == null : "供应商1不应该能批量修改供应商2的数据，但数据被修改了";
        }
        System.out.println("✓ 供应商1批量修改供应商2数据 - 被拦截");

        System.out.println("===== 供应商无法修改其他供应商数据测试通过 =====");
    }

    @Test
    public void testSupplierConditionQueryIsolation() {
        System.out.println("===== 测试供应商条件查询隔离 =====");

        setSupplierContext(supplier1UserId, "supplier1", supplier1Id);

        LambdaQueryWrapper<RecruitData> wrapper = new LambdaQueryWrapper<>();
        wrapper.gt(RecruitData::getSendCvNum, 50);
        List<RecruitData> list = recruitDataService.list(wrapper);
        assert list.size() == 0 : "供应商1不应查询到供应商2的数据（sendCvNum>50），实际查询到: " + list.size();
        System.out.println("✓ 供应商1条件查询(sendCvNum>50) - 正确隔离");

        LambdaQueryWrapper<RecruitData> wrapper2 = new LambdaQueryWrapper<>();
        wrapper2.lt(RecruitData::getSendCvNum, 20);
        List<RecruitData> list2 = recruitDataService.list(wrapper2);
        assert list2.size() == 5 : "供应商1应查询到5条自己的数据（sendCvNum<20），实际查询到: " + list2.size();
        System.out.println("✓ 供应商1条件查询(sendCvNum<20) - 正确查询自身数据");

        LambdaQueryWrapper<RecruitData> wrapper3 = new LambdaQueryWrapper<>();
        wrapper3.eq(RecruitData::getSupplierId, supplier2Id);
        List<RecruitData> list3 = recruitDataService.list(wrapper3);
        assert list3.size() == 0 : "供应商1即使指定supplierId=2也不应查询到供应商2的数据，实际查询到: " + list3.size();
        System.out.println("✓ 供应商1强制指定其他supplierId - 被拦截");

        System.out.println("===== 供应商条件查询隔离测试通过 =====");
    }

    @Test
    public void testNoLoginQuery() {
        System.out.println("===== 测试未登录用户查询 =====");

        SecurityContextHolder.clearContext();

        List<RecruitData> list = recruitDataService.list();
        assert list.size() == 10 : "未登录用户应查询到全量数据（用于后台任务），实际查询到: " + list.size();
        System.out.println("✓ 未登录用户查询 - 全量数据");

        System.out.println("===== 未登录用户查询测试通过 =====");
    }

    @Test
    public void testAllDataPermission() {
        System.out.println("\n===== 行级数据隔离完整测试 =====");

        testSupplierQueryOwnDataOnly();
        testAdminQueryAllData();
        testSuperAdminQueryAllData();
        testSupplierCannotModifyOtherSupplierData();
        testSupplierConditionQueryIsolation();
        testNoLoginQuery();

        System.out.println("===== 行级数据隔离全部测试通过 =====");
    }
}