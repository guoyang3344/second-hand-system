package com.secondhand.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.secondhand.common.JwtUtils;
import com.secondhand.common.Result;
import com.secondhand.dto.LoginDTO;
import com.secondhand.dto.LoginResultDTO;
import com.secondhand.entity.Admin;
import com.secondhand.entity.Order;
import com.secondhand.entity.Product;
import com.secondhand.entity.User;
import com.secondhand.service.AdminService;
import com.secondhand.service.OrderService;
import com.secondhand.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private ProductService productService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private HttpServletRequest request;

    @PostMapping("/login")
    public Result<LoginResultDTO> login(@Validated @RequestBody LoginDTO loginDTO) {
        LoginResultDTO result = adminService.login(loginDTO);
        return Result.success("登录成功", result);
    }

    @GetMapping("/info")
    public Result<Admin> getAdminInfo() {
        Long adminId = getCurrentAdminId();
        Admin admin = adminService.getAdminInfo(adminId);
        return Result.success(admin);
    }

    @GetMapping("/user/list")
    public Result<Page<User>> getUserList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        Page<User> page = adminService.getUserList(pageNum, pageSize, keyword, status);
        return Result.success(page);
    }

    @PutMapping("/user/status/{userId}")
    public Result<Boolean> updateUserStatus(@PathVariable Long userId, @RequestParam Integer status) {
        boolean success = adminService.updateUserStatus(userId, status);
        return Result.success(success ? "状态更新成功" : "状态更新失败", success);
    }

    @GetMapping("/product/list")
    public Result<Page<Product>> getProductList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        Page<Product> page = productService.getProductList(pageNum, pageSize, category, keyword, status);
        return Result.success(page);
    }

    @PostMapping("/product/publish")
    public Result<Product> publishProduct(@RequestBody Product product) {
        Long adminId = getCurrentAdminId();
        String adminName = getCurrentAdminName();
        Product publishedProduct = productService.publishProduct(product, adminId, adminName);
        return Result.success("商品发布成功", publishedProduct);
    }

    @PutMapping("/product/{id}")
    public Result<Product> updateProduct(@PathVariable Long id, @RequestBody Product product) {
        Product updatedProduct = productService.updateProduct(id, product);
        return Result.success("商品更新成功", updatedProduct);
    }

    @PutMapping("/product/status/{id}")
    public Result<Boolean> updateProductStatus(@PathVariable Long id, @RequestParam Integer status) {
        boolean success = productService.updateStatus(id, status);
        return Result.success(success ? "状态更新成功" : "状态更新失败", success);
    }

    @GetMapping("/order/list")
    public Result<Page<Order>> getOrderList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        Page<Order> page = orderService.getAllOrderList(pageNum, pageSize, status, keyword);
        return Result.success(page);
    }

    @GetMapping("/order/{id}")
    public Result<Order> getOrderDetail(@PathVariable Long id) {
        Order order = orderService.getOrderDetailById(id);
        return Result.success(order);
    }

    @PutMapping("/order/status/{id}")
    public Result<Boolean> updateOrderStatus(@PathVariable Long id, @RequestParam Integer status) {
        boolean success = orderService.updateStatus(id, status);
        return Result.success(success ? "状态更新成功" : "状态更新失败", success);
    }

    @GetMapping("/list")
    public Result<Page<Admin>> getAdminList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        Page<Admin> page = adminService.getAdminList(pageNum, pageSize, keyword, status);
        return Result.success(page);
    }

    @PostMapping("/add")
    public Result<Admin> addAdmin(@RequestBody Admin admin) {
        Admin newAdmin = adminService.addAdmin(admin);
        return Result.success("管理员添加成功", newAdmin);
    }

    @PutMapping("/status/{adminId}")
    public Result<Boolean> updateAdminStatus(@PathVariable Long adminId, @RequestParam Integer status) {
        boolean success = adminService.updateAdminStatus(adminId, status);
        return Result.success(success ? "状态更新成功" : "状态更新失败", success);
    }

    @DeleteMapping("/{adminId}")
    public Result<Boolean> deleteAdmin(@PathVariable Long adminId) {
        boolean success = adminService.deleteAdmin(adminId);
        return Result.success(success ? "删除成功" : "删除失败", success);
    }

    private Long getCurrentAdminId() {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            return jwtUtils.getUserIdFromToken(token);
        }
        throw new RuntimeException("未登录或登录已过期");
    }

    private String getCurrentAdminName() {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            return jwtUtils.getUsernameFromToken(token);
        }
        throw new RuntimeException("未登录或登录已过期");
    }
}
