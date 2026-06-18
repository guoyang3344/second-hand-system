package com.example.secondhandsystem.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.secondhandsystem.entity.Product;
import com.example.secondhandsystem.mapper.ProductMapper;
import com.example.secondhandsystem.service.ProductService;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {
    @Override
    public List<Product> getActiveProducts() {
        return baseMapper.selectList(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Product>()
                .eq("status", 1));
    }

    @Override
    public Product getProductById(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    public boolean addProduct(Product product) {
        product.setStatus(1);
        product.setCreateTime(new Date().toString());
        product.setUpdateTime(new Date().toString());
        return save(product);
    }

    @Override
    public boolean updateProduct(Product product) {
        product.setUpdateTime(new Date().toString());
        return updateById(product);
    }

    @Override
    public boolean deleteProduct(Long id) {
        return removeById(id);
    }
}
