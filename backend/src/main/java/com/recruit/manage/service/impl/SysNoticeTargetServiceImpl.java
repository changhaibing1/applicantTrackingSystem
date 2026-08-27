package com.recruit.manage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.recruit.manage.common.BusinessException;
import com.recruit.manage.common.Result;
import com.recruit.manage.entity.SysNoticeTarget;
import com.recruit.manage.entity.SysUser;
import com.recruit.manage.mapper.SysNoticeTargetMapper;
import com.recruit.manage.mapper.SysUserMapper;
import com.recruit.manage.service.ISysNoticeTargetService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 公告接收用户关联Service实现类
 */
@Slf4j
@Service
public class SysNoticeTargetServiceImpl implements ISysNoticeTargetService {

    private final SysNoticeTargetMapper sysNoticeTargetMapper;
    private final SysUserMapper sysUserMapper;

    public SysNoticeTargetServiceImpl(SysNoticeTargetMapper sysNoticeTargetMapper, SysUserMapper sysUserMapper) {
        this.sysNoticeTargetMapper = sysNoticeTargetMapper;
        this.sysUserMapper = sysUserMapper;
    }

    @Override
    @Transactional
    public Result<Object> batchSaveTarget(Long noticeId, List<Long> userIdList) {
        try {
            if (noticeId == null) {
                throw new BusinessException("公告ID不能为空");
            }

            if (userIdList == null || userIdList.isEmpty()) {
                throw new BusinessException("接收用户列表不能为空");
            }

            List<SysNoticeTarget> targetList = new ArrayList<>();
            for (Long userId : userIdList) {
                SysNoticeTarget target = new SysNoticeTarget();
                target.setNoticeId(noticeId);
                target.setUserId(userId);
                target.setReadStatus(0);
                target.setCreateTime(LocalDateTime.now());
                targetList.add(target);
            }

            for (SysNoticeTarget target : targetList) {
                sysNoticeTargetMapper.insert(target);
            }

            return Result.success();
        } catch (Exception e) {
            log.error("批量新增接收用户失败", e);
            throw new BusinessException("批量新增接收用户失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<Object> deleteByNoticeId(Long noticeId) {
        try {
            if (noticeId == null) {
                throw new BusinessException("公告ID不能为空");
            }

            LambdaQueryWrapper<SysNoticeTarget> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SysNoticeTarget::getNoticeId, noticeId);
            sysNoticeTargetMapper.delete(wrapper);

            return Result.success();
        } catch (Exception e) {
            log.error("删除公告关联用户失败", e);
            throw new BusinessException("删除公告关联用户失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<Object> readNotice(Long noticeId, Long userId) {
        try {
            if (noticeId == null || userId == null) {
                throw new BusinessException("公告ID和用户ID不能为空");
            }

            LambdaQueryWrapper<SysNoticeTarget> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SysNoticeTarget::getNoticeId, noticeId);
            wrapper.eq(SysNoticeTarget::getUserId, userId);
            SysNoticeTarget target = sysNoticeTargetMapper.selectOne(wrapper);

            if (target == null) {
                throw new BusinessException("未找到公告接收记录");
            }

            target.setReadStatus(1);
            target.setReadTime(LocalDateTime.now());
            sysNoticeTargetMapper.updateById(target);

            return Result.success();
        } catch (Exception e) {
            log.error("标记公告已读失败", e);
            throw new BusinessException("标记公告已读失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Object> getTargetUsersByNoticeId(Long noticeId) {
        try {
            if (noticeId == null) {
                throw new BusinessException("公告ID不能为空");
            }

            LambdaQueryWrapper<SysNoticeTarget> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SysNoticeTarget::getNoticeId, noticeId);
            wrapper.orderByDesc(SysNoticeTarget::getCreateTime);
            List<SysNoticeTarget> targetList = sysNoticeTargetMapper.selectList(wrapper);

            return Result.success(targetList);
        } catch (Exception e) {
            log.error("获取公告接收用户列表失败", e);
            throw new BusinessException("获取公告接收用户列表失败：" + e.getMessage());
        }
    }

    @Override
    public boolean hasPermission(Long noticeId, Long userId) {
        try {
            LambdaQueryWrapper<SysNoticeTarget> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SysNoticeTarget::getNoticeId, noticeId);
            wrapper.eq(SysNoticeTarget::getUserId, userId);
            return sysNoticeTargetMapper.selectCount(wrapper) > 0;
        } catch (Exception e) {
            log.error("检查用户权限失败", e);
            return false;
        }
    }
}