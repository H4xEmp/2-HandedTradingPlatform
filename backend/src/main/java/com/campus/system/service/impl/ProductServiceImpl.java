package com.campus.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.system.common.exception.BusinessException;
import com.campus.system.entity.Product;
import com.campus.system.mapper.ProductMapper;
import com.campus.system.service.ProductService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {

    @Override
    public void publish(Product product) {
        product.setStatus(3); // 待审核
        product.setViewCount(0);
        save(product);
    }

    @Override
    public void updateProduct(Product product) {
        Product existing = getById(product.getId());
        if (existing == null) {
            throw new BusinessException("商品不存在");
        }
        if (!existing.getSellerId().equals(product.getSellerId())) {
            throw new BusinessException("无权修改此商品");
        }
        updateById(product);
    }

    @Override
    public void offShelf(Long productId, Long sellerId) {
        Product product = getById(productId);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        if (!product.getSellerId().equals(sellerId)) {
            throw new BusinessException("无权操作此商品");
        }
        Product update = new Product();
        update.setId(productId);
        update.setStatus(0);
        updateById(update);
    }

    @Override
    public IPage<Product> listProducts(int page, int size, String category, String keyword) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, 1);
        if (StringUtils.hasText(category)) {
            wrapper.eq(Product::getCategory, category);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Product::getTitle, keyword);
        }
        wrapper.orderByDesc(Product::getCreateTime);
        return page(new Page<>(page, size), wrapper);
    }

    @Override
    public IPage<Product> listMyProducts(int page, int size, Long sellerId, Integer status) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getSellerId, sellerId);
        if (status != null) {
            wrapper.eq(Product::getStatus, status);
        }
        wrapper.orderByDesc(Product::getCreateTime);
        return page(new Page<>(page, size), wrapper);
    }

    @Override
    public IPage<Product> listSellerProducts(int page, int size, Long sellerId, Integer status) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getSellerId, sellerId);
        if (status != null) {
            wrapper.eq(Product::getStatus, status);
        } else {
            wrapper.eq(Product::getStatus, 1);
        }
        wrapper.orderByDesc(Product::getCreateTime);
        return page(new Page<>(page, size), wrapper);
    }

    @Override
    public Product getDetail(Long productId) {
        Product product = getById(productId);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        // 浏览量+1
        Product update = new Product();
        update.setId(productId);
        update.setViewCount(product.getViewCount() + 1);
        updateById(update);
        product.setViewCount(product.getViewCount() + 1);
        return product;
    }
}
