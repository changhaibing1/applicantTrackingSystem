package com.recruit.manage.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.recruit.manage.annotation.RequirePermission;
import com.recruit.manage.common.Result;
import com.recruit.manage.service.PermissionService;
import com.recruit.manage.utils.CurrentUserContext;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.PrintWriter;

/**
 * 按钮权限校验拦截器
 * 
 * 拦截所有带有@RequirePermission注解的Controller方法，进行按钮级权限校验。
 * 当用户没有对应的权限标识时，返回403无权限错误。
 * 
 * 工作流程：
 * 1. 检查请求的处理方法是否带有@RequirePermission注解
 * 2. 如果有注解，获取注解中配置的权限标识
 * 3. 检查当前用户是否具有该权限
 * 4. 如果有权限，允许请求继续执行；如果无权限，返回403错误
 * 
 * 特殊处理：
 * - 超级管理员自动通过所有权限校验（可通过allowSuperAdmin=false禁用）
 * - 未登录用户直接返回401未登录错误
 * 
 * @author recruit
 * @since 1.0.0
 */
@Component
public class PermissionInterceptor implements HandlerInterceptor {

    @Resource
    private PermissionService permissionService;

    @Resource
    private ObjectMapper objectMapper;

    /**
     * 响应内容类型
     */
    private static final String CONTENT_TYPE = "application/json;charset=utf-8";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;
        RequirePermission requirePermission = handlerMethod.getMethodAnnotation(RequirePermission.class);

        if (requirePermission == null) {
            return true;
        }

        if (CurrentUserContext.getUserId() == null) {
            sendResponse(response, Result.unauth(), HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        }

        try {
            String permission = requirePermission.value();
            boolean allowSuperAdmin = requirePermission.allowSuperAdmin();

            if (allowSuperAdmin && CurrentUserContext.isSuperAdmin()) {
                return true;
            }

            if (!permissionService.hasPermission(permission)) {
                sendResponse(response, Result.forbidden(), HttpServletResponse.SC_FORBIDDEN);
                return false;
            }

            return true;
        } catch (Exception e) {
            sendResponse(response, Result.fail("权限校验异常：" + e.getMessage()), HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            return false;
        }
    }

    private void sendResponse(HttpServletResponse response, Result<Object> result, int statusCode) {
        response.setStatus(statusCode);
        response.setContentType(CONTENT_TYPE);
        response.setCharacterEncoding("UTF-8");
        try (PrintWriter writer = response.getWriter()) {
            writer.write(objectMapper.writeValueAsString(result));
            writer.flush();
        } catch (Exception e) {
            // 忽略异常
        }
    }
}
