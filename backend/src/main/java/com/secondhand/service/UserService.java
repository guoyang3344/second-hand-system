package com.secondhand.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.secondhand.dto.LoginDTO;
import com.secondhand.dto.LoginResultDTO;
import com.secondhand.dto.RegisterDTO;
import com.secondhand.entity.User;

public interface UserService extends IService<User> {

    LoginResultDTO login(LoginDTO loginDTO);

    User register(RegisterDTO registerDTO);

    User getUserInfo(Long userId);

    User updateUserInfo(Long userId, User user);
}
