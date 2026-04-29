package com.example.secondhand.dto;

import lombok.Data;

@Data
public class CreateOrderDTO {
    private Long userId;
    private Long productId;
}