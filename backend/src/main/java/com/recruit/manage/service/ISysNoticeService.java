package com.recruit.manage.service;

import com.recruit.manage.common.Result;
import com.recruit.manage.dto.NoticeDTO;
import com.recruit.manage.dto.NoticeQuery;
import com.recruit.manage.vo.NoticeVO;
import com.recruit.manage.vo.UserNoticeVO;

import java.util.List;

/**
 * 通知公告Service接口
 * 提供通知公告的完整业务功能
 */
public interface ISysNoticeService {

    /**
     * 新增草稿公告
     * 自动处理指定用户关联数据
     * 
     * @param dto 公告信息
     * @return 操作结果
     */
    Result<Object> saveNotice(NoticeDTO dto);

    /**
     * 修改公告
     * 仅草稿状态允许修改；已发布/已撤销直接抛出异常；同步更新target用户
     * 
     * @param dto 公告信息
     * @return 操作结果
     */
    Result<Object> updateNotice(NoticeDTO dto);

    /**
     * 删除公告
     * 逻辑删除公告，同步删除target关联记录
     * 
     * @param id 公告ID
     * @return 操作结果
     */
    Result<Object> deleteNotice(Long id);

    /**
     * 获取公告详情
     * 单条公告详情，带出接收用户列表
     * 
     * @param id 公告ID
     * @return 公告详情
     */
    Result<Object> getNoticeDetail(Long id);

    /**
     * 分页查询公告列表
     * 管理员后台分页查询所有公告，支持标题、类型、状态、时间筛选
     * 
     * @param query 查询条件
     * @return 分页结果
     */
    Result<Object> listNoticePage(NoticeQuery query);

    /**
     * 获取当前用户可查看公告列表
     * 当前登录用户可查看公告（全体公告+分配的指定公告），关联阅读状态
     * 
     * @param loginUserId 登录用户ID
     * @return 用户公告列表
     */
    Result<Object> listUserNotice(Long loginUserId);

    /**
     * 发布公告
     * 草稿→已发布，自动填充publish_time；校验仅草稿可发布
     * 
     * @param id 公告ID
     * @return 操作结果
     */
    Result<Object> publishNotice(Long id);

    /**
     * 撤销公告
     * 已发布→已撤销，填充cancel_time；已撤销不可重复撤销
     * 
     * @param id 公告ID
     * @return 操作结果
     */
    Result<Object> cancelNotice(Long id);

    /**
     * 获取未读公告数量
     * 
     * @param loginUserId 登录用户ID
     * @return 未读公告数量
     */
    Result<Object> countUnreadNotices(Long loginUserId);

    /**
     * 获取有效供应商列表（分页+搜索）
     *
     * @param pageNum  当前页码
     * @param pageSize 每页条数
     * @param keyword  搜索关键词（供应商名称）
     * @return 供应商列表（id, name）
     */
    Result<Object> getSupplierList(Integer pageNum, Integer pageSize, String keyword);

    /**
     * 根据ID批量查询供应商名称
     *
     * @param ids 供应商ID字符串，多个用英文逗号分隔
     * @return 供应商ID和名称映射列表
     */
    Result<Object> getSupplierNamesByIds(String ids);
}