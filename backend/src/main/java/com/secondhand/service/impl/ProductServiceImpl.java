package com.secondhand.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.secondhand.entity.Product;
import com.secondhand.mapper.ProductMapper;
import com.secondhand.service.ProductService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {

    @Override
    public Page<Product> getProductList(Integer pageNum, Integer pageSize, String category, String keyword, Integer status) {
        Page<Product> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Product> queryWrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(category) && !"all".equals(category)) {
            queryWrapper.eq(Product::getCategory, category);
        }

        if (StringUtils.hasText(keyword)) {
            queryWrapper.like(Product::getName, keyword)
                    .or().like(Product::getDescription, keyword);
        }

        if (status != null) {
            queryWrapper.eq(Product::getStatus, status);
        }

        queryWrapper.orderByDesc(Product::getCreateTime);

        return this.page(page, queryWrapper);
    }

    @Override
    public Product getProductDetail(Long id) {
        Product product = this.getById(id);
        if (product == null) {
            throw new RuntimeException("商品不存在");
        }
        return product;
    }

    @Override
    public Product publishProduct(Product product, Long adminId, String adminName) {
        product.setAdminId(adminId);
        product.setAdminName(adminName);
        product.setStatus(1);
        product.setViewCount(0);
        product.setCreateTime(LocalDateTime.now());
        product.setUpdateTime(LocalDateTime.now());
        product.setDeleted(0);

        this.save(product);
        return product;
    }

    @Override
    public Product updateProduct(Long id, Product product) {
        Product existProduct = this.getById(id);
        if (existProduct == null) {
            throw new RuntimeException("商品不存在");
        }

        product.setId(id);
        product.setUpdateTime(LocalDateTime.now());

        this.updateById(product);
        return this.getById(id);
    }

    @Override
    public boolean updateStatus(Long id, Integer status) {
        Product product = this.getById(id);
        if (product == null) {
            throw new RuntimeException("商品不存在");
        }

        product.setStatus(status);
        product.setUpdateTime(LocalDateTime.now());
        return this.updateById(product);
    }

    @Override
    public boolean incrementViewCount(Long id) {
        Product product = this.getById(id);
        if (product == null) {
            return false;
        }

        product.setViewCount(product.getViewCount() + 1);
        product.setUpdateTime(LocalDateTime.now());
        return this.updateById(product);
    }
}
