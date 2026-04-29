package com.secondhand.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.secondhand.common.JwtUtils;
import com.secondhand.dto.LoginDTO;
import com.secondhand.dto.LoginResultDTO;
import com.secondhand.entity.Admin;
import com.secondhand.entity.User;
import com.secondhand.mapper.AdminMapper;
import com.secondhand.mapper.UserMapper;
import com.secondhand.service.AdminService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
public class AdminServiceImpl extends ServiceImpl<AdminMapper, Admin> implements AdminService {

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private UserMapper userMapper;

    @Override
    public LoginResultDTO login(LoginDTO loginDTO) {
        LambdaQueryWrapper<Admin> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Admin::getUsername, loginDTO.getUsername());
        Admin admin = this.getOne(queryWrapper);

        if (admin == null) {
            throw new RuntimeException("管理员不存在");
        }

        if (!BCrypt.checkpw(loginDTO.getPassword(), admin.getPassword())) {
            throw new RuntimeException("密码错误");
        }

        if (admin.getStatus() != 1) {
            throw new RuntimeException("管理员已被禁用");
        }

        String token = jwtUtils.generateToken(admin.getId(), admin.getUsername(), "admin");

        LoginResultDTO result = new LoginResultDTO();
        BeanUtils.copyProperties(admin, result);
        result.setToken(token);
        result.setRole("admin");

        return result;
    }

    @Override
    public Admin getAdminInfo(Long adminId) {
        Admin admin = this.getById(adminId);
        if (admin == null) {
            throw new RuntimeException("管理员不存在");
        }
        admin.setPassword(null);
        return admin;
    }

    @Override
    public Page<User> getUserList(Integer pageNum, Integer pageSize, String keyword, Integer status) {
        Page<User> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(keyword)) {
            queryWrapper.like(User::getUsername, keyword)
                    .or().like(User::getNickname, keyword)
                    .or().like(User::getPhone, keyword);
        }

        if (status != null) {
            queryWrapper.eq(User::getStatus, status);
        }

        queryWrapper.orderByDesc(User::getCreateTime);

        Page<User> userPage = userMapper.selectPage(page, queryWrapper);
        userPage.getRecords().forEach(u -> u.setPassword(null));
        return userPage;
    }

    @Override
    public boolean updateUserStatus(Long userId, Integer status) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        user.setStatus(status);
        user.setUpdateTime(LocalDateTime.now());
        return userMapper.updateById(user) > 0;
    }

    @Override
    public Page<Admin> getAdminList(Integer pageNum, Integer pageSize, String keyword, Integer status) {
        Page<Admin> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Admin> queryWrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(keyword)) {
            queryWrapper.like(Admin::getUsername, keyword)
                    .or().like(Admin::getNickname, keyword)
                    .or().like(Admin::getPhone, keyword);
        }

        if (status != null) {
            queryWrapper.eq(Admin::getStatus, status);
        }

        queryWrapper.orderByDesc(Admin::getCreateTime);

        Page<Admin> adminPage = this.page(page, queryWrapper);
        adminPage.getRecords().forEach(a -> a.setPassword(null));
        return adminPage;
    }

    @Override
    public Admin addAdmin(Admin admin) {
        LambdaQueryWrapper<Admin> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Admin::getUsername, admin.getUsername());
        Admin existAdmin = this.getOne(queryWrapper);

        if (existAdmin != null) {
            throw new RuntimeException("用户名已存在");
        }

        admin.setPassword(BCrypt.hashpw(admin.getPassword()));
        admin.setStatus(1);
        admin.setCreateTime(LocalDateTime.now());
        admin.setUpdateTime(LocalDateTime.now());
        admin.setDeleted(0);

        this.save(admin);
        admin.setPassword(null);
        return admin;
    }

    @Override
    public boolean updateAdminStatus(Long adminId, Integer status) {
        Admin admin = this.getById(adminId);
        if (admin == null) {
            throw new RuntimeException("管理员不存在");
        }

        admin.setStatus(status);
        admin.setUpdateTime(LocalDateTime.now());
        return this.updateById(admin);
    }

    @Override
    public boolean deleteAdmin(Long adminId) {
        Admin admin = this.getById(adminId);
        if (admin == null) {
            throw new RuntimeException("管理员不存在");
        }

        return this.removeById(adminId);
    }
}
