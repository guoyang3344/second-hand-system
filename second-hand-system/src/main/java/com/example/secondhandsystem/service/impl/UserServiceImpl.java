package com.example.secondhandsystem.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.secondhandsystem.entity.User;
import com.example.secondhandsystem.mapper.UserMapper;
import com.example.secondhandsystem.service.UserService;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    @Override
    public User login(String username, String password) {
        User user = baseMapper.selectOne(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<User>()
                .eq("username", username)
                .eq("password", password));
        return user;
    }

    @Override
    public boolean register(User user) {
        user.setRole(0);
        user.setStatus(1);
        user.setCreateTime(new Date().toString());
        user.setUpdateTime(new Date().toString());
        return save(user);
    }
}
