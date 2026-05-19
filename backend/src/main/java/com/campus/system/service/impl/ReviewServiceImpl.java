package com.campus.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.system.common.exception.BusinessException;
import com.campus.system.entity.Order;
import com.campus.system.entity.Review;
import com.campus.system.mapper.ReviewMapper;
import com.campus.system.service.MerchantService;
import com.campus.system.service.OrderService;
import com.campus.system.service.ReviewService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class ReviewServiceImpl extends ServiceImpl<ReviewMapper, Review> implements ReviewService {

    @Resource
    private OrderService orderService;

    @Resource
    private MerchantService merchantService;

    @Override
    public void addReview(Review review) {
        Order order = orderService.getById(review.getOrderId());
        if (order == null || order.getStatus() != 3) {
            throw new BusinessException("订单未完成，无法评价");
        }

        Long reviewerId = review.getReviewerId();
        boolean isBuyer = order.getBuyerId().equals(reviewerId);
        boolean isSeller = order.getSellerId().equals(reviewerId);

        if (!isBuyer && !isSeller) {
            throw new BusinessException("无权评价此订单");
        }

        // 每个订单每人只能评价一次
        long count = count(new LambdaQueryWrapper<Review>()
                .eq(Review::getOrderId, review.getOrderId())
                .eq(Review::getReviewerId, reviewerId));
        if (count > 0) {
            throw new BusinessException("您已评价过此订单");
        }

        review.setProductId(order.getProductId());
        if (isBuyer) {
            // 买家评卖家
            review.setTargetId(order.getSellerId());
        } else {
            // 卖家评买家
            review.setTargetId(order.getBuyerId());
        }
        save(review);

        // 更新被评价方的综合评分
        if (isBuyer) {
            merchantService.updateRating(order.getSellerId());
        }
        // 卖家评买家 → 更新买家好评率
    }

    @Override
    public double getBuyerRating(Long userId) {
        // 查询以该用户为目标的评价（即该用户作为买家的评价）
        List<Review> reviews = list(new LambdaQueryWrapper<Review>()
                .eq(Review::getTargetId, userId)
                .ne(Review::getReviewerId, userId));
        double total = 0;
        int count = 0;
        for (Review r : reviews) {
            if (r.getRating() != null) {
                total += r.getRating();
                count++;
            }
        }
        return count > 0 ? total / count : 0;
    }

    @Override
    public List<Review> getProductReviews(Long productId) {
        return list(new LambdaQueryWrapper<Review>()
                .eq(Review::getProductId, productId)
                .orderByDesc(Review::getCreateTime));
    }

    @Override
    public List<Review> getUserReviews(Long targetId) {
        return list(new LambdaQueryWrapper<Review>()
                .eq(Review::getTargetId, targetId)
                .orderByDesc(Review::getCreateTime));
    }
}
