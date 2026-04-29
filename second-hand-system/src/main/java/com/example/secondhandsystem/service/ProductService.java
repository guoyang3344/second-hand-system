package com.example.secondhandsystem.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.secondhandsystem.entity.Product;

import java.util.List;

public interface ProductService extends IService<Product> {
    List<Product> getActiveProducts();
    Product getProductById(Long id);
    boolean addProduct(Product product);
    boolean updateProduct(Product product);
    boolean deleteProduct(Long id);
}
