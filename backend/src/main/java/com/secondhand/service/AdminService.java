package com.secondhand.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.secondhand.dto.LoginDTO;
import com.secondhand.dto.LoginResultDTO;
import com.secondhand.entity.Admin;
import com.secondhand.entity.User;

public interface AdminService extends IService<Admin> {

    LoginResultDTO login(LoginDTO loginDTO);

    Admin getAdminInfo(Long adminId);

    Page<User> getUserList(Integer pageNum, Integer pageSize, String keyword, Integer status);

    boolean updateUserStatus(Long userId, Integer status);

    Page<Admin> getAdminList(Integer pageNum, Integer pageSize, String keyword, Integer status);

    Admin addAdmin(Admin admin);

    boolean updateAdminStatus(Long adminId, Integer status);

    boolean deleteAdmin(Long adminId);
}
