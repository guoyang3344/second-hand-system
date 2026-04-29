package com.example.secondhand.service;

import com.example.secondhand.entity.Product;

import java.util.List;

public interface ProductService {
    Product save(Product product);
    Product findById(Long id);
    List<Product> findAll();
    void delete(Long id);
    Product update(Product product);
}