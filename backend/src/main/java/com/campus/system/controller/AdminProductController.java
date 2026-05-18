package com.campus.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.system.common.Result;
import com.campus.system.common.exception.BusinessException;
import com.campus.system.entity.Product;
import com.campus.system.service.ProductService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/admin/product")
public class AdminProductController {

    @Resource
    private ProductService productService;

    @GetMapping("/pending")
    public Result<?> pending(HttpServletRequest request,
                             @RequestParam(defaultValue = "1") int page,
                             @RequestParam(defaultValue = "10") int size) {
        checkAdmin(request);
        IPage<Product> result = productService.page(new Page<>(page, size),
                new LambdaQueryWrapper<Product>().eq(Product::getStatus, 3).orderByDesc(Product::getCreateTime));
        return Result.success(result);
    }

    @PutMapping("/{id}/approve")
    public Result<?> approve(HttpServletRequest request, @PathVariable Long id) {
        checkAdmin(request);
        Product p = new Product();
        p.setId(id);
        p.setStatus(1);
        productService.updateById(p);
        return Result.success();
    }

    @PutMapping("/{id}/reject")
    public Result<?> reject(HttpServletRequest request, @PathVariable Long id) {
        checkAdmin(request);
        Product p = new Product();
        p.setId(id);
        p.setStatus(0);
        productService.updateById(p);
        return Result.success();
    }

    private void checkAdmin(HttpServletRequest request) {
        Integer role = (Integer) request.getAttribute("role");
        if (role == null || role != 2) throw new BusinessException(403, "无管理员权限");
    }
}
