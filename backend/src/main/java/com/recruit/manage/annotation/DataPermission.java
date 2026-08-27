package com.recruit.manage.annotation;

import java.lang.annotation.*;

/**
 * 数据权限注解
 * 
 * 标注在需要进行行级数据隔离的Mapper方法上，配合DataPermissionInterceptor使用。
 * 当用户为供应商角色时，自动在SQL中拼接supplier_id过滤条件，实现数据隔离。
 * 
 * 使用示例：
 * <pre>
 * &#64;DataPermission
 * List&lt;RecruitData&gt; selectByExample(Example example);
 * </pre>
 * 
 * 默认行为：
 * - 供应商角色：自动追加 supplier_id = 当前供应商ID 条件
 * - 管理员角色：不追加任何条件，可查询全量数据
 * - 超级管理员：可通过 bypass = true 绕过隔离
 * 
 * @author recruit
 * @since 1.0.0
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface DataPermission {

    /**
     * 是否绕过数据权限检查
     * 设置为true时，即使是供应商角色也不受数据隔离限制
     * 仅超级管理员调用的全局维护接口应使用此选项
     * 
     * @return true表示绕过，false表示启用隔离（默认）
     */
    boolean bypass() default false;

    /**
     * 指定需要隔离的表名
     * 默认为空，表示使用拦截器中配置的默认隔离表列表
     * 可指定特定表名来覆盖默认配置
     * 
     * @return 表名数组
     */
    String[] tables() default {};
}