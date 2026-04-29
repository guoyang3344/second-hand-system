package com.example.secondhand.controller;

import com.example.secondhand.common.Response;
import com.example.secondhand.entity.Product;
import com.example.secondhand.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/product")
public class ProductController {

    @Autowired
    private ProductService productService;

    @GetMapping
    public Response<List<Product>> getAllProducts() {
        List<Product> products = productService.findAll();
        return Response.success(products);
    }

    @GetMapping("/{id}")
    public Response<Product> getProductById(@PathVariable Long id) {
        Product product = productService.findById(id);
        if (product != null) {
            return Response.success(product);
        }
        return Response.error(404, "商品不存在");
    }

    @PostMapping
    public Response<Product> createProduct(@RequestBody Product product) {
        Product savedProduct = productService.save(product);
        return Response.success("商品发布成功", savedProduct);
    }

    @PutMapping("/{id}")
    public Response<Product> updateProduct(@PathVariable Long id, @RequestBody Product product) {
        product.setId(id);
        Product updatedProduct = productService.update(product);
        return Response.success("商品更新成功", updatedProduct);
    }

    @DeleteMapping("/{id}")
    public Response<Void> deleteProduct(@PathVariable Long id) {
        productService.delete(id);
        return Response.success(null);
    }
}