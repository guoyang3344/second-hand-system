package com.secondhand.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.secondhand.entity.Product;

public interface ProductService extends IService<Product> {

    Page<Product> getProductList(Integer pageNum, Integer pageSize, String category, String keyword, Integer status);

    Product getProductDetail(Long id);

    Product publishProduct(Product product, Long adminId, String adminName);

    Product updateProduct(Long id, Product product);

    boolean updateStatus(Long id, Integer status);

    boolean incrementViewCount(Long id);
}
