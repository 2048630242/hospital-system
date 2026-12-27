package com.interceptorsr;

import com.mapper.UserMapper;
import com.service.TokenService;
import com.utils.ThreadLocalUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Map;

@Component
public class LoginInterceptor implements HandlerInterceptor {

    @Autowired
    private TokenService tokenService;

    @Autowired
    private UserMapper userMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String auth = request.getHeader("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            response.setStatus(401);
            return false;
        }
        String token = auth.substring(7);

        Map<String, Object> loginInfo = tokenService.get(token);
        if (loginInfo == null) {
            response.setStatus(401);
            return false;
        }

        Object id = loginInfo.get("id");
        Integer userId = id == null ? null : ((Number) id).intValue();
        // 每次鉴权都回查账号是否仍存在，账号被删除后旧 token 立即失效
        if (userId == null || userMapper.countById(userId) == 0) {
            tokenService.revoke(token);
            response.setStatus(401);
            return false;
        }

        ThreadLocalUtil.set(loginInfo);
        tokenService.renew(token, userId);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        ThreadLocalUtil.remove();
    }
}