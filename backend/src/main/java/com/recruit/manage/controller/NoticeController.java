package com.recruit.manage.controller;

import com.recruit.manage.annotation.RequirePermission;
import com.recruit.manage.common.Result;
import com.recruit.manage.dto.NoticeDTO;
import com.recruit.manage.dto.NoticeQuery;
import com.recruit.manage.entity.SysNotice;
import com.recruit.manage.mapper.SysNoticeMapper;
import com.recruit.manage.service.FileService;
import com.recruit.manage.service.ISysNoticeService;
import com.recruit.manage.service.ISysNoticeTargetService;
import com.recruit.manage.utils.CurrentUserContext;
import com.recruit.manage.vo.NoticeVO;
import com.recruit.manage.vo.UserNoticeVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;

/**
 * 通知公告管理控制器
 * 
 * 对应API文档模块，提供通知公告的完整管理接口：
 * 
 * 管理员接口（甲方超级管理员/普通管理员）：
 * 1. 新增公告草稿 - POST /api/system/notice/add
 * 2. 修改草稿公告 - PUT /api/system/notice/update
 * 3. 逻辑删除公告 - DELETE /api/system/notice/delete/{id}
 * 4. 获取公告详情 - GET /api/system/notice/get/{id}
 * 5. 管理员后台分页列表 - GET /api/system/notice/page
 * 6. 发布草稿公告 - PUT /api/system/notice/publish/{id}
 * 7. 撤销已发布公告 - PUT /api/system/notice/cancel/{id}
 * 
 * 用户接口（所有登录用户）：
 * 8. 当前登录用户可查看公告列表 - GET /api/system/notice/user/list
 * 9. 用户标记公告已读 - PUT /api/system/notice/read/{noticeId}
 * 
 * 权限控制：
 * - 甲方超级管理员/普通管理员：拥有全部操作权限
 * - 供应商账号：仅可调用用户查看公告、标记已读接口
 * 
 * @author recruit
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/system/notice")
@Validated
public class NoticeController {

    private final ISysNoticeService sysNoticeService;
    private final ISysNoticeTargetService sysNoticeTargetService;
    private final FileService fileService;
    private final SysNoticeMapper sysNoticeMapper;

    public NoticeController(ISysNoticeService sysNoticeService, ISysNoticeTargetService sysNoticeTargetService, FileService fileService, SysNoticeMapper sysNoticeMapper) {
        this.sysNoticeService = sysNoticeService;
        this.sysNoticeTargetService = sysNoticeTargetService;
        this.fileService = fileService;
        this.sysNoticeMapper = sysNoticeMapper;
    }

    /**
     * 新增公告草稿
     * 
     * 权限要求：甲方超级管理员/普通管理员
     * 供应商账号调用返回403无权限
     * 
     * @param dto 公告信息
     * @return 操作结果
     */
    @PostMapping("/add")
    @RequirePermission("notice:add")
    public Result<Object> addNotice(@Valid @RequestBody NoticeDTO dto) {
        try {
            return sysNoticeService.saveNotice(dto);
        } catch (Exception e) {
            log.error("新增公告草稿失败", e);
            return Result.fail("新增公告草稿失败：" + e.getMessage());
        }
    }

    /**
     * 修改草稿公告
     * 
     * 权限要求：甲方超级管理员/普通管理员
     * 供应商账号调用返回403无权限
     * 
     * @param dto 公告信息
     * @return 操作结果
     */
    @PutMapping("/update")
    @RequirePermission("notice:update")
    public Result<Object> updateNotice(@Valid @RequestBody NoticeDTO dto) {
        try {
            return sysNoticeService.updateNotice(dto);
        } catch (Exception e) {
            log.error("修改草稿公告失败", e);
            return Result.fail("修改草稿公告失败：" + e.getMessage());
        }
    }

    /**
     * 逻辑删除公告
     * 
     * 权限要求：甲方超级管理员/普通管理员
     * 供应商账号调用返回403无权限
     * 
     * @param id 公告ID
     * @return 操作结果
     */
    @DeleteMapping("/delete/{id}")
    @RequirePermission("notice:delete")
    public Result<Object> deleteNotice(@PathVariable @NotNull Long id) {
        try {
            return sysNoticeService.deleteNotice(id);
        } catch (Exception e) {
            log.error("逻辑删除公告失败", e);
            return Result.fail("逻辑删除公告失败：" + e.getMessage());
        }
    }

    /**
     * 获取公告详情
     * 
     * 权限要求：甲方超级管理员/普通管理员
     * 供应商账号调用返回403无权限
     * 
     * @param id 公告ID
     * @return 公告详情
     */
    @GetMapping("/get/{id}")
    @RequirePermission("notice:get")
    public Result<Object> getNoticeDetail(@PathVariable @NotNull Long id) {
        try {
            return sysNoticeService.getNoticeDetail(id);
        } catch (Exception e) {
            log.error("获取公告详情失败", e);
            return Result.fail("获取公告详情失败：" + e.getMessage());
        }
    }

    /**
     * 管理员后台分页列表
     * 
     * 权限要求：甲方超级管理员/普通管理员
     * 供应商账号调用返回403无权限
     * 
     * @param query 查询条件
     * @return 分页结果
     */
    @GetMapping("/page")
    @RequirePermission("notice:page")
    public Result<Object> listNoticePage(@Valid NoticeQuery query) {
        try {
            return sysNoticeService.listNoticePage(query);
        } catch (Exception e) {
            log.error("管理员后台分页列表查询失败", e);
            return Result.fail("管理员后台分页列表查询失败：" + e.getMessage());
        }
    }

    /**
     * 当前登录用户可查看公告列表
     * 
     * 权限要求：所有登录用户（包括供应商）
     * 返回用户可见的公告列表，携带未读标记
     * 
     * @return 用户公告列表
     */
    @GetMapping("/user/list")
    public Result<Object> listUserNotice() {
        try {
            Long userId = CurrentUserContext.getUserId();
            if (userId == null) {
                return Result.unauth();
            }
            return sysNoticeService.listUserNotice(userId);
        } catch (Exception e) {
            log.error("获取用户公告列表失败", e);
            return Result.fail("获取用户公告列表失败：" + e.getMessage());
        }
    }

    /**
     * 发布草稿公告
     * 
     * 权限要求：甲方超级管理员/普通管理员
     * 供应商账号调用返回403无权限
     * 
     * @param id 公告ID
     * @return 操作结果
     */
    @PutMapping("/publish/{id}")
    @RequirePermission("notice:publish")
    public Result<Object> publishNotice(@PathVariable @NotNull Long id) {
        try {
            return sysNoticeService.publishNotice(id);
        } catch (Exception e) {
            log.error("发布草稿公告失败", e);
            return Result.fail("发布草稿公告失败：" + e.getMessage());
        }
    }

    /**
     * 撤销已发布公告
     * 
     * 权限要求：甲方超级管理员/普通管理员
     * 供应商账号调用返回403无权限
     * 
     * @param id 公告ID
     * @return 操作结果
     */
    @PutMapping("/cancel/{id}")
    @RequirePermission("notice:cancel")
    public Result<Object> cancelNotice(@PathVariable @NotNull Long id) {
        try {
            return sysNoticeService.cancelNotice(id);
        } catch (Exception e) {
            log.error("撤销已发布公告失败", e);
            return Result.fail("撤销已发布公告失败：" + e.getMessage());
        }
    }

    /**
     * 用户标记公告已读
     * 
     * 权限要求：所有登录用户（包括供应商）
     * 用户查看公告详情后调用此接口标记已读
     * 
     * @param noticeId 公告ID
     * @return 操作结果
     */
    @PutMapping("/read/{noticeId}")
    public Result<Object> readNotice(@PathVariable @NotNull Long noticeId) {
        try {
            Long userId = CurrentUserContext.getUserId();
            if (userId == null) {
                return Result.unauth();
            }
            return sysNoticeTargetService.readNotice(noticeId, userId);
        } catch (Exception e) {
            log.error("用户标记公告已读失败", e);
            return Result.fail("用户标记公告已读失败：" + e.getMessage());
        }
    }

    /**
     * 获取未读公告数量
     * 
     * 权限要求：所有登录用户（包括供应商）
     * 用于前端显示未读消息数量
     * 
     * @return 未读公告数量
     */
    @GetMapping("/unread/count")
    public Result<Object> countUnreadNotices() {
        try {
            Long userId = CurrentUserContext.getUserId();
            if (userId == null) {
                return Result.unauth();
            }
            return sysNoticeService.countUnreadNotices(userId);
        } catch (Exception e) {
            log.error("获取未读公告数量失败", e);
            return Result.fail("获取未读公告数量失败：" + e.getMessage());
        }
    }

    /**
     * 获取有效供应商列表（用于通知公告的指定用户选择）
     * 支持分页和名称搜索
     *
     * 权限要求：甲方超级管理员/普通管理员
     * 返回状态正常且审核通过的供应商列表
     *
     * @param pageNum  当前页码，默认1
     * @param pageSize 每页条数，默认10
     * @param keyword  搜索关键词（供应商名称）
     * @return 供应商列表
     */
    @GetMapping("/suppliers")
    @RequirePermission("notice:page")
    public Result<Object> getSupplierList(
            @RequestParam(value = "pageNum", required = false) Integer pageNum,
            @RequestParam(value = "pageSize", required = false) Integer pageSize,
            @RequestParam(value = "keyword", required = false) String keyword) {
        try {
            return sysNoticeService.getSupplierList(pageNum, pageSize, keyword);
        } catch (Exception e) {
            log.error("获取供应商列表失败", e);
            return Result.fail("获取供应商列表失败：" + e.getMessage());
        }
    }

    /**
     * 根据ID批量查询供应商名称（用于编辑回显）
     *
     * @param ids 供应商ID字符串，多个用英文逗号分隔
     * @return 供应商ID和名称映射列表
     */
    @GetMapping("/suppliers/names")
    @RequirePermission("notice:page")
    public Result<Object> getSupplierNamesByIds(
            @RequestParam(value = "ids", required = false) String ids) {
        try {
            return sysNoticeService.getSupplierNamesByIds(ids);
        } catch (Exception e) {
            log.error("批量查询供应商名称失败", e);
            return Result.fail("批量查询供应商名称失败：" + e.getMessage());
        }
    }

    @PostMapping("/upload")
    @RequirePermission("notice:add")
    public Result<Object> uploadAttachment(@RequestParam("file") MultipartFile file) {
        try {
            String url = fileService.uploadFile(file, "notice");
            return Result.success(url);
        } catch (Exception e) {
            log.error("附件上传失败", e);
            return Result.fail("附件上传失败：" + e.getMessage());
        }
    }

    @GetMapping("/download")
    public void downloadAttachment(@RequestParam String fileUrl,
                                    @RequestParam(required = false) String fileName,
                                    @RequestParam(required = false) Long noticeId,
                                    HttpServletResponse response) {
        try {
            String roleCode = CurrentUserContext.getRoleCode();
            boolean isAdmin = "SUPER_ADMIN".equals(roleCode) || "ADMIN".equals(roleCode);

            if (!isAdmin && noticeId != null) {
                SysNotice notice = sysNoticeMapper.selectById(noticeId);
                if (notice == null) {
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"code\":404,\"msg\":\"公告不存在\"}");
                    return;
                }
                if (notice.getPublishStatus() == null || notice.getPublishStatus() != 1) {
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"code\":403,\"msg\":\"公告未发布，无权下载\"}");
                    return;
                }
                Long supplierId = CurrentUserContext.getSupplierId();
                if (supplierId != null && notice.getNoticeReceiverIds() != null && !notice.getNoticeReceiverIds().isEmpty()) {
                    if (!notice.getNoticeReceiverIds().contains(String.valueOf(supplierId))) {
                        response.setContentType("application/json;charset=UTF-8");
                        response.getWriter().write("{\"code\":403,\"msg\":\"无权下载该公告的附件\"}");
                        return;
                    }
                }
            }

            fileService.downloadFile(fileUrl, fileName, response);
        } catch (Exception e) {
            log.error("附件下载失败", e);
            try {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":500,\"msg\":\"下载失败：" + e.getMessage() + "\"}");
            } catch (Exception ignored) {
            }
        }
    }
}