package com.campus.system.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.campus.system.common.Result;
import com.campus.system.entity.Merchant;
import com.campus.system.entity.Product;
import com.campus.system.entity.User;
import com.campus.system.service.MerchantService;
import com.campus.system.service.ProductService;
import com.campus.system.service.UserService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;

@RestController
@RequestMapping("/api/product")
public class ProductController {

    @Resource
    private ProductService productService;

    @Resource
    private UserService userService;

    @Resource
    private MerchantService merchantService;

    @PostMapping("/publish")
    public Result<?> publish(HttpServletRequest request, @RequestBody Product product) {
        Long userId = (Long) request.getAttribute("userId");
        Integer role = (Integer) request.getAttribute("role");
        if (role == null || role < 1) throw new com.campus.system.common.exception.BusinessException(403, "仅商家可发布商品");
        product.setSellerId(userId);
        productService.publish(product);
        return Result.success(product);
    }

    @PutMapping("/update")
    public Result<?> update(HttpServletRequest request, @RequestBody Product product) {
        Long userId = (Long) request.getAttribute("userId");
        product.setSellerId(userId);
        productService.updateProduct(product);
        return Result.success();
    }

    @PutMapping("/offShelf/{id}")
    public Result<?> offShelf(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        productService.offShelf(id, userId);
        return Result.success();
    }

    @GetMapping("/list")
    public Result<?> list(@RequestParam(defaultValue = "1") int page,
                          @RequestParam(defaultValue = "10") int size,
                          @RequestParam(required = false) String category,
                          @RequestParam(required = false) String keyword,
                          @RequestParam(required = false) String sort,
                          @RequestParam(required = false) BigDecimal minPrice,
                          @RequestParam(required = false) BigDecimal maxPrice) {
        IPage<Product> result = productService.listProducts(page, size, category, keyword, sort, minPrice, maxPrice);
        return Result.success(result);
    }

    @GetMapping("/my")
    public Result<?> myProducts(HttpServletRequest request,
                                @RequestParam(defaultValue = "1") int page,
                                @RequestParam(defaultValue = "10") int size,
                                @RequestParam(required = false) Integer status) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(productService.listMyProducts(page, size, userId, status));
    }

    @GetMapping("/detail/{id}")
    public Result<?> detail(@PathVariable Long id) {
        Product product = productService.getDetail(id);
        // 补充卖家名称
        if (product.getSellerId() != null) {
            User seller = userService.getById(product.getSellerId());
            if (seller != null) {
                product.setSellerName(seller.getNickname() != null ? seller.getNickname() : seller.getUsername());
            }
            Merchant merchant = merchantService.getByUserId(product.getSellerId());
            if (merchant != null) product.setTotalSales(merchant.getTotalSales());
        }
        return Result.success(product);
    }
}
