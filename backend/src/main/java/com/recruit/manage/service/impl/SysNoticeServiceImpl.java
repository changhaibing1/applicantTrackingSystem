package com.recruit.manage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.recruit.manage.common.BusinessException;
import com.recruit.manage.common.Result;
import com.recruit.manage.dto.NoticeDTO;
import com.recruit.manage.dto.NoticeQuery;
import com.recruit.manage.entity.*;
import com.recruit.manage.mapper.SupplierInfoMapper;
import com.recruit.manage.mapper.SysNoticeMapper;
import com.recruit.manage.mapper.SysNoticeTargetMapper;
import com.recruit.manage.mapper.SysUserMapper;
import com.recruit.manage.service.ISysNoticeService;
import com.recruit.manage.service.ISysNoticeTargetService;
import com.recruit.manage.utils.CurrentUserContext;
import com.recruit.manage.vo.NoticeTargetVO;
import com.recruit.manage.vo.NoticeVO;
import com.recruit.manage.vo.UserNoticeVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 通知公告Service实现类
 */
@Slf4j
@Service
public class SysNoticeServiceImpl implements ISysNoticeService {

    private final SysNoticeMapper sysNoticeMapper;
    private final SysNoticeTargetMapper sysNoticeTargetMapper;
    private final SysUserMapper sysUserMapper;
    private final SupplierInfoMapper supplierInfoMapper;
    private final ISysNoticeTargetService sysNoticeTargetService;

    public SysNoticeServiceImpl(SysNoticeMapper sysNoticeMapper, SysNoticeTargetMapper sysNoticeTargetMapper,
                                SysUserMapper sysUserMapper, SupplierInfoMapper supplierInfoMapper,
                                ISysNoticeTargetService sysNoticeTargetService) {
        this.sysNoticeMapper = sysNoticeMapper;
        this.sysNoticeTargetMapper = sysNoticeTargetMapper;
        this.sysUserMapper = sysUserMapper;
        this.supplierInfoMapper = supplierInfoMapper;
        this.sysNoticeTargetService = sysNoticeTargetService;
    }

    @Override
    @Transactional
    public Result<Object> saveNotice(NoticeDTO dto) {
        try {
            if (dto == null) {
                throw new BusinessException("公告信息不能为空");
            }

            if (dto.getTitle() == null || dto.getTitle().trim().isEmpty()) {
                throw new BusinessException("公告标题不能为空");
            }

            if (dto.getReceiveType() == null) {
                throw new BusinessException("接收用户类型不能为空");
            }

            if (dto.getReceiveType() == 2 && (dto.getNoticeReceiverIds() == null || dto.getNoticeReceiverIds().trim().isEmpty())) {
                throw new BusinessException("指定用户模式下，请选择接收供应商");
            }

            SysNotice notice = new SysNotice();
            BeanUtils.copyProperties(dto, notice);
            notice.setPublishStatus(0);
            notice.setCreateTime(LocalDateTime.now());
            notice.setUpdateTime(LocalDateTime.now());
            notice.setDeleted(0);

            if (dto.getReceiveType() == 1) {
                notice.setNoticeReceiverIds(null);
            }

            Long userId = CurrentUserContext.getUserId();
            if (userId != null) {
                notice.setPublishUserId(userId);
                notice.setPublishUserName(CurrentUserContext.getUsername());
            }

            sysNoticeMapper.insert(notice);

            return Result.success();
        } catch (Exception e) {
            log.error("新增草稿公告失败", e);
            throw new BusinessException("新增草稿公告失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<Object> updateNotice(NoticeDTO dto) {
        try {
            if (dto == null || dto.getId() == null) {
                throw new BusinessException("公告ID不能为空");
            }

            SysNotice existingNotice = sysNoticeMapper.selectById(dto.getId());
            if (existingNotice == null) {
                throw new BusinessException("公告不存在");
            }

            if (existingNotice.getPublishStatus() != 0) {
                throw new BusinessException("仅草稿状态可编辑");
            }

            if (dto.getTitle() != null && dto.getTitle().trim().isEmpty()) {
                throw new BusinessException("公告标题不能为空");
            }

            if (dto.getReceiveType() != null && dto.getReceiveType() == 2) {
                if (dto.getNoticeReceiverIds() == null || dto.getNoticeReceiverIds().trim().isEmpty()) {
                    throw new BusinessException("指定用户模式下，请选择接收供应商");
                }
            }

            SysNotice notice = new SysNotice();
            BeanUtils.copyProperties(dto, notice);
            notice.setUpdateTime(LocalDateTime.now());

            if (dto.getReceiveType() != null && dto.getReceiveType() == 1) {
                notice.setNoticeReceiverIds(null);
            }

            sysNoticeMapper.updateById(notice);

            return Result.success();
        } catch (Exception e) {
            log.error("修改公告失败", e);
            throw new BusinessException("修改公告失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<Object> deleteNotice(Long id) {
        try {
            if (id == null) {
                throw new BusinessException("公告ID不能为空");
            }

            SysNotice notice = sysNoticeMapper.selectById(id);
            if (notice == null) {
                throw new BusinessException("公告不存在");
            }

            sysNoticeMapper.deleteById(id);
            sysNoticeTargetService.deleteByNoticeId(id);

            return Result.success();
        } catch (Exception e) {
            log.error("删除公告失败", e);
            throw new BusinessException("删除公告失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Object> getNoticeDetail(Long id) {
        try {
            if (id == null) {
                throw new BusinessException("公告ID不能为空");
            }

            SysNotice notice = sysNoticeMapper.selectById(id);
            if (notice == null) {
                throw new BusinessException("公告不存在");
            }

            NoticeVO vo = convertToVO(notice);

            if (notice.getNoticeReceiverIds() != null && !notice.getNoticeReceiverIds().trim().isEmpty()) {
                List<String> receiverNames = resolveReceiverNames(notice.getNoticeReceiverIds());
                vo.setReceiverNames(receiverNames);
            }

            return Result.success(vo);
        } catch (Exception e) {
            log.error("获取公告详情失败", e);
            throw new BusinessException("获取公告详情失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Object> listNoticePage(NoticeQuery query) {
        try {
            if (query == null) {
                query = new NoticeQuery();
            }

            if (query.getPageNum() == null) {
                query.setPageNum(1);
            }

            if (query.getPageSize() == null) {
                query.setPageSize(10);
            }

            Page<SysNotice> page = new Page<>(query.getPageNum(), query.getPageSize());
            LambdaQueryWrapper<SysNotice> wrapper = new LambdaQueryWrapper<>();

            String roleCode = CurrentUserContext.getRoleCode();
            boolean isSupplierRole = "SUPPLIER".equals(roleCode) || "SUPPLIER_ADMIN".equals(roleCode);

            if (isSupplierRole) {
                Long supplierId = CurrentUserContext.getSupplierId();
                if (supplierId != null) {
                    wrapper.and(w -> w
                        .isNull(SysNotice::getNoticeReceiverIds)
                        .or()
                        .apply("FIND_IN_SET({0}, notice_receiver_ids)", supplierId)
                    );
                }
            }

            if (query.getMsgType() != null) {
                wrapper.eq(SysNotice::getMsgType, query.getMsgType());
            }

            if (query.getTitle() != null && !query.getTitle().trim().isEmpty()) {
                wrapper.like(SysNotice::getTitle, query.getTitle());
            }

            if (query.getPublishStatus() != null) {
                wrapper.eq(SysNotice::getPublishStatus, query.getPublishStatus());
            }

            if (query.getReceiveType() != null) {
                wrapper.eq(SysNotice::getReceiveType, query.getReceiveType());
            }

            if (query.getPublishUserId() != null) {
                wrapper.eq(SysNotice::getPublishUserId, query.getPublishUserId());
            }

            if (query.getStartTime() != null) {
                wrapper.ge(SysNotice::getCreateTime, query.getStartTime().atStartOfDay());
            }

            if (query.getEndTime() != null) {
                wrapper.le(SysNotice::getCreateTime, query.getEndTime().plusDays(1).atStartOfDay());
            }

            wrapper.orderByDesc(SysNotice::getIsTop);
            wrapper.orderByDesc(SysNotice::getPublishTime);
            wrapper.orderByDesc(SysNotice::getCreateTime);

            IPage<SysNotice> pageResult = sysNoticeMapper.selectPage(page, wrapper);

            List<NoticeVO> voList = pageResult.getRecords().stream()
                    .map(this::convertToVO)
                    .collect(Collectors.toList());

            return Result.success(voList, pageResult.getTotal());
        } catch (Exception e) {
            log.error("分页查询公告列表失败", e);
            throw new BusinessException("分页查询公告列表失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Object> listUserNotice(Long loginUserId) {
        try {
            if (loginUserId == null) {
                throw new BusinessException("登录用户ID不能为空");
            }

            String roleCode = CurrentUserContext.getRoleCode();

            LambdaQueryWrapper<SysNotice> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SysNotice::getPublishStatus, 1);

            if ("SUPPLIER".equals(roleCode) || "SUPPLIER_ADMIN".equals(roleCode)) {
                Long supplierId = CurrentUserContext.getSupplierId();
                if (supplierId != null) {
                    wrapper.and(w -> w
                        .isNull(SysNotice::getNoticeReceiverIds)
                        .or()
                        .apply("FIND_IN_SET({0}, notice_receiver_ids)", supplierId)
                    );
                }
            }

            wrapper.orderByDesc(SysNotice::getIsTop)
                   .orderByDesc(SysNotice::getPublishTime)
                   .orderByDesc(SysNotice::getCreateTime);

            List<SysNotice> allNotices = sysNoticeMapper.selectList(wrapper);

            List<UserNoticeVO> voList = new ArrayList<>();
            for (SysNotice notice : allNotices) {
                UserNoticeVO vo = new UserNoticeVO();
                BeanUtils.copyProperties(notice, vo);

                vo.setMsgTypeDesc(MsgTypeEnum.getByCode(notice.getMsgType()) != null ? MsgTypeEnum.getByCode(notice.getMsgType()).getDesc() : "");
                vo.setReceiveTypeDesc(ReceiveTypeEnum.getByCode(notice.getReceiveType()) != null ? ReceiveTypeEnum.getByCode(notice.getReceiveType()).getDesc() : "");
                vo.setPriorityDesc(PriorityEnum.getByCode(notice.getPriority()) != null ? PriorityEnum.getByCode(notice.getPriority()).getDesc() : "");
                vo.setPublishStatusDesc(PublishStatusEnum.getByCode(notice.getPublishStatus()) != null ? PublishStatusEnum.getByCode(notice.getPublishStatus()).getDesc() : "");

                vo.setReadStatus(0);
                vo.setReadStatusDesc("未读");

                voList.add(vo);
            }

            return Result.success(voList);
        } catch (Exception e) {
            log.error("获取用户公告列表失败", e);
            throw new BusinessException("获取用户公告列表失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<Object> publishNotice(Long id) {
        try {
            if (id == null) {
                throw new BusinessException("公告ID不能为空");
            }

            SysNotice notice = sysNoticeMapper.selectById(id);
            if (notice == null) {
                throw new BusinessException("公告不存在");
            }

            if (notice.getPublishStatus() != 0) {
                throw new BusinessException("仅草稿可发布");
            }

            notice.setPublishStatus(1);
            notice.setPublishTime(LocalDateTime.now());
            notice.setUpdateTime(LocalDateTime.now());
            Long userId = CurrentUserContext.getUserId();
            if (userId != null) {
                notice.setPublishUserId(userId);
                notice.setPublishUserName(CurrentUserContext.getUsername());
            }
            sysNoticeMapper.updateById(notice);

            return Result.success();
        } catch (Exception e) {
            log.error("发布公告失败", e);
            throw new BusinessException("发布公告失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<Object> cancelNotice(Long id) {
        try {
            if (id == null) {
                throw new BusinessException("公告ID不能为空");
            }

            SysNotice notice = sysNoticeMapper.selectById(id);
            if (notice == null) {
                throw new BusinessException("公告不存在");
            }

            if (notice.getPublishStatus() != 1) {
                throw new BusinessException("仅已发布公告可撤销");
            }

            notice.setPublishStatus(2);
            notice.setCancelTime(LocalDateTime.now());
            notice.setUpdateTime(LocalDateTime.now());
            sysNoticeMapper.updateById(notice);

            return Result.success();
        } catch (Exception e) {
            log.error("撤销公告失败", e);
            throw new BusinessException("撤销公告失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Object> countUnreadNotices(Long loginUserId) {
        try {
            if (loginUserId == null) {
                throw new BusinessException("登录用户ID不能为空");
            }

            String roleCode = CurrentUserContext.getRoleCode();

            LambdaQueryWrapper<SysNotice> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SysNotice::getPublishStatus, 1);

            if ("SUPPLIER".equals(roleCode) || "SUPPLIER_ADMIN".equals(roleCode)) {
                Long supplierId = CurrentUserContext.getSupplierId();
                if (supplierId != null) {
                    wrapper.and(w -> w
                        .isNull(SysNotice::getNoticeReceiverIds)
                        .or()
                        .apply("FIND_IN_SET({0}, notice_receiver_ids)", supplierId)
                    );
                }
            }

            long totalCount = sysNoticeMapper.selectCount(wrapper);

            return Result.success(totalCount);
        } catch (Exception e) {
            log.error("获取未读公告数量失败", e);
            throw new BusinessException("获取未读公告数量失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Object> getSupplierList(Integer pageNum, Integer pageSize, String keyword) {
        try {
            LambdaQueryWrapper<SupplierInfo> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SupplierInfo::getStatus, 1);
            wrapper.eq(SupplierInfo::getAuditStatus, 1);
            if (keyword != null && !keyword.trim().isEmpty()) {
                wrapper.like(SupplierInfo::getSupplierName, keyword.trim());
            }
            wrapper.orderByDesc(SupplierInfo::getCreateTime);

            if (pageNum == null) {
                pageNum = 1;
            }
            if (pageSize == null) {
                pageSize = 10;
            }

            Page<SupplierInfo> page = new Page<>(pageNum, pageSize);
            IPage<SupplierInfo> pageResult = supplierInfoMapper.selectPage(page, wrapper);

            List<Map<String, Object>> result = new ArrayList<>();
            for (SupplierInfo supplier : pageResult.getRecords()) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("supplierId", supplier.getSupplierId());
                item.put("supplierName", supplier.getSupplierName());
                result.add(item);
            }

            return Result.success(result, pageResult.getTotal());
        } catch (Exception e) {
            log.error("获取供应商列表失败", e);
            throw new BusinessException("获取供应商列表失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Object> getSupplierNamesByIds(String ids) {
        try {
            if (ids == null || ids.trim().isEmpty()) {
                return Result.success(new ArrayList<>());
            }
            List<String> idList = Arrays.asList(ids.split(","));
            LambdaQueryWrapper<SupplierInfo> wrapper = new LambdaQueryWrapper<>();
            wrapper.in(SupplierInfo::getSupplierId, idList);
            wrapper.eq(SupplierInfo::getStatus, 1);
            wrapper.eq(SupplierInfo::getAuditStatus, 1);
            List<SupplierInfo> suppliers = supplierInfoMapper.selectList(wrapper);

            List<Map<String, Object>> result = new ArrayList<>();
            for (SupplierInfo supplier : suppliers) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("supplierId", supplier.getSupplierId());
                item.put("supplierName", supplier.getSupplierName());
                result.add(item);
            }
            return Result.success(result);
        } catch (Exception e) {
            log.error("根据ID批量查询供应商名称失败", e);
            throw new BusinessException("根据ID批量查询供应商名称失败：" + e.getMessage());
        }
    }

    private List<String> resolveReceiverNames(String noticeReceiverIds) {
        List<String> names = new ArrayList<>();
        if (noticeReceiverIds == null || noticeReceiverIds.trim().isEmpty()) {
            return names;
        }

        String[] idArray = noticeReceiverIds.split(",");
        for (String idStr : idArray) {
            try {
                Long supplierId = Long.parseLong(idStr.trim());
                SupplierInfo supplier = supplierInfoMapper.selectById(supplierId);
                if (supplier != null && supplier.getSupplierName() != null) {
                    names.add(supplier.getSupplierName());
                }
            } catch (NumberFormatException e) {
                log.warn("无效的供应商ID格式: {}", idStr);
            }
        }
        return names;
    }

    private NoticeVO convertToVO(SysNotice notice) {
        NoticeVO vo = new NoticeVO();
        BeanUtils.copyProperties(notice, vo);

        vo.setMsgTypeDesc(MsgTypeEnum.getByCode(notice.getMsgType()) != null ? MsgTypeEnum.getByCode(notice.getMsgType()).getDesc() : "");
        vo.setReceiveTypeDesc(ReceiveTypeEnum.getByCode(notice.getReceiveType()) != null ? ReceiveTypeEnum.getByCode(notice.getReceiveType()).getDesc() : "");
        vo.setPriorityDesc(PriorityEnum.getByCode(notice.getPriority()) != null ? PriorityEnum.getByCode(notice.getPriority()).getDesc() : "");
        vo.setPublishStatusDesc(PublishStatusEnum.getByCode(notice.getPublishStatus()) != null ? PublishStatusEnum.getByCode(notice.getPublishStatus()).getDesc() : "");

        return vo;
    }
}