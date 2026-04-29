package com.example.secondhand.controller;

import com.example.secondhand.common.Response;
import com.example.secondhand.dto.CreateOrderDTO;
import com.example.secondhand.entity.Order;
import com.example.secondhand.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping
    public Response<Order> createOrder(@RequestBody CreateOrderDTO createOrderDTO) {
        Order order = orderService.createOrder(createOrderDTO.getUserId(), createOrderDTO.getProductId());
        if (order != null) {
            return Response.success("下单成功", order);
        }
        return Response.error(400, "下单失败，商品不可用");
    }

    @GetMapping("/{id}")
    public Response<Order> getOrderById(@PathVariable Long id) {
        Order order = orderService.findById(id);
        if (order != null) {
            return Response.success(order);
        }
        return Response.error(404, "订单不存在");
    }

    @GetMapping("/user/{userId}")
    public Response<List<Order>> getOrdersByUserId(@PathVariable Long userId) {
        List<Order> orders = orderService.findByUserId(userId);
        return Response.success(orders);
    }

    @PutMapping("/{id}/status")
    public Response<Order> updateOrderStatus(@PathVariable Long id, @RequestParam Integer status) {
        Order order = orderService.updateStatus(id, status);
        return Response.success("订单状态更新成功", order);
    }
}