package com.example.secondhandsystem.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.secondhandsystem.entity.Order;

import java.util.List;

public interface OrderService extends IService<Order> {
    boolean createOrder(Order order);
    List<Order> getOrdersByUserId(Long userId);
    Order getOrderById(Long id);
    boolean updateOrderStatus(Long id, Integer status);
}
