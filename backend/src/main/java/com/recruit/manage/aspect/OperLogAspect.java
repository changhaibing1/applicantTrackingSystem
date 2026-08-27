package com.recruit.manage.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.recruit.manage.annotation.OperLog;
import com.recruit.manage.entity.SysOperLog;
import com.recruit.manage.service.SysOperLogService;
import com.recruit.manage.utils.CurrentUserContext;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 操作日志AOP切面
 * 对应API文档模块10，全局拦截所有增删改查、登录、导入导出、账号操作
 * 
 * 拦截逻辑：
 * 1. 拦截所有Controller方法
 * 2. 获取操作前数据（请求参数）
 * 3. 执行目标方法
 * 4. 获取操作后数据（响应结果）
 * 5. 自动识别操作类型（根据请求方法和URL）
 * 6. 异步保存操作日志
 * 
 * 日志字段：
 * - operUserId: 操作人ID
 * - operUsername: 操作人账号
 * - operIp: 操作IP
 * - operType: 操作类型（登录/新增/修改/删除/查询/导入/导出）
 * - operContent: 操作描述
 * - beforeData: 变更前JSON
 * - afterData: 变更后JSON
 * - createTime: 操作时间
 */
@Aspect
@Component
public class OperLogAspect {

    private static final Logger logger = LoggerFactory.getLogger(OperLogAspect.class);

    private final SysOperLogService sysOperLogService;
    private final ObjectMapper objectMapper;

    public OperLogAspect(SysOperLogService sysOperLogService, ObjectMapper objectMapper) {
        this.sysOperLogService = sysOperLogService;
        this.objectMapper = objectMapper;
    }

    /**
     * 拦截所有Controller方法，记录操作日志
     * 
     * @param joinPoint 切点
     * @return 目标方法返回值
     * @throws Throwable 异常
     */
    @Around("execution(* com.recruit.manage.controller..*.*(..))")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        HttpServletRequest request = getRequest();
        if (request != null && shouldSkipLogging(request.getRequestURI())) {
            return joinPoint.proceed();
        }

        long startTime = System.currentTimeMillis();
        
        SysOperLog operLog = new SysOperLog();
        operLog.setCreateTime(LocalDateTime.now());

        String beforeData = "";
        String afterData = "";

        try {
            String requestMethod = request.getMethod();
            String requestUri = request.getRequestURI();

            String operType = determineOperType(requestMethod, requestUri);
            String operModule = determineOperModule(requestUri);
            String operContent = buildOperContent(joinPoint, operType, requestUri);

            operLog.setOperType(operType);
            operLog.setOperModule(operModule);
            operLog.setOperContent(operContent);
            operLog.setOperIp(getClientIp(request));

            fillUserInfo(operLog);

            beforeData = getRequestParams(joinPoint);
            operLog.setBeforeData(beforeData);

            logger.debug("操作日志 - 模块: {}, 类型: {}, 描述: {}, IP: {}, 参数: {}", 
                    operModule, operType, operContent, operLog.getOperIp(), beforeData);

            Object result = joinPoint.proceed();

            afterData = getResponseData(result);
            operLog.setAfterData(afterData);
            operLog.setOperResult("成功");

            long duration = System.currentTimeMillis() - startTime;
            logger.debug("操作日志 - 完成耗时: {}ms, 响应: {}", duration, afterData);

            return result;

        } catch (Throwable e) {
            operLog.setOperResult("失败");
            operLog.setErrorMsg(e.toString());
            logger.error("操作日志记录失败", e);
            throw e;
        } finally {
            saveOperLogAsync(operLog);
        }
    }

    private boolean shouldSkipLogging(String requestUri) {
        String lowerUri = requestUri.toLowerCase();
        return lowerUri.contains("/template/download") 
                || lowerUri.contains("/errorlog/download")
                || lowerUri.contains("/export/detail")
                || lowerUri.contains("/export/summary");
    }

    /**
     * 根据请求URL确定操作模块
     * 
     * @param requestUri 请求路径
     * @return 操作模块
     */
    private String determineOperModule(String requestUri) {
        String lowerUri = requestUri.toLowerCase();

        if (lowerUri.contains("/supplier")) {
            return "供应商管理";
        }
        if (lowerUri.contains("/job")) {
            return "岗位管理";
        }
        if (lowerUri.contains("/contract")) {
            return "合同管理";
        }
        if (lowerUri.contains("/recruit")) {
            return "招聘填报";
        }
        if (lowerUri.contains("/log")) {
            return "日志管理";
        }
        if (lowerUri.contains("/archive")) {
            return "数据归档";
        }
        if (lowerUri.contains("/role") || lowerUri.contains("/user")) {
            return "系统管理";
        }
        if (lowerUri.contains("/sysconfig")) {
            return "系统配置";
        }
        if (lowerUri.contains("/statistics") || lowerUri.contains("/chart")) {
            return "统计分析";
        }
        if (lowerUri.contains("/warning") || lowerUri.contains("/message")) {
            return "预警消息";
        }
        if (lowerUri.contains("/auth") || lowerUri.contains("/login") || lowerUri.contains("/register")) {
            return "认证授权";
        }
        if (lowerUri.contains("/permission")) {
            return "权限管理";
        }
        if (lowerUri.contains("/pool")) {
            return "资源池管理";
        }

        return "其他";
    }

    /**
     * 根据请求方法和URL确定操作类型
     * 
     * @param requestMethod HTTP方法
     * @param requestUri 请求路径
     * @return 操作类型
     */
    private String determineOperType(String requestMethod, String requestUri) {
        String lowerUri = requestUri.toLowerCase();

        if (lowerUri.contains("/login")) {
            return "登录";
        }
        if (lowerUri.contains("/logout")) {
            return "登出";
        }
        if (lowerUri.contains("/import")) {
            return "导入";
        }
        if (lowerUri.contains("/export")) {
            return "导出";
        }
        if (lowerUri.contains("/register")) {
            return "注册";
        }
        if (lowerUri.contains("/password")) {
            return "修改密码";
        }

        switch (requestMethod) {
            case "POST":
                if (lowerUri.contains("/delete")) {
                    return "删除";
                }
                return "新增";
            case "PUT":
                return "修改";
            case "DELETE":
                return "删除";
            case "GET":
                return "查询";
            default:
                return "其他";
        }
    }

    /**
     * 构建操作描述
     * 
     * @param joinPoint 切点
     * @param operType 操作类型
     * @param requestUri 请求路径
     * @return 操作描述
     */
    private String buildOperContent(ProceedingJoinPoint joinPoint, String operType, String requestUri) {
        OperLog annotation = getOperLogAnnotation(joinPoint);
        if (annotation != null && !annotation.operContent().isEmpty()) {
            return annotation.operContent();
        }

        if (annotation != null && !annotation.operType().isEmpty()) {
            return annotation.operType();
        }

        String controllerName = getControllerName(joinPoint);
        String methodName = getMethodName(joinPoint);

        return String.format("%s - %s(%s)", operType, controllerName, methodName);
    }

    /**
     * 获取@OperLog注解
     */
    private OperLog getOperLogAnnotation(ProceedingJoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        return method.getAnnotation(OperLog.class);
    }

    /**
     * 获取Controller名称
     */
    private String getControllerName(ProceedingJoinPoint joinPoint) {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        if (className.endsWith("Controller")) {
            return className.substring(0, className.length() - 10);
        }
        return className;
    }

    /**
     * 获取方法名称
     */
    private String getMethodName(ProceedingJoinPoint joinPoint) {
        return joinPoint.getSignature().getName();
    }

    /**
     * 填充用户信息
     */
    private void fillUserInfo(SysOperLog operLog) {
        Long userId = CurrentUserContext.getUserId();
        String username = CurrentUserContext.getUsername();

        if (userId != null) {
            operLog.setOperUserId(userId);
        }
        if (username != null) {
            operLog.setOperUsername(username);
        }
    }

    /**
     * 获取客户端IP
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    /**
     * 获取请求参数JSON
     */
    private String getRequestParams(ProceedingJoinPoint joinPoint) {
        try {
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            String[] paramNames = signature.getParameterNames();
            Object[] paramValues = joinPoint.getArgs();

            Map<String, Object> params = new HashMap<>();
            if (paramNames != null && paramValues != null) {
                for (int i = 0; i < paramNames.length; i++) {
                    Object value = paramValues[i];
                    if (value != null && !isIgnoredType(value.getClass())) {
                        params.put(paramNames[i], value);
                    }
                }
            }

            return objectMapper.writeValueAsString(params);
        } catch (Exception e) {
            logger.warn("获取请求参数失败", e);
            return "{}";
        }
    }

    /**
     * 获取响应数据JSON
     */
    private String getResponseData(Object result) {
        try {
            if (result == null) {
                return "{}";
            }
            if (isIgnoredType(result.getClass())) {
                return "{\"type\":\"" + result.getClass().getSimpleName() + "\"}";
            }
            return objectMapper.writeValueAsString(result);
        } catch (Exception e) {
            logger.warn("获取响应数据失败", e);
            return "{}";
        }
    }

    /**
     * 判断是否为需要忽略的类型（文件流等）
     */
    private boolean isIgnoredType(Class<?> clazz) {
        String className = clazz.getName();
        return className.startsWith("org.springframework.web.multipart")
                || className.startsWith("javax.servlet.http")
                || className.startsWith("org.springframework.http")
                || clazz.getName().endsWith("InputStream")
                || clazz.getName().endsWith("OutputStream");
    }

    /**
     * 获取HttpServletRequest
     */
    private HttpServletRequest getRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attributes != null ? attributes.getRequest() : null;
    }

    /**
     * 异步保存操作日志
     */
    private void saveOperLogAsync(SysOperLog operLog) {
        try {
            if (operLog.getOperType() == null) {
                operLog.setOperType("其他");
            }
            operLog.setArchiveTag(0);
            
            sysOperLogService.save(operLog);
            logger.debug("操作日志已保存 - ID: {}, 类型: {}, 用户: {}", 
                    operLog.getLogId(), operLog.getOperType(), operLog.getOperUsername());
        } catch (Exception e) {
            logger.error("保存操作日志失败", e);
        }
    }
}