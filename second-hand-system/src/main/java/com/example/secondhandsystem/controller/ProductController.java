package com.example.secondhandsystem.controller;

import com.example.secondhandsystem.entity.Product;
import com.example.secondhandsystem.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/product")
public class ProductController {
    @Autowired
    private ProductService productService;

    @GetMapping("/list")
    public Map<String, Object> getActiveProducts() {
        Map<String, Object> result = new HashMap<>();
        List<Product> products = productService.getActiveProducts();
        result.put("code", 200);
        result.put("message", "获取商品列表成功");
        result.put("data", products);
        return result;
    }

    @GetMapping("/detail/{id}")
    public Map<String, Object> getProductById(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        Product product = productService.getProductById(id);
        if (product != null) {
            result.put("code", 200);
            result.put("message", "获取商品详情成功");
            result.put("data", product);
        } else {
            result.put("code", 400);
            result.put("message", "商品不存在");
        }
        return result;
    }

    @PostMapping("/add")
    public Map<String, Object> addProduct(@RequestBody Product product) {
        Map<String, Object> result = new HashMap<>();
        boolean success = productService.addProduct(product);
        if (success) {
            result.put("code", 200);
            result.put("message", "添加商品成功");
        } else {
            result.put("code", 400);
            result.put("message", "添加商品失败");
        }
        return result;
    }

    @PutMapping("/update")
    public Map<String, Object> updateProduct(@RequestBody Product product) {
        Map<String, Object> result = new HashMap<>();
        boolean success = productService.updateProduct(product);
        if (success) {
            result.put("code", 200);
            result.put("message", "更新商品成功");
        } else {
            result.put("code", 400);
            result.put("message", "更新商品失败");
        }
        return result;
    }

    @DeleteMapping("/delete/{id}")
    public Map<String, Object> deleteProduct(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        boolean success = productService.deleteProduct(id);
        if (success) {
            result.put("code", 200);
            result.put("message", "删除商品成功");
        } else {
            result.put("code", 400);
            result.put("message", "删除商品失败");
        }
        return result;
    }
}
