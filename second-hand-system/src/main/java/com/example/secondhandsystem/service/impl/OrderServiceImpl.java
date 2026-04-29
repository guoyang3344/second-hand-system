package com.example.secondhandsystem.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.secondhandsystem.entity.Order;
import com.example.secondhandsystem.mapper.OrderMapper;
import com.example.secondhandsystem.service.OrderService;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {
    @Override
    public boolean createOrder(Order order) {
        order.setStatus(0);
        order.setCreateTime(new Date().toString());
        order.setUpdateTime(new Date().toString());
        return save(order);
    }

    @Override
    public List<Order> getOrdersByUserId(Long userId) {
        return baseMapper.selectList(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Order>()
                .eq("user_id", userId));
    }

    @Override
    public Order getOrderById(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    public boolean updateOrderStatus(Long id, Integer status) {
        Order order = new Order();
        order.setId(id);
        order.setStatus(status);
        order.setUpdateTime(new Date().toString());
        return updateById(order);
    }
}
