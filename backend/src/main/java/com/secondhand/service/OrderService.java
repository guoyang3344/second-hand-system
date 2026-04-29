package com.secondhand.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.secondhand.dto.CreateOrderDTO;
import com.secondhand.entity.Order;

public interface OrderService extends IService<Order> {

    Order createOrder(CreateOrderDTO createOrderDTO, Long userId, String username);

    Page<Order> getOrderList(Integer pageNum, Integer pageSize, Long userId, Integer status);

    Order getOrderDetail(Long id, Long userId);

    Order getOrderDetailById(Long id);

    boolean payOrder(Long id, Long userId);

    boolean cancelOrder(Long id, Long userId);

    boolean updateStatus(Long id, Integer status);

    Page<Order> getAllOrderList(Integer pageNum, Integer pageSize, Integer status, String keyword);
}
