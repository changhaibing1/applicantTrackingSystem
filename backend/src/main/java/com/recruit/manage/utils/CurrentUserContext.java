package com.recruit.manage.utils;

import com.recruit.manage.filter.JwtAuthenticationFilter;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.Authentication;

public class CurrentUserContext {

    public static Long getUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof JwtAuthenticationFilter.UserPrincipal) {
            return ((JwtAuthenticationFilter.UserPrincipal) auth.getPrincipal()).getUserId();
        }
        return null;
    }

    public static String getUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof JwtAuthenticationFilter.UserPrincipal) {
            return ((JwtAuthenticationFilter.UserPrincipal) auth.getPrincipal()).getUsername();
        }
        return null;
    }

    public static Long getSupplierId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof JwtAuthenticationFilter.UserPrincipal) {
            return ((JwtAuthenticationFilter.UserPrincipal) auth.getPrincipal()).getSupplierId();
        }
        return null;
    }

    public static String getRoleCode() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof JwtAuthenticationFilter.UserPrincipal) {
            return ((JwtAuthenticationFilter.UserPrincipal) auth.getPrincipal()).getRoleCode();
        }
        return null;
    }

    public static boolean isAdmin() {
        String roleCode = getRoleCode();
        return "SUPER_ADMIN".equals(roleCode) || "ADMIN".equals(roleCode);
    }

    public static boolean isSupplier() {
        return "SUPPLIER".equals(getRoleCode());
    }

    public static boolean isSuperAdmin() {
        return "SUPER_ADMIN".equals(getRoleCode());
    }
}