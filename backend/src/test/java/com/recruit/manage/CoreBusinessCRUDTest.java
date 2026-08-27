package com.recruit.manage;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.recruit.manage.entity.*;
import com.recruit.manage.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

@SpringBootTest
public class CoreBusinessCRUDTest {

    @Resource
    private SupplierInfoService supplierInfoService;

    @Resource
    private JobInfoService jobInfoService;

    @Resource
    private RecruitDataService recruitDataService;

    @Resource
    private ArchiveRecruitDataService archiveRecruitDataService;

    @Resource
    private ArchiveOperLogService archiveOperLogService;

    private Random random = new Random();

    @BeforeEach
    public void setUp() {
    }

    @Test
    public void testSupplierInfoCRUD() {
        SupplierInfo supplier = new SupplierInfo();
        supplier.setSupplierName("测试供应商_" + System.currentTimeMillis());
        supplier.setContactName("测试联系人");
        supplier.setContactPhone("13900139000");
        supplier.setAuditStatus(1);
        supplier.setStatus(1);

        boolean saved = supplierInfoService.save(supplier);
        assert saved : "保存失败";
        assert supplier.getSupplierId() != null : "保存后ID为空";

        SupplierInfo found = supplierInfoService.getById(supplier.getSupplierId());
        assert found != null : "查询失败";
        assert supplier.getSupplierName().equals(found.getSupplierName()) : "名称不匹配";

        found.setSupplierName("更新后供应商_" + System.currentTimeMillis());
        boolean updated = supplierInfoService.updateById(found);
        assert updated : "更新失败";

        SupplierInfo updatedSupplier = supplierInfoService.getById(supplier.getSupplierId());
        assert found.getSupplierName().equals(updatedSupplier.getSupplierName()) : "更新后名称不匹配";

        boolean deleted = supplierInfoService.removeById(supplier.getSupplierId());
        assert deleted : "删除失败";

        assert supplierInfoService.getById(supplier.getSupplierId()) == null : "删除后仍可查询到";
        System.out.println("✓ SupplierInfo CRUD 测试通过");
    }

    @Test
    public void testJobInfoCRUD() {
        JobInfo job = new JobInfo();
        job.setPoolId(1L);
        job.setJobCode("TEST-JOB-" + System.currentTimeMillis());
        job.setIsXinchuang(random.nextInt(2));
        job.setPublishDate(LocalDate.now());
        job.setSupplierName("测试供应商");
        job.setRemark("测试岗位");

        boolean saved = jobInfoService.save(job);
        assert saved : "保存失败";
        assert job.getJobId() != null : "保存后ID为空";

        JobInfo found = jobInfoService.getById(job.getJobId());
        assert found != null : "查询失败";
        assert job.getJobCode().equals(found.getJobCode()) : "岗位编码不匹配";

        found.setRemark("更新后的备注");
        boolean updated = jobInfoService.updateById(found);
        assert updated : "更新失败";

        boolean deleted = jobInfoService.removeById(job.getJobId());
        assert deleted : "删除失败";
        System.out.println("✓ JobInfo CRUD 测试通过");
    }

    @Test
    public void testRecruitDataCRUD() {
        RecruitData data = new RecruitData();
        data.setSupplierId(1L);
        data.setJobId(1L);
        data.setContractId(null);
        data.setSendCvNum(random.nextInt(100));
        data.setPlanPassNum(random.nextInt(50));
        data.setDeptPassNum(random.nextInt(30));
        data.setInterviewDay(random.nextInt(10));
        data.setInterviewPassNum(random.nextInt(20));
        data.setEntryNum(random.nextInt(10));
        data.setRemark("测试数据");
        data.setCreateUser(1L);
        data.setArchiveTag(0);

        boolean saved = recruitDataService.save(data);
        assert saved : "保存失败";
        assert data.getDataId() != null : "保存后ID为空";

        RecruitData found = recruitDataService.getById(data.getDataId());
        assert found != null : "查询失败";
        assert data.getSendCvNum().equals(found.getSendCvNum()) : "简历投递量不匹配";

        found.setEntryNum(found.getEntryNum() + 1);
        boolean updated = recruitDataService.updateById(found);
        assert updated : "更新失败";

        boolean deleted = recruitDataService.removeById(data.getDataId());
        assert deleted : "删除失败";
        System.out.println("✓ RecruitData CRUD 测试通过");
    }

    @Test
    public void testSupplierInfoPagination() {
        for (int i = 0; i < 15; i++) {
            SupplierInfo supplier = new SupplierInfo();
            supplier.setSupplierName("分页测试供应商_" + i);
            supplier.setContactName("联系人_" + i);
            supplier.setContactPhone("138001380" + String.format("%02d", i));
            supplier.setAuditStatus(1);
            supplier.setStatus(1);
            supplierInfoService.save(supplier);
        }

        Page<SupplierInfo> page = new Page<>(1, 10);
        LambdaQueryWrapper<SupplierInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(SupplierInfo::getCreateTime);

        IPage<SupplierInfo> result = supplierInfoService.page(page, wrapper);
        assert result.getTotal() >= 15 : "总数不正确";
        assert result.getSize() == 10 : "每页大小不正确";
        assert result.getCurrent() == 1 : "当前页码不正确";
        assert result.getRecords().size() == 10 : "第一页记录数不正确";

        Page<SupplierInfo> page2 = new Page<>(2, 10);
        IPage<SupplierInfo> result2 = supplierInfoService.page(page2, wrapper);
        assert result2.getRecords().size() <= 10 : "第二页记录数不正确";

        LambdaQueryWrapper<SupplierInfo> cleanWrapper = new LambdaQueryWrapper<>();
        cleanWrapper.like(SupplierInfo::getSupplierName, "分页测试供应商");
        supplierInfoService.remove(cleanWrapper);
        System.out.println("✓ SupplierInfo 分页查询测试通过");
    }

    @Test
    public void testJobInfoPagination() {
        for (int i = 0; i < 20; i++) {
            JobInfo job = new JobInfo();
            job.setPoolId(1L);
            job.setJobCode("PAG-JOB-" + System.currentTimeMillis() + "-" + i);
            job.setIsXinchuang(i % 2);
            job.setPublishDate(LocalDate.now());
            job.setSupplierName("分页测试供应商");
            jobInfoService.save(job);
        }

        Page<JobInfo> page = new Page<>(2, 10);
        LambdaQueryWrapper<JobInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(JobInfo::getIsXinchuang, 0)
               .orderByDesc(JobInfo::getPublishDate);

        IPage<JobInfo> result = jobInfoService.page(page, wrapper);
        assert result.getTotal() >= 10 : "信创筛选总数不正确";
        assert result.getCurrent() == 2 : "当前页码不正确";

        LambdaQueryWrapper<JobInfo> cleanWrapper = new LambdaQueryWrapper<>();
        cleanWrapper.like(JobInfo::getJobCode, "PAG-JOB");
        jobInfoService.remove(cleanWrapper);
        System.out.println("✓ JobInfo 分页查询测试通过");
    }

    @Test
    public void testRecruitDataPagination() {
        for (int i = 0; i < 25; i++) {
            RecruitData data = new RecruitData();
            data.setSupplierId(1L);
            data.setJobId(1L);
            data.setSendCvNum(10 + i);
            data.setPlanPassNum(5 + i);
            data.setDeptPassNum(3 + i);
            data.setInterviewDay(2);
            data.setInterviewPassNum(2 + i);
            data.setEntryNum(1 + i);
            data.setCreateUser(1L);
            data.setArchiveTag(0);
            recruitDataService.save(data);
        }

        Page<RecruitData> page = new Page<>(3, 10);
        LambdaQueryWrapper<RecruitData> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecruitData::getArchiveTag, 0)
               .gt(RecruitData::getSendCvNum, 15)
               .orderByDesc(RecruitData::getCreateTime);

        IPage<RecruitData> result = recruitDataService.page(page, wrapper);
        assert result.getTotal() >= 10 : "条件查询总数不正确";
        assert result.getCurrent() == 3 : "当前页码不正确";

        LambdaQueryWrapper<RecruitData> cleanWrapper = new LambdaQueryWrapper<>();
        cleanWrapper.eq(RecruitData::getSupplierId, 1L);
        recruitDataService.remove(cleanWrapper);
        System.out.println("✓ RecruitData 分页查询测试通过");
    }

    @Test
    public void testSupplierInfoConditionQuery() {
        for (int i = 0; i < 5; i++) {
            SupplierInfo supplier = new SupplierInfo();
            supplier.setSupplierName("条件测试_" + i);
            supplier.setContactName("联系人");
            supplier.setContactPhone("1390013900" + i);
            supplier.setAuditStatus(i % 3);
            supplier.setStatus(1);
            supplierInfoService.save(supplier);
        }

        LambdaQueryWrapper<SupplierInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SupplierInfo::getAuditStatus, 1)
               .like(SupplierInfo::getSupplierName, "条件测试");

        List<SupplierInfo> list = supplierInfoService.list(wrapper);
        assert list.size() >= 1 : "条件查询结果为空";

        LambdaQueryWrapper<SupplierInfo> wrapper2 = new LambdaQueryWrapper<>();
        wrapper2.in(SupplierInfo::getAuditStatus, 0, 1)
                .orderByAsc(SupplierInfo::getSupplierName);

        List<SupplierInfo> list2 = supplierInfoService.list(wrapper2);
        assert list2.size() >= 2 : "IN条件查询结果不正确";

        LambdaQueryWrapper<SupplierInfo> cleanWrapper = new LambdaQueryWrapper<>();
        cleanWrapper.like(SupplierInfo::getSupplierName, "条件测试");
        supplierInfoService.remove(cleanWrapper);
        System.out.println("✓ SupplierInfo 条件查询测试通过");
    }

    @Test
    public void testJobInfoConditionQuery() {
        for (int i = 0; i < 5; i++) {
            JobInfo job = new JobInfo();
            job.setPoolId((long) (i % 3) + 1);
            job.setJobCode("COND-JOB-" + i);
            job.setIsXinchuang(i % 2);
            job.setPublishDate(LocalDate.now().minusDays(i));
            job.setSupplierName("条件测试供应商");
            jobInfoService.save(job);
        }

        LambdaQueryWrapper<JobInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(JobInfo::getIsXinchuang, 1)
               .eq(JobInfo::getPoolId, 1L);

        List<JobInfo> list = jobInfoService.list(wrapper);
        assert list != null : "条件查询结果为空";

        LambdaQueryWrapper<JobInfo> wrapper2 = new LambdaQueryWrapper<>();
        wrapper2.gt(JobInfo::getPublishDate, LocalDate.now().minusDays(3));

        List<JobInfo> list2 = jobInfoService.list(wrapper2);
        assert list2.size() <= 3 : "日期条件查询结果不正确";

        LambdaQueryWrapper<JobInfo> cleanWrapper = new LambdaQueryWrapper<>();
        cleanWrapper.like(JobInfo::getJobCode, "COND-JOB");
        jobInfoService.remove(cleanWrapper);
        System.out.println("✓ JobInfo 条件查询测试通过");
    }

    @Test
    public void testRecruitDataConditionQuery() {
        for (int i = 0; i < 10; i++) {
            RecruitData data = new RecruitData();
            data.setSupplierId((long) (i % 2) + 1);
            data.setJobId(1L);
            data.setSendCvNum(10 + i);
            data.setEntryNum(i);
            data.setCreateUser(1L);
            data.setArchiveTag(0);
            recruitDataService.save(data);
        }

        LambdaQueryWrapper<RecruitData> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecruitData::getSupplierId, 1L)
               .ge(RecruitData::getSendCvNum, 15)
               .lt(RecruitData::getEntryNum, 5);

        List<RecruitData> list = recruitDataService.list(wrapper);
        assert list != null : "条件查询结果为空";

        LambdaQueryWrapper<RecruitData> wrapper2 = new LambdaQueryWrapper<>();
        wrapper2.isNull(RecruitData::getContractId)
                .eq(RecruitData::getArchiveTag, 0);

        List<RecruitData> list2 = recruitDataService.list(wrapper2);
        assert list2.size() >= 5 : "IS NULL条件查询结果不正确";

        LambdaQueryWrapper<RecruitData> cleanWrapper = new LambdaQueryWrapper<>();
        cleanWrapper.eq(RecruitData::getSupplierId, 1L);
        recruitDataService.remove(cleanWrapper);
        cleanWrapper = new LambdaQueryWrapper<>();
        cleanWrapper.eq(RecruitData::getSupplierId, 2L);
        recruitDataService.remove(cleanWrapper);
        System.out.println("✓ RecruitData 条件查询测试通过");
    }

    @Test
    public void testArchiveRecruitDataReadOnly() {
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
        assert saved : "归档数据插入失败";
        assert data.getDataId() != null : "插入后ID为空";

        ArchiveRecruitData found = archiveRecruitDataService.getById(data.getDataId());
        assert found != null : "归档数据查询失败";

        found.setEntryNum(100);
        boolean updateSuccess = true;
        try {
            archiveRecruitDataService.updateById(found);
        } catch (Exception e) {
            updateSuccess = false;
            assert e.getMessage().contains("归档表") : "更新拦截异常信息不正确";
        }
        assert !updateSuccess : "归档表更新操作应该被拦截";

        boolean deleteSuccess = true;
        try {
            archiveRecruitDataService.removeById(data.getDataId());
        } catch (Exception e) {
            deleteSuccess = false;
            assert e.getMessage().contains("归档表") : "删除拦截异常信息不正确";
        }
        assert !deleteSuccess : "归档表删除操作应该被拦截";

        System.out.println("✓ ArchiveRecruitData 只读拦截测试通过");
    }

    @Test
    public void testArchiveOperLogReadOnly() {
        ArchiveOperLog log = new ArchiveOperLog();
        log.setOperUserId(1L);
        log.setOperUsername("admin");
        log.setOperIp("127.0.0.1");
        log.setOperType("测试");
        log.setOperContent("测试归档日志");
        log.setArchiveTag(1);

        boolean saved = archiveOperLogService.save(log);
        assert saved : "归档日志插入失败";
        assert log.getLogId() != null : "插入后ID为空";

        ArchiveOperLog found = archiveOperLogService.getById(log.getLogId());
        assert found != null : "归档日志查询失败";

        found.setOperContent("恶意修改");
        boolean updateSuccess = true;
        try {
            archiveOperLogService.updateById(found);
        } catch (Exception e) {
            updateSuccess = false;
            assert e.getMessage().contains("归档表") : "更新拦截异常信息不正确";
        }
        assert !updateSuccess : "归档日志更新操作应该被拦截";

        boolean deleteSuccess = true;
        try {
            archiveOperLogService.removeById(log.getLogId());
        } catch (Exception e) {
            deleteSuccess = false;
            assert e.getMessage().contains("归档表") : "删除拦截异常信息不正确";
        }
        assert !deleteSuccess : "归档日志删除操作应该被拦截";

        System.out.println("✓ ArchiveOperLog 只读拦截测试通过");
    }

    @Test
    public void testSupplierInfoPerformance() {
        for (int i = 0; i < 100; i++) {
            SupplierInfo supplier = new SupplierInfo();
            supplier.setSupplierName("性能测试_" + i);
            supplier.setContactName("联系人");
            supplier.setContactPhone("13800138000");
            supplier.setAuditStatus(1);
            supplier.setStatus(1);
            supplierInfoService.save(supplier);
        }

        long startTime = System.currentTimeMillis();
        List<SupplierInfo> list = supplierInfoService.list();
        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;

        assert list.size() >= 100 : "查询结果数量不足";
        assert duration < 1000 : "查询响应时间超过1秒，耗时: " + duration + "ms";
        System.out.println("✓ SupplierInfo 查询性能测试通过，耗时: " + duration + "ms");

        LambdaQueryWrapper<SupplierInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(SupplierInfo::getSupplierName, "性能测试");
        supplierInfoService.remove(wrapper);
    }

    @Test
    public void testJobInfoPerformance() {
        for (int i = 0; i < 200; i++) {
            JobInfo job = new JobInfo();
            job.setPoolId(1L);
            job.setJobCode("PERF-JOB-" + i);
            job.setIsXinchuang(i % 2);
            job.setPublishDate(LocalDate.now());
            job.setSupplierName("性能测试供应商");
            jobInfoService.save(job);
        }

        long startTime = System.currentTimeMillis();
        LambdaQueryWrapper<JobInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(JobInfo::getIsXinchuang, 1);
        List<JobInfo> list = jobInfoService.list(wrapper);
        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;

        assert list.size() >= 90 : "条件查询结果数量不足";
        assert duration < 1000 : "条件查询响应时间超过1秒，耗时: " + duration + "ms";
        System.out.println("✓ JobInfo 查询性能测试通过，耗时: " + duration + "ms");

        LambdaQueryWrapper<JobInfo> cleanWrapper = new LambdaQueryWrapper<>();
        cleanWrapper.like(JobInfo::getJobCode, "PERF-JOB");
        jobInfoService.remove(cleanWrapper);
    }

    @Test
    public void testRecruitDataPerformance() {
        for (int i = 0; i < 500; i++) {
            RecruitData data = new RecruitData();
            data.setSupplierId(1L);
            data.setJobId(1L);
            data.setSendCvNum(random.nextInt(100));
            data.setPlanPassNum(random.nextInt(50));
            data.setDeptPassNum(random.nextInt(30));
            data.setInterviewDay(random.nextInt(10));
            data.setInterviewPassNum(random.nextInt(20));
            data.setEntryNum(random.nextInt(10));
            data.setCreateUser(1L);
            data.setArchiveTag(0);
            recruitDataService.save(data);
        }

        long startTime = System.currentTimeMillis();
        Page<RecruitData> page = new Page<>(1, 50);
        LambdaQueryWrapper<RecruitData> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecruitData::getArchiveTag, 0)
               .orderByDesc(RecruitData::getCreateTime);
        IPage<RecruitData> result = recruitDataService.page(page, wrapper);
        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;

        assert result.getTotal() >= 500 : "分页查询总数不正确";
        assert result.getRecords().size() == 50 : "分页查询每页数量不正确";
        assert duration < 2000 : "分页查询响应时间超过2秒，耗时: " + duration + "ms";
        System.out.println("✓ RecruitData 查询性能测试通过，耗时: " + duration + "ms");

        LambdaQueryWrapper<RecruitData> cleanWrapper = new LambdaQueryWrapper<>();
        cleanWrapper.eq(RecruitData::getSupplierId, 1L);
        recruitDataService.remove(cleanWrapper);
    }

    @Test
    public void testAllCoreCRUD() {
        System.out.println("===== 核心业务表 CRUD 测试 =====");
        
        testSupplierInfoCRUD();
        testJobInfoCRUD();
        testRecruitDataCRUD();
        
        System.out.println("===== 分页查询测试 =====");
        
        testSupplierInfoPagination();
        testJobInfoPagination();
        testRecruitDataPagination();
        
        System.out.println("===== 条件查询测试 =====");
        
        testSupplierInfoConditionQuery();
        testJobInfoConditionQuery();
        testRecruitDataConditionQuery();
        
        System.out.println("===== 归档表只读拦截测试 =====");
        
        testArchiveRecruitDataReadOnly();
        testArchiveOperLogReadOnly();
        
        System.out.println("===== 查询性能测试 =====");
        
        testSupplierInfoPerformance();
        testJobInfoPerformance();
        testRecruitDataPerformance();
        
        System.out.println("===== 全部核心业务表测试完成 =====");
    }
}