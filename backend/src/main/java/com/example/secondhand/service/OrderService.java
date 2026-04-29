package com.example.secondhand.service;

import com.example.secondhand.entity.Order;

import java.util.List;

public interface OrderService {
    Order createOrder(Long userId, Long productId);
    Order findById(Long id);
    List<Order> findByUserId(Long userId);
    Order updateStatus(Long id, Integer status);
}