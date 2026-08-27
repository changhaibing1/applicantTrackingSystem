package com.recruit.manage.annotation;

import java.lang.annotation.*;

/**
 * 按钮权限校验注解
 * 
 * 标注在需要进行按钮级权限校验的Controller方法上，配合PermissionInterceptor使用。
 * 当用户没有对应的权限标识时，返回403无权限错误。
 * 
 * 使用示例：
 * <pre>
 * &#64;RequirePermission("role:add")
 * &#64;PostMapping("/add")
 * public Result<Object> addRole(@RequestBody SysRole role) {
 *     // 业务逻辑
 * }
 * </pre>
 * 
 * 权限标识规则：
 * - 格式：模块:操作，如 role:list, role:add, user:edit
 * - 多个权限用逗号分隔，表示满足任一即可
 * - 超级管理员自动拥有所有权限
 * 
 * @author recruit
 * @since 1.0.0
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface RequirePermission {

    /**
     * 权限标识，支持多个权限（逗号分隔）
     * 
     * @return 权限标识字符串
     */
    String value();

    /**
     * 是否允许超级管理员绕过权限校验
     * 默认为true，超级管理员自动通过所有权限校验
     * 
     * @return true表示允许绕过，false表示不允许
     */
    boolean allowSuperAdmin() default true;
}
