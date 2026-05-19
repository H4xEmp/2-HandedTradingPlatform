package com.campus.system.controller;

import com.campus.system.common.Result;
import com.campus.system.entity.Review;
import com.campus.system.service.ReviewService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/api/review")
public class ReviewController {

    @Resource
    private ReviewService reviewService;

    @PostMapping("/add")
    public Result<?> add(HttpServletRequest request, @RequestBody Review review) {
        Long userId = (Long) request.getAttribute("userId");
        review.setReviewerId(userId);
        reviewService.addReview(review);
        return Result.success();
    }

    @GetMapping("/product/{productId}")
    public Result<?> productReviews(@PathVariable Long productId) {
        List<Review> reviews = reviewService.getProductReviews(productId);
        return Result.success(reviews);
    }

    @GetMapping("/user/{userId}")
    public Result<?> userReviews(@PathVariable Long userId) {
        List<Review> reviews = reviewService.getUserReviews(userId);
        return Result.success(reviews);
    }

    @GetMapping("/buyer-rating/{userId}")
    public Result<?> buyerRating(@PathVariable Long userId) {
        double rating = reviewService.getBuyerRating(userId);
        return Result.success(rating);
    }
}
