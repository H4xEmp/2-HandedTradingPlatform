package com.campus.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.system.entity.Merchant;
import com.campus.system.entity.MerchantLevel;
import com.campus.system.entity.Review;
import com.campus.system.mapper.MerchantMapper;
import com.campus.system.mapper.MerchantLevelMapper;
import com.campus.system.mapper.ReviewMapper;
import com.campus.system.service.MerchantService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class MerchantServiceImpl extends ServiceImpl<MerchantMapper, Merchant> implements MerchantService {

    @Resource
    private MerchantLevelMapper merchantLevelMapper;

    @Resource
    private ReviewMapper reviewMapper;

    @Override
    public Merchant getByUserId(Long userId) {
        return getOne(new LambdaQueryWrapper<Merchant>().eq(Merchant::getUserId, userId));
    }

    @Override
    public Merchant getOrCreate(Long userId) {
        Merchant merchant = getByUserId(userId);
        if (merchant == null) {
            merchant = new Merchant();
            merchant.setUserId(userId);
            merchant.setLevelId(1L);
            merchant.setTotalSales(0);
            merchant.setRating(BigDecimal.valueOf(5.0));
            save(merchant);
        }
        return merchant;
    }

    @Override
    public BigDecimal getFeeRate(Long sellerId) {
        Merchant merchant = getByUserId(sellerId);
        // 普通用户（无商家记录或未审核通过）不收手续费
        if (merchant == null || merchant.getAuditStatus() != 1) {
            return BigDecimal.ZERO;
        }
        MerchantLevel level = merchantLevelMapper.selectById(merchant.getLevelId());
        return level != null ? level.getFeeRate() : BigDecimal.valueOf(0.001);
    }

    @Override
    public void updateRating(Long sellerId) {
        List<Review> reviews = reviewMapper.selectList(
                new LambdaQueryWrapper<Review>().eq(Review::getTargetId, sellerId)
        );
        if (reviews.isEmpty()) {
            return;
        }

        BigDecimal totalService = BigDecimal.ZERO;
        int count = 0;
        for (Review review : reviews) {
            if (review.getServiceRating() != null) {
                totalService = totalService.add(BigDecimal.valueOf(review.getServiceRating()));
                count++;
            }
        }

        if (count > 0) {
            BigDecimal avgRating = totalService.divide(BigDecimal.valueOf(count), 1, RoundingMode.HALF_UP);
            Merchant merchant = getOrCreate(sellerId);
            merchant.setRating(avgRating);
            updateById(merchant);
            // 评价变化后重新计算等级
            adjustLevel(sellerId, merchant);
        }
    }

    @Override
    public void incrementSales(Long sellerId, int count) {
        Merchant merchant = getOrCreate(sellerId);
        merchant.setTotalSales(merchant.getTotalSales() + count);
        updateById(merchant);
        // 销量变化后重新计算等级
        adjustLevel(sellerId, merchant);
    }

    /** 根据满意度和销量动态调整商家等级 */
    private void adjustLevel(Long sellerId, Merchant merchant) {
        // 查询所有等级，按 min_score 排序
        List<MerchantLevel> levels = merchantLevelMapper.selectList(
                new LambdaQueryWrapper<MerchantLevel>().orderByDesc(MerchantLevel::getMinScore));
        // 商家最低评分要求（低于此评分降级）
        BigDecimal ratingThreshold = BigDecimal.valueOf(3.5);
        // 升级评分要求
        BigDecimal upgradeThreshold = BigDecimal.valueOf(4.0);

        int totalSales = merchant.getTotalSales();
        BigDecimal rating = merchant.getRating() != null ? merchant.getRating() : BigDecimal.valueOf(5.0);

        Long newLevelId = 1L; // 默认1级
        for (MerchantLevel level : levels) {
            // 销量达标 且 评分 >= 升级阈值 → 可升级到此等级
            if (totalSales >= level.getMinScore() && rating.compareTo(upgradeThreshold) >= 0) {
                newLevelId = level.getId();
                break;
            }
            // 销量达标 但 评分一般 → 保持但不升级（使用上一轮结果）
            // 评分过低 → 降1级
        }
        // 评分过低 → 降级（不低于1级）
        if (rating.compareTo(ratingThreshold) < 0 && merchant.getLevelId() > 1) {
            newLevelId = merchant.getLevelId() - 1;
        }

        if (!newLevelId.equals(merchant.getLevelId())) {
            Merchant upd = new Merchant();
            upd.setId(merchant.getId());
            upd.setLevelId(newLevelId);
            updateById(upd);
            merchant.setLevelId(newLevelId);
        }
    }
}
