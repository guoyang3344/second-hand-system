package com.example.secondhandsystem.controller;

import com.example.secondhandsystem.entity.Order;
import com.example.secondhandsystem.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/order")
public class OrderController {
    @Autowired
    private OrderService orderService;

    @PostMapping("/create")
    public Map<String, Object> createOrder(@RequestBody Order order) {
        Map<String, Object> result = new HashMap<>();
        boolean success = orderService.createOrder(order);
        if (success) {
            result.put("code", 200);
            result.put("message", "创建订单成功");
        } else {
            result.put("code", 400);
            result.put("message", "创建订单失败");
        }
        return result;
    }

    @GetMapping("/list/{userId}")
    public Map<String, Object> getOrdersByUserId(@PathVariable Long userId) {
        Map<String, Object> result = new HashMap<>();
        List<Order> orders = orderService.getOrdersByUserId(userId);
        result.put("code", 200);
        result.put("message", "获取订单列表成功");
        result.put("data", orders);
        return result;
    }

    @GetMapping("/detail/{id}")
    public Map<String, Object> getOrderById(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        Order order = orderService.getOrderById(id);
        if (order != null) {
            result.put("code", 200);
            result.put("message", "获取订单详情成功");
            result.put("data", order);
        } else {
            result.put("code", 400);
            result.put("message", "订单不存在");
        }
        return result;
    }

    @PutMapping("/updateStatus")
    public Map<String, Object> updateOrderStatus(@RequestParam Long id, @RequestParam Integer status) {
        Map<String, Object> result = new HashMap<>();
        boolean success = orderService.updateOrderStatus(id, status);
        if (success) {
            result.put("code", 200);
            result.put("message", "更新订单状态成功");
        } else {
            result.put("code", 400);
            result.put("message", "更新订单状态失败");
        }
        return result;
    }
}
