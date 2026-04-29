package com.secondhand.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.secondhand.common.JwtUtils;
import com.secondhand.common.Result;
import com.secondhand.dto.CreateOrderDTO;
import com.secondhand.entity.Order;
import com.secondhand.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private HttpServletRequest request;

    @PostMapping("/create")
    public Result<Order> createOrder(@Validated @RequestBody CreateOrderDTO createOrderDTO) {
        Long userId = getCurrentUserId();
        String username = getCurrentUsername();
        Order order = orderService.createOrder(createOrderDTO, userId, username);
        return Result.success("订单创建成功", order);
    }

    @GetMapping("/list")
    public Result<Page<Order>> getOrderList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        Long userId = getCurrentUserId();
        Page<Order> page = orderService.getOrderList(pageNum, pageSize, userId, status);
        return Result.success(page);
    }

    @GetMapping("/{id}")
    public Result<Order> getOrderDetail(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        Order order = orderService.getOrderDetail(id, userId);
        return Result.success(order);
    }

    @PostMapping("/pay/{id}")
    public Result<Boolean> payOrder(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        boolean success = orderService.payOrder(id, userId);
        return Result.success(success ? "支付成功" : "支付失败", success);
    }

    @PostMapping("/cancel/{id}")
    public Result<Boolean> cancelOrder(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        boolean success = orderService.cancelOrder(id, userId);
        return Result.success(success ? "取消成功" : "取消失败", success);
    }

    private Long getCurrentUserId() {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            return jwtUtils.getUserIdFromToken(token);
        }
        throw new RuntimeException("未登录或登录已过期");
    }

    private String getCurrentUsername() {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            return jwtUtils.getUsernameFromToken(token);
        }
        throw new RuntimeException("未登录或登录已过期");
    }
}
