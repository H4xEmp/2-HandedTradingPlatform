package com.campus.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.system.entity.Wallet;
import com.campus.system.entity.WalletRecord;

import java.math.BigDecimal;
import java.util.List;

public interface WalletService extends IService<Wallet> {

    Wallet getByUserId(Long userId);

    void recharge(Long userId, BigDecimal amount);

    void pay(Long userId, BigDecimal amount, Long orderId);

    void income(Long userId, BigDecimal amount, Long orderId);

    void refund(Long userId, BigDecimal amount, Long orderId);

    List<WalletRecord> getRecords(Long userId);
}
