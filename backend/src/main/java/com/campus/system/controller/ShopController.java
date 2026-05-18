package com.campus.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.campus.system.common.Result;
import com.campus.system.entity.Merchant;
import com.campus.system.entity.MerchantLevel;
import com.campus.system.entity.Product;
import com.campus.system.entity.Review;
import com.campus.system.entity.User;
import com.campus.system.entity.vo.ShopInfoVO;
import com.campus.system.service.*;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@RestController
@RequestMapping("/api/shop")
public class ShopController {

    @Resource
    private UserService userService;

    @Resource
    private ProductService productService;

    @Resource
    private MerchantService merchantService;

    @Resource
    private MerchantLevelService merchantLevelService;

    @Resource
    private ReviewService reviewService;

    @GetMapping("/{sellerId}")
    public Result<?> shopInfo(@PathVariable Long sellerId) {
        User user = userService.getById(sellerId);
        if (user == null) {
            return Result.error("商家不存在");
        }

        Merchant merchant = merchantService.getOrCreate(sellerId);
        MerchantLevel level = merchantLevelService.getById(merchant.getLevelId());

        // 在售商品数
        long productCount = productService.count(
                new LambdaQueryWrapper<Product>()
                        .eq(Product::getSellerId, sellerId)
                        .eq(Product::getStatus, 1)
        );

        // 最近评价
        List<Review> reviews = reviewService.getUserReviews(sellerId);

        // 计算商品平均评分
        BigDecimal productRating = BigDecimal.valueOf(5.0);
        if (!reviews.isEmpty()) {
            int total = reviews.stream().mapToInt(Review::getRating).sum();
            productRating = BigDecimal.valueOf(total).divide(BigDecimal.valueOf(reviews.size()), 1, RoundingMode.HALF_UP);
        }

        ShopInfoVO vo = new ShopInfoVO();
        vo.setSellerId(sellerId);
        vo.setNickname(user.getNickname());
        vo.setAvatar(user.getAvatar());
        vo.setLevelName(level != null ? level.getLevelName() : "1级");
        vo.setProductRating(productRating);
        vo.setServiceRating(merchant.getRating());
        vo.setTotalSales(merchant.getTotalSales());
        vo.setProductCount((int) productCount);
        vo.setRecentReviews(reviews.size() > 10 ? reviews.subList(0, 10) : reviews);
        return Result.success(vo);
    }

    @GetMapping("/{sellerId}/products")
    public Result<?> shopProducts(@PathVariable Long sellerId,
                                  @RequestParam(defaultValue = "1") int page,
                                  @RequestParam(defaultValue = "10") int size,
                                  @RequestParam(required = false) Integer status) {
        IPage<Product> result = productService.listSellerProducts(page, size, sellerId, status);
        return Result.success(result);
    }

    @GetMapping("/{sellerId}/reviews")
    public Result<?> shopReviews(@PathVariable Long sellerId) {
        List<Review> reviews = reviewService.getUserReviews(sellerId);
        return Result.success(reviews);
    }
}
