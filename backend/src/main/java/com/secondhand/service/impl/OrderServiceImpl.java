package com.secondhand.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.secondhand.dto.CreateOrderDTO;
import com.secondhand.entity.Order;
import com.secondhand.entity.Product;
import com.secondhand.entity.User;
import com.secondhand.mapper.OrderMapper;
import com.secondhand.mapper.ProductMapper;
import com.secondhand.mapper.UserMapper;
import com.secondhand.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Order createOrder(CreateOrderDTO createOrderDTO, Long userId, String username) {
        Product product = productMapper.selectById(createOrderDTO.getProductId());
        if (product == null) {
            throw new RuntimeException("商品不存在");
        }

        if (product.getStatus() != 1) {
            throw new RuntimeException("商品已下架");
        }

        int quantity = createOrderDTO.getQuantity() != null ? createOrderDTO.getQuantity() : 1;
        if (product.getStock() < quantity) {
            throw new RuntimeException("库存不足");
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setUsername(username);
        order.setProductId(product.getId());
        order.setProductName(product.getName());
        order.setProductImage(product.getImages());
        order.setProductPrice(product.getPrice());
        order.setQuantity(quantity);
        order.setTotalAmount(product.getPrice().multiply(new BigDecimal(quantity)));
        order.setStatus(0);
        order.setReceiverName(createOrderDTO.getReceiverName());
        order.setReceiverPhone(createOrderDTO.getReceiverPhone());
        order.setReceiverAddress(createOrderDTO.getReceiverAddress());
        order.setRemark(createOrderDTO.getRemark());
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        order.setDeleted(0);

        this.save(order);

        product.setStock(product.getStock() - quantity);
        product.setUpdateTime(LocalDateTime.now());
        productMapper.updateById(product);

        return order;
    }

    @Override
    public Page<Order> getOrderList(Integer pageNum, Integer pageSize, Long userId, Integer status) {
        Page<Order> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Order::getUserId, userId);

        if (status != null) {
            queryWrapper.eq(Order::getStatus, status);
        }

        queryWrapper.orderByDesc(Order::getCreateTime);

        return this.page(page, queryWrapper);
    }

    @Override
    public Order getOrderDetail(Long id, Long userId) {
        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Order::getId, id).eq(Order::getUserId, userId);
        Order order = this.getOne(queryWrapper);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        return order;
    }

    @Override
    public Order getOrderDetailById(Long id) {
        Order order = this.getById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        return order;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean payOrder(Long id, Long userId) {
        Order order = this.getOrderDetail(id, userId);
        if (order.getStatus() != 0) {
            throw new RuntimeException("订单状态不正确");
        }

        order.setStatus(1);
        order.setPayTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        return this.updateById(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelOrder(Long id, Long userId) {
        Order order = this.getOrderDetail(id, userId);
        if (order.getStatus() != 0) {
            throw new RuntimeException("订单状态不正确");
        }

        order.setStatus(4);
        order.setUpdateTime(LocalDateTime.now());
        this.updateById(order);

        Product product = productMapper.selectById(order.getProductId());
        if (product != null) {
            product.setStock(product.getStock() + order.getQuantity());
            product.setUpdateTime(LocalDateTime.now());
            productMapper.updateById(product);
        }

        return true;
    }

    @Override
    public boolean updateStatus(Long id, Integer status) {
        Order order = this.getById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        order.setStatus(status);
        order.setUpdateTime(LocalDateTime.now());

        if (status == 2) {
            order.setDeliveryTime(LocalDateTime.now());
        } else if (status == 3) {
            order.setReceiveTime(LocalDateTime.now());
        }

        return this.updateById(order);
    }

    @Override
    public Page<Order> getAllOrderList(Integer pageNum, Integer pageSize, Integer status, String keyword) {
        Page<Order> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<>();

        if (status != null) {
            queryWrapper.eq(Order::getStatus, status);
        }

        if (StringUtils.hasText(keyword)) {
            queryWrapper.like(Order::getOrderNo, keyword)
                    .or().like(Order::getUsername, keyword)
                    .or().like(Order::getProductName, keyword);
        }

        queryWrapper.orderByDesc(Order::getCreateTime);

        return this.page(page, queryWrapper);
    }

    private String generateOrderNo() {
        return "ORD" + IdUtil.getSnowflakeNextIdStr();
    }
}
