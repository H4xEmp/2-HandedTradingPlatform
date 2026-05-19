package com.campus.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.system.entity.Product;

import java.math.BigDecimal;

public interface ProductService extends IService<Product> {

    void publish(Product product);

    void updateProduct(Product product);

    void offShelf(Long productId, Long sellerId);

    IPage<Product> listProducts(int page, int size, String category, String keyword,
                                String sort, BigDecimal minPrice, BigDecimal maxPrice);

    IPage<Product> listMyProducts(int page, int size, Long sellerId, Integer status);

    IPage<Product> listSellerProducts(int page, int size, Long sellerId, Integer status);

    Product getDetail(Long productId);
}
