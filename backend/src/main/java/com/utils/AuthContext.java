package com.utils;

import java.util.Map;

public class AuthContext {
    private AuthContext() {
    }

    public static Integer getUserId() {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Object id = claims == null ? null : claims.get("id");
        return id == null ? null : ((Number) id).intValue();
    }

    public static String getRole() {
        Map<String, Object> claims = ThreadLocalUtil.get();
        return claims == null ? null : (String) claims.get("role");
    }
}
