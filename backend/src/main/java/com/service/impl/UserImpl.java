package com.service.impl;

import com.pojo.User;

public interface UserImpl {
    User findByUsername(String username);
    void insert(User user);
    void updateName(Integer id, String name);
    void delete(Integer id);
}
