package com.campus.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.system.entity.Merchant;

import java.math.BigDecimal;

public interface MerchantService extends IService<Merchant> {

    Merchant getByUserId(Long userId);

    Merchant getOrCreate(Long userId);

    BigDecimal getFeeRate(Long sellerId);

    void updateRating(Long sellerId);

    void incrementSales(Long sellerId, int count);
}
