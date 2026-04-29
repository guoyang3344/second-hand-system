package com.secondhand.dto;

import lombok.Data;

@Data
public class LoginResultDTO {
    private Long id;
    private String username;
    private String nickname;
    private String avatar;
    private String phone;
    private String email;
    private String token;
    private String role;
}
