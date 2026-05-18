package com.campus.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.system.common.exception.BusinessException;
import com.campus.system.entity.Wallet;
import com.campus.system.entity.WalletRecord;
import com.campus.system.mapper.WalletMapper;
import com.campus.system.mapper.WalletRecordMapper;
import com.campus.system.service.WalletService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;

@Service
public class WalletServiceImpl extends ServiceImpl<WalletMapper, Wallet> implements WalletService {

    @Resource
    private WalletRecordMapper walletRecordMapper;

    @Override
    public Wallet getByUserId(Long userId) {
        return getOne(new LambdaQueryWrapper<Wallet>().eq(Wallet::getUserId, userId));
    }

    @Override
    @Transactional
    public void recharge(Long userId, BigDecimal amount) {
        Wallet wallet = getByUserId(userId);
        if (wallet == null) {
            throw new BusinessException("钱包不存在");
        }
        wallet.setBalance(wallet.getBalance().add(amount));
        updateById(wallet);
        addRecord(wallet.getId(), 1, amount, null, "充值");
    }

    @Override
    @Transactional
    public void pay(Long userId, BigDecimal amount, Long orderId) {
        Wallet wallet = getByUserId(userId);
        if (wallet == null) {
            throw new BusinessException("钱包不存在");
        }
        if (wallet.getBalance().compareTo(amount) < 0) {
            throw new BusinessException("余额不足");
        }
        wallet.setBalance(wallet.getBalance().subtract(amount));
        updateById(wallet);
        addRecord(wallet.getId(), 3, amount, orderId, "订单支付");
    }

    @Override
    @Transactional
    public void income(Long userId, BigDecimal amount, Long orderId) {
        Wallet wallet = getByUserId(userId);
        if (wallet == null) {
            throw new BusinessException("钱包不存在");
        }
        wallet.setBalance(wallet.getBalance().add(amount));
        updateById(wallet);
        addRecord(wallet.getId(), 4, amount, orderId, "订单收入");
    }

    @Override
    @Transactional
    public void refund(Long userId, BigDecimal amount, Long orderId) {
        Wallet wallet = getByUserId(userId);
        if (wallet == null) {
            throw new BusinessException("钱包不存在");
        }
        wallet.setBalance(wallet.getBalance().add(amount));
        updateById(wallet);
        addRecord(wallet.getId(), 5, amount, orderId, "订单退款");
    }

    @Override
    public List<WalletRecord> getRecords(Long userId) {
        Wallet wallet = getByUserId(userId);
        if (wallet == null) {
            throw new BusinessException("钱包不存在");
        }
        return walletRecordMapper.selectList(
                new LambdaQueryWrapper<WalletRecord>()
                        .eq(WalletRecord::getWalletId, wallet.getId())
                        .orderByDesc(WalletRecord::getCreateTime)
        );
    }

    private void addRecord(Long walletId, Integer type, BigDecimal amount, Long orderId, String description) {
        WalletRecord record = new WalletRecord();
        record.setWalletId(walletId);
        record.setType(type);
        record.setAmount(amount);
        record.setOrderId(orderId);
        record.setDescription(description);
        walletRecordMapper.insert(record);
    }
}
