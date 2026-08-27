package com.recruit.manage.config;

import com.recruit.manage.interceptor.PermissionInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.annotation.Resource;

/**
 * WebMvc配置类
 * 
 * 用于注册自定义拦截器，包括按钮权限校验拦截器。
 * 
 * @author recruit
 * @since 1.0.0
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Resource
    private PermissionInterceptor permissionInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(permissionInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                        "/api/auth/login",
                        "/api/auth/smsCode",
                        "/api/auth/smsLogin",
                        "/api/auth/resetPwd",
                        "/api/supplier/register",
                        "/api/health"
                );
    }
}