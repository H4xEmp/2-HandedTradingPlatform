package com.campus.system.entity.vo;

import com.campus.system.entity.Review;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class ShopInfoVO {

    private Long sellerId;
    private String nickname;
    private String avatar;
    private String levelName;
    private BigDecimal productRating;
    private BigDecimal serviceRating;
    private Integer totalSales;
    private Integer productCount;
    private List<Review> recentReviews;
}
