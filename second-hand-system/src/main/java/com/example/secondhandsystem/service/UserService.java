package com.example.secondhandsystem.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.secondhandsystem.entity.User;

public interface UserService extends IService<User> {
    User login(String username, String password);
    boolean register(User user);
}
