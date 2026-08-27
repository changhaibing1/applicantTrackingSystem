package com.recruit.manage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.recruit.manage.common.Result;
import com.recruit.manage.entity.SupplierInfo;
import com.recruit.manage.entity.SysNotice;
import com.recruit.manage.entity.SysNoticeTarget;
import com.recruit.manage.entity.SysWarnMsg;
import com.recruit.manage.mapper.SupplierInfoMapper;
import com.recruit.manage.mapper.SysNoticeMapper;
import com.recruit.manage.mapper.SysNoticeTargetMapper;
import com.recruit.manage.service.SysWarnMsgService;
import com.recruit.manage.service.WarnMsgService;
import com.recruit.manage.utils.CurrentUserContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class WarnMsgServiceImpl implements WarnMsgService {

    private final SysWarnMsgService sysWarnMsgService;
    private final SysNoticeMapper sysNoticeMapper;
    private final SysNoticeTargetMapper sysNoticeTargetMapper;
    private final SupplierInfoMapper supplierInfoMapper;

    public WarnMsgServiceImpl(SysWarnMsgService sysWarnMsgService,
                              SysNoticeMapper sysNoticeMapper,
                              SysNoticeTargetMapper sysNoticeTargetMapper,
                              SupplierInfoMapper supplierInfoMapper) {
        this.sysWarnMsgService = sysWarnMsgService;
        this.sysNoticeMapper = sysNoticeMapper;
        this.sysNoticeTargetMapper = sysNoticeTargetMapper;
        this.supplierInfoMapper = supplierInfoMapper;
    }

    @Override
    public Result<Object> getMsgList(Map<String, Object> params) {
        Long userId = CurrentUserContext.getUserId();
        
        int page = params.get("page") != null ? Integer.parseInt(params.get("page").toString()) : 1;
        int size = params.get("size") != null ? Integer.parseInt(params.get("size").toString()) : 10;
        
        LambdaQueryWrapper<SysWarnMsg> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysWarnMsg::getReceiveUserId, userId);
        
        if (params.get("readTag") != null) {
            wrapper.eq(SysWarnMsg::getReadTag, params.get("readTag"));
        }
        
        wrapper.orderByDesc(SysWarnMsg::getCreateTime);
        
        Page<SysWarnMsg> pageObj = new Page<>(page, size);
        IPage<SysWarnMsg> result = sysWarnMsgService.page(pageObj, wrapper);
        
        return Result.success(result.getRecords(), result.getTotal());
    }

    @Override
    @Transactional
    public Result<Object> markAsRead(Long msgId) {
        Long userId = CurrentUserContext.getUserId();
        
        SysWarnMsg msg = sysWarnMsgService.getById(msgId);
        if (msg == null) {
            return Result.fail("消息不存在");
        }
        
        if (!msg.getReceiveUserId().equals(userId)) {
            return Result.fail("无权操作该消息");
        }
        
        msg.setReadTag(1);
        sysWarnMsgService.updateById(msg);
        
        return Result.success("已标记为已读");
    }

    @Override
    @Transactional
    public void sendWarnMsg(Long receiveUserId, String msgTitle, String msgContent, int expireDays) {
        sendWarnMsg(receiveUserId, CurrentUserContext.getSupplierId(), msgTitle, msgContent, expireDays);
    }

    @Override
    @Transactional
    public void sendWarnMsg(Long receiveUserId, Long supplierId, String msgTitle, String msgContent, int expireDays) {
        SysWarnMsg msg = new SysWarnMsg();
        msg.setReceiveUserId(receiveUserId);
        msg.setSupplierId(supplierId);
        msg.setMsgTitle(msgTitle);
        msg.setMsgContent(msgContent);
        msg.setReadTag(0);
        msg.setExpireTime(LocalDateTime.now().plusDays(expireDays));
        msg.setCreateTime(LocalDateTime.now());
        
        sysWarnMsgService.save(msg);
    }

    @Override
    @Transactional
    public void cleanExpiredMsg() {
        LambdaQueryWrapper<SysWarnMsg> wrapper = new LambdaQueryWrapper<>();
        wrapper.lt(SysWarnMsg::getExpireTime, LocalDateTime.now());
        sysWarnMsgService.remove(wrapper);
    }

    @Override
    public int getUnreadCount() {
        Long userId = CurrentUserContext.getUserId();
        
        LambdaQueryWrapper<SysWarnMsg> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysWarnMsg::getReceiveUserId, userId);
        wrapper.eq(SysWarnMsg::getReadTag, 0);
        
        return (int) sysWarnMsgService.count(wrapper);
    }

    @Override
    public int getTotalUnreadCount() {
        try {
            Long userId = CurrentUserContext.getUserId();
            String roleCode = CurrentUserContext.getRoleCode();
            Long supplierId = CurrentUserContext.getSupplierId();

            int noticeUnread = 0;
            int warnUnread = 0;

            LambdaQueryWrapper<SysNotice> noticeWrapper = new LambdaQueryWrapper<>();
            noticeWrapper.eq(SysNotice::getPublishStatus, 1);

            if ("SUPPLIER".equals(roleCode) || "SUPPLIER_ADMIN".equals(roleCode)) {
                if (supplierId != null) {
                    noticeWrapper.and(w -> w
                        .isNull(SysNotice::getNoticeReceiverIds)
                        .or()
                        .eq(SysNotice::getNoticeReceiverIds, "")
                        .or()
                        .apply("FIND_IN_SET({0}, notice_receiver_ids)", supplierId)
                    );
                }
            }

            List<SysNotice> notices = sysNoticeMapper.selectList(noticeWrapper);

            if (!notices.isEmpty()) {
                List<Long> noticeIds = notices.stream().map(SysNotice::getId).collect(Collectors.toList());
                LambdaQueryWrapper<SysNoticeTarget> targetWrapper = new LambdaQueryWrapper<>();
                targetWrapper.eq(SysNoticeTarget::getUserId, userId);
                targetWrapper.in(SysNoticeTarget::getNoticeId, noticeIds);
                targetWrapper.eq(SysNoticeTarget::getReadStatus, 1);
                List<SysNoticeTarget> readTargets = sysNoticeTargetMapper.selectList(targetWrapper);
                Set<Long> readNoticeIds = readTargets.stream().map(SysNoticeTarget::getNoticeId).collect(Collectors.toSet());
                noticeUnread = (int) notices.stream().filter(n -> !readNoticeIds.contains(n.getId())).count();
            }

            LambdaQueryWrapper<SysWarnMsg> warnWrapper = new LambdaQueryWrapper<>();
            warnWrapper.eq(SysWarnMsg::getReceiveUserId, userId);
            warnWrapper.eq(SysWarnMsg::getReadTag, 0);
            warnUnread = (int) sysWarnMsgService.count(warnWrapper);

            return noticeUnread + warnUnread;
        } catch (Exception e) {
            return 0;
        }
    }

    @Override
    public Result<Object> markAllRead(Map<String, Object> params) {
        int totalMarked = 0;
        try {
            Long userId = CurrentUserContext.getUserId();
            String roleCode = CurrentUserContext.getRoleCode();
            Long supplierId = CurrentUserContext.getSupplierId();

            String msgType = params.get("msgType") != null ? params.get("msgType").toString() : null;
            String keyword = params.get("keyword") != null ? params.get("keyword").toString() : null;
            String startTime = params.get("startTime") != null ? params.get("startTime").toString() : null;
            String endTime = params.get("endTime") != null ? params.get("endTime").toString() : null;

            if (!"2".equals(msgType)) {
                LambdaQueryWrapper<SysNotice> noticeWrapper = new LambdaQueryWrapper<>();
                noticeWrapper.eq(SysNotice::getPublishStatus, 1);

                if ("SUPPLIER".equals(roleCode) || "SUPPLIER_ADMIN".equals(roleCode)) {
                    if (supplierId != null) {
                        noticeWrapper.and(w -> w
                            .isNull(SysNotice::getNoticeReceiverIds)
                            .or()
                            .eq(SysNotice::getNoticeReceiverIds, "")
                            .or()
                            .apply("FIND_IN_SET({0}, notice_receiver_ids)", supplierId)
                        );
                    }
                }

                if (keyword != null && !keyword.trim().isEmpty()) {
                    noticeWrapper.like(SysNotice::getTitle, keyword.trim());
                }
                if (startTime != null && !startTime.trim().isEmpty()) {
                    noticeWrapper.ge(SysNotice::getCreateTime, LocalDateTime.parse(startTime + "T00:00:00"));
                }
                if (endTime != null && !endTime.trim().isEmpty()) {
                    noticeWrapper.le(SysNotice::getCreateTime, LocalDateTime.parse(endTime + "T23:59:59"));
                }

                List<SysNotice> notices = sysNoticeMapper.selectList(noticeWrapper);

                for (SysNotice notice : notices) {
                    LambdaQueryWrapper<SysNoticeTarget> targetWrapper = new LambdaQueryWrapper<>();
                    targetWrapper.eq(SysNoticeTarget::getNoticeId, notice.getId());
                    targetWrapper.eq(SysNoticeTarget::getUserId, userId);
                    SysNoticeTarget target = sysNoticeTargetMapper.selectOne(targetWrapper);

                    if (target == null) {
                        target = new SysNoticeTarget();
                        target.setNoticeId(notice.getId());
                        target.setUserId(userId);
                        target.setReadStatus(1);
                        target.setReadTime(LocalDateTime.now());
                        target.setCreateTime(LocalDateTime.now());
                        sysNoticeTargetMapper.insert(target);
                    } else {
                        if (target.getReadStatus() == null || target.getReadStatus() == 0) {
                            target.setReadStatus(1);
                            target.setReadTime(LocalDateTime.now());
                            sysNoticeTargetMapper.updateById(target);
                        }
                    }
                    totalMarked++;
                }
            }

            if (!"1".equals(msgType)) {
                LambdaQueryWrapper<SysWarnMsg> warnWrapper = new LambdaQueryWrapper<>();
                warnWrapper.eq(SysWarnMsg::getReceiveUserId, userId);
                warnWrapper.eq(SysWarnMsg::getReadTag, 0);

                if (keyword != null && !keyword.trim().isEmpty()) {
                    warnWrapper.like(SysWarnMsg::getMsgTitle, keyword.trim());
                }
                if (startTime != null && !startTime.trim().isEmpty()) {
                    warnWrapper.ge(SysWarnMsg::getCreateTime, LocalDateTime.parse(startTime + "T00:00:00"));
                }
                if (endTime != null && !endTime.trim().isEmpty()) {
                    warnWrapper.le(SysWarnMsg::getCreateTime, LocalDateTime.parse(endTime + "T23:59:59"));
                }

                long unreadCount = sysWarnMsgService.count(warnWrapper);
                if (unreadCount > 0) {
                    SysWarnMsg updateMsg = new SysWarnMsg();
                    updateMsg.setReadTag(1);
                    sysWarnMsgService.update(updateMsg, warnWrapper);
                    totalMarked += (int) unreadCount;
                }
            }

            return Result.success("已将 " + totalMarked + " 条消息标记为已读");
        } catch (Exception e) {
            return Result.fail("批量标记已读失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Object> getAggregateMsgList(Map<String, Object> params) {
        try {
            Long userId = CurrentUserContext.getUserId();
            String roleCode = CurrentUserContext.getRoleCode();
            Long supplierId = CurrentUserContext.getSupplierId();

            int pageNum = params.get("pageNum") != null ? Integer.parseInt(params.get("pageNum").toString()) : 1;
            int pageSize = params.get("pageSize") != null ? Integer.parseInt(params.get("pageSize").toString()) : 10;
            String msgType = params.get("msgType") != null ? params.get("msgType").toString() : null;
            String keyword = params.get("keyword") != null ? params.get("keyword").toString() : null;
            String startTime = params.get("startTime") != null ? params.get("startTime").toString() : null;
            String endTime = params.get("endTime") != null ? params.get("endTime").toString() : null;

            List<Map<String, Object>> allMessages = new ArrayList<>();

            if (!"2".equals(msgType)) {
                LambdaQueryWrapper<SysNotice> noticeWrapper = new LambdaQueryWrapper<>();
                noticeWrapper.eq(SysNotice::getPublishStatus, 1);

                if ("SUPPLIER".equals(roleCode) || "SUPPLIER_ADMIN".equals(roleCode)) {
                    if (supplierId != null) {
                        noticeWrapper.and(w -> w
                            .isNull(SysNotice::getNoticeReceiverIds)
                            .or()
                            .eq(SysNotice::getNoticeReceiverIds, "")
                            .or()
                            .apply("FIND_IN_SET({0}, notice_receiver_ids)", supplierId)
                        );
                    }
                }

                if (keyword != null && !keyword.trim().isEmpty()) {
                    noticeWrapper.like(SysNotice::getTitle, keyword.trim());
                }
                if (startTime != null && !startTime.trim().isEmpty()) {
                    noticeWrapper.ge(SysNotice::getCreateTime, LocalDateTime.parse(startTime + "T00:00:00"));
                }
                if (endTime != null && !endTime.trim().isEmpty()) {
                    noticeWrapper.le(SysNotice::getCreateTime, LocalDateTime.parse(endTime + "T23:59:59"));
                }

                noticeWrapper.orderByDesc(SysNotice::getCreateTime);
                List<SysNotice> notices = sysNoticeMapper.selectList(noticeWrapper);

                Set<Long> readNoticeIds = new HashSet<>();
                if (!notices.isEmpty()) {
                    List<Long> noticeIds = notices.stream().map(SysNotice::getId).collect(Collectors.toList());
                    LambdaQueryWrapper<SysNoticeTarget> targetWrapper = new LambdaQueryWrapper<>();
                    targetWrapper.eq(SysNoticeTarget::getUserId, userId);
                    targetWrapper.in(SysNoticeTarget::getNoticeId, noticeIds);
                    targetWrapper.eq(SysNoticeTarget::getReadStatus, 1);
                    List<SysNoticeTarget> readTargets = sysNoticeTargetMapper.selectList(targetWrapper);
                    readNoticeIds = readTargets.stream().map(SysNoticeTarget::getNoticeId).collect(Collectors.toSet());
                }

                Map<String, String> supplierNameMap = new HashMap<>();
                Set<String> allSupplierIdStrs = new HashSet<>();
                for (SysNotice notice : notices) {
                    if (notice.getNoticeReceiverIds() != null && !notice.getNoticeReceiverIds().isEmpty()) {
                        String[] ids = notice.getNoticeReceiverIds().split(",");
                        for (String id : ids) {
                            String trimmed = id.trim();
                            if (!trimmed.isEmpty()) {
                                allSupplierIdStrs.add(trimmed);
                            }
                        }
                    }
                }
                if (!allSupplierIdStrs.isEmpty()) {
                    try {
                        List<Long> supplierIdList = allSupplierIdStrs.stream()
                                .map(Long::parseLong).collect(Collectors.toList());
                        LambdaQueryWrapper<SupplierInfo> supplierWrapper = new LambdaQueryWrapper<>();
                        supplierWrapper.in(SupplierInfo::getSupplierId, supplierIdList);
                        List<SupplierInfo> suppliers = supplierInfoMapper.selectList(supplierWrapper);
                        for (SupplierInfo s : suppliers) {
                            supplierNameMap.put(String.valueOf(s.getSupplierId()), s.getSupplierName());
                        }
                    } catch (Exception ignored) {
                    }
                }

                DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                for (SysNotice notice : notices) {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("id", notice.getId());
                    item.put("type", 1);
                    item.put("typeName", "通知公告");
                    item.put("title", notice.getTitle());
                    item.put("content", notice.getContent());
                    item.put("notice_attachment", notice.getAttachment());
                    item.put("createTime", notice.getCreateTime() != null ? notice.getCreateTime().format(fmt) : "");
                    item.put("rawCreateTime", notice.getCreateTime());
                    item.put("readTag", readNoticeIds.contains(notice.getId()) ? 1 : 0);
                    item.put("sourceId", notice.getId());

                    List<String> receiverNames = new ArrayList<>();
                    if (notice.getNoticeReceiverIds() != null && !notice.getNoticeReceiverIds().isEmpty()) {
                        String[] ids = notice.getNoticeReceiverIds().split(",");
                        for (String id : ids) {
                            String name = supplierNameMap.get(id.trim());
                            if (name != null) {
                                receiverNames.add(name);
                            }
                        }
                    }
                    item.put("receiverNames", receiverNames);

                    allMessages.add(item);
                }
            }

            if (!"1".equals(msgType)) {
                LambdaQueryWrapper<SysWarnMsg> warnWrapper = new LambdaQueryWrapper<>();
                warnWrapper.eq(SysWarnMsg::getReceiveUserId, userId);

                if (keyword != null && !keyword.trim().isEmpty()) {
                    warnWrapper.like(SysWarnMsg::getMsgTitle, keyword.trim());
                }
                if (startTime != null && !startTime.trim().isEmpty()) {
                    warnWrapper.ge(SysWarnMsg::getCreateTime, LocalDateTime.parse(startTime + "T00:00:00"));
                }
                if (endTime != null && !endTime.trim().isEmpty()) {
                    warnWrapper.le(SysWarnMsg::getCreateTime, LocalDateTime.parse(endTime + "T23:59:59"));
                }

                warnWrapper.orderByDesc(SysWarnMsg::getCreateTime);
                List<SysWarnMsg> warnMsgs = sysWarnMsgService.list(warnWrapper);

                DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                for (SysWarnMsg msg : warnMsgs) {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("id", msg.getMsgId());
                    item.put("type", 2);
                    item.put("typeName", "预警消息");
                    item.put("title", msg.getMsgTitle());
                    item.put("content", msg.getMsgContent());
                    item.put("createTime", msg.getCreateTime() != null ? msg.getCreateTime().format(fmt) : "");
                    item.put("rawCreateTime", msg.getCreateTime());
                    item.put("readTag", msg.getReadTag() != null ? msg.getReadTag() : 0);
                    item.put("sourceId", msg.getMsgId());
                    allMessages.add(item);
                }
            }

            allMessages.sort((a, b) -> {
                LocalDateTime ta = (LocalDateTime) a.get("rawCreateTime");
                LocalDateTime tb = (LocalDateTime) b.get("rawCreateTime");
                if (ta == null && tb == null) return 0;
                if (ta == null) return 1;
                if (tb == null) return -1;
                return tb.compareTo(ta);
            });

            long total = allMessages.size();
            int fromIndex = (pageNum - 1) * pageSize;
            int toIndex = Math.min(fromIndex + pageSize, (int) total);
            List<Map<String, Object>> pageList;
            if (fromIndex >= total) {
                pageList = new ArrayList<>();
            } else {
                pageList = allMessages.subList(fromIndex, toIndex);
            }

            for (Map<String, Object> item : pageList) {
                item.remove("rawCreateTime");
            }

            return Result.success(pageList, total);
        } catch (Exception e) {
            return Result.fail("获取聚合消息列表失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<Object> markAggregateRead(Integer type, Long id) {
        try {
            Long userId = CurrentUserContext.getUserId();
            if (type == 1) {
                SysNotice notice = sysNoticeMapper.selectById(id);
                if (notice == null) {
                    return Result.fail("公告不存在");
                }
                if (notice.getPublishStatus() == null || notice.getPublishStatus() != 1) {
                    return Result.fail("公告未发布，无权查看");
                }

                String roleCode = CurrentUserContext.getRoleCode();
                Long supplierId = CurrentUserContext.getSupplierId();
                if ("SUPPLIER".equals(roleCode) || "SUPPLIER_ADMIN".equals(roleCode)) {
                    if (supplierId != null && notice.getNoticeReceiverIds() != null && !notice.getNoticeReceiverIds().isEmpty()) {
                        if (!notice.getNoticeReceiverIds().contains(String.valueOf(supplierId))) {
                            return Result.fail("无权查看该公告");
                        }
                    }
                }

                LambdaQueryWrapper<SysNoticeTarget> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(SysNoticeTarget::getNoticeId, id);
                wrapper.eq(SysNoticeTarget::getUserId, userId);
                SysNoticeTarget target = sysNoticeTargetMapper.selectOne(wrapper);
                if (target == null) {
                    target = new SysNoticeTarget();
                    target.setNoticeId(id);
                    target.setUserId(userId);
                    target.setReadStatus(1);
                    target.setReadTime(LocalDateTime.now());
                    target.setCreateTime(LocalDateTime.now());
                    sysNoticeTargetMapper.insert(target);
                } else {
                    target.setReadStatus(1);
                    target.setReadTime(LocalDateTime.now());
                    sysNoticeTargetMapper.updateById(target);
                }
                return Result.success("已标记为已读");
            } else if (type == 2) {
                SysWarnMsg msg = sysWarnMsgService.getById(id);
                if (msg == null) {
                    return Result.fail("消息不存在");
                }
                if (!msg.getReceiveUserId().equals(userId)) {
                    return Result.fail("无权操作该消息");
                }
                msg.setReadTag(1);
                sysWarnMsgService.updateById(msg);
                return Result.success("已标记为已读");
            }
            return Result.fail("未知消息类型");
        } catch (Exception e) {
            return Result.fail("标记已读失败：" + e.getMessage());
        }
    }
}