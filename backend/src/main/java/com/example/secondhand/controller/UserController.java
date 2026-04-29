package com.example.secondhand.controller;

import com.example.secondhand.common.Response;
import com.example.secondhand.dto.LoginDTO;
import com.example.secondhand.dto.RegisterDTO;
import com.example.secondhand.entity.User;
import com.example.secondhand.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Response<User> login(@RequestBody LoginDTO loginDTO) {
        User user = userService.login(loginDTO.getUsername(), loginDTO.getPassword());
        if (user != null) {
            return Response.success(user);
        }
        return Response.error(401, "用户名或密码错误");
    }

    @PostMapping("/register")
    public Response<User> register(@RequestBody RegisterDTO registerDTO) {
        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setPassword(registerDTO.getPassword());
        user.setEmail(registerDTO.getEmail());
        user.setPhone(registerDTO.getPhone());
        User savedUser = userService.register(user);
        return Response.success("注册成功", savedUser);
    }

    @GetMapping("/{id}")
    public Response<User> getUserById(@PathVariable Long id) {
        User user = userService.findById(id);
        if (user != null) {
            return Response.success(user);
        }
        return Response.error(404, "用户不存在");
    }
}