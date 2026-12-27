package com.service;

import com.mapper.UserMapper;
import com.pojo.User;
import com.service.impl.UserImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService implements UserImpl {
    @Autowired
    private UserMapper userMapper;

    @Autowired
    private TokenService tokenService;

    @Override
    public User findByUsername(String username) {
        return userMapper.findByUsername(username);
    }

    @Override
    public void insert(User user) {
        userMapper.insert(user);
    }

    @Override
    public void updateName(Integer id, String name) {
        userMapper.updateName(id, name);
    }

    @Override
    public void delete(Integer id) {
        // 先作废登录凭证，再删账号：即使后续删库失败，旧 token 也已被剪掉
        tokenService.revokeAll(id);
        userMapper.delete(id);
    }
}