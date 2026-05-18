package com.campus.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.system.entity.Review;

import java.util.List;

public interface ReviewService extends IService<Review> {

    void addReview(Review review);

    List<Review> getProductReviews(Long productId);

    List<Review> getUserReviews(Long targetId);
}
