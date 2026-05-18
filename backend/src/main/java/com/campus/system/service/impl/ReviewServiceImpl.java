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
        if (!order.getBuyerId().equals(review.getReviewerId())) {
            throw new BusinessException("只有买家可以评价");
        }

        long count = count(new LambdaQueryWrapper<Review>().eq(Review::getOrderId, review.getOrderId()));
        if (count > 0) {
            throw new BusinessException("该订单已评价");
        }

        review.setTargetId(order.getSellerId());
        review.setProductId(order.getProductId());
        save(review);

        // 更新商家综合评分
        merchantService.updateRating(order.getSellerId());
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
