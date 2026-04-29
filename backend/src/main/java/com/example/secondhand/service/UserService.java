package com.example.secondhand.service;

import com.example.secondhand.entity.User;

public interface UserService {
    User login(String username, String password);
    User register(User user);
    User findById(Long id);
}