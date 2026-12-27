package com.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class TokenService {

    private static final String TOKEN_PREFIX = "login:token:";
    private static final String USER_TOKENS_PREFIX = "login:user:";

    // 闲置 12 小时失效，每次请求刷新，相当于滑动过期
    private static final Duration TOKEN_TTL = Duration.ofHours(12);
    // 索引比 token 多留 1 小时，避免索引先过期导致挂失找不到 token
    private static final Duration INDEX_TTL = Duration.ofHours(13);

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    public String issue(Map<String, Object> loginInfo) {
        String token = UUID.randomUUID().toString().replace("-", "");
        try {
            String json = objectMapper.writeValueAsString(loginInfo);
            stringRedisTemplate.opsForValue().set(TOKEN_PREFIX + token, json, TOKEN_TTL);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("登录失败");
        }
        Integer userId = userIdOf(loginInfo);
        if (userId != null) {
            String userKey = USER_TOKENS_PREFIX + userId;
            stringRedisTemplate.opsForSet().add(userKey, token);
            stringRedisTemplate.expire(userKey, INDEX_TTL);
        }
        return token;
    }

    public Map<String, Object> get(String token) {
        String json = stringRedisTemplate.opsForValue().get(TOKEN_PREFIX + token);
        if (json == null) {
            return null;
        }
        try {
            return objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {});
        } catch (JsonProcessingException e) {
            return null;
        }
    }

    // 每次鉴权通过后续期，使用中不会掉线，闲置满 12 小时才失效
    public void renew(String token, Integer userId) {
        stringRedisTemplate.expire(TOKEN_PREFIX + token, TOKEN_TTL);
        if (userId == null) {
            return;
        }
        String userKey = USER_TOKENS_PREFIX + userId;
        stringRedisTemplate.opsForSet().add(userKey, token);
        stringRedisTemplate.expire(userKey, INDEX_TTL);
    }

    public void revoke(String token) {
        Map<String, Object> loginInfo = get(token);
        stringRedisTemplate.delete(TOKEN_PREFIX + token);
        Integer userId = loginInfo == null ? null : userIdOf(loginInfo);
        if (userId != null) {
            stringRedisTemplate.opsForSet().remove(USER_TOKENS_PREFIX + userId, token);
        }
    }

    // 挂失：一次作废该用户所有设备上的 token
    public void revokeAll(Integer userId) {
        if (userId == null) {
            return;
        }
        String userKey = USER_TOKENS_PREFIX + userId;
        Set<String> tokens = stringRedisTemplate.opsForSet().members(userKey);
        if (tokens != null && !tokens.isEmpty()) {
            stringRedisTemplate.delete(tokens.stream().map(t -> TOKEN_PREFIX + t).toList());
        }
        stringRedisTemplate.delete(userKey);
    }

    private Integer userIdOf(Map<String, Object> loginInfo) {
        Object id = loginInfo.get("id");
        return id == null ? null : ((Number) id).intValue();
    }
}