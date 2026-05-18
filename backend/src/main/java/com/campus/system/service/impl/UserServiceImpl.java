package com.campus.system.service.impl;

import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.system.common.JwtUtil;
import com.campus.system.common.exception.BusinessException;
import com.campus.system.entity.Merchant;
import com.campus.system.entity.Points;
import com.campus.system.entity.User;
import com.campus.system.entity.Wallet;
import com.campus.system.mapper.MerchantMapper;
import com.campus.system.mapper.PointsMapper;
import com.campus.system.mapper.UserMapper;
import com.campus.system.mapper.WalletMapper;
import com.campus.system.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Resource
    private JwtUtil jwtUtil;

    @Resource
    private WalletMapper walletMapper;

    @Resource
    private PointsMapper pointsMapper;

    @Resource
    private MerchantMapper merchantMapper;

    @Override
    @Transactional
    public Map<String, Object> register(String username, String password, String nickname, String email) {
        return register(username, password, nickname, email, null);
    }

    @Override
    @Transactional
    public Map<String, Object> register(String username, String password, String nickname, String email, Merchant merchantInfo) {
        long count = count(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (count > 0) {
            throw new BusinessException("用户名已存在");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(DigestUtil.md5Hex(password));
        user.setNickname(nickname);
        user.setEmail(email);
        user.setRole(merchantInfo != null ? 1 : 0);
        user.setStatus(2); // 待审核
        save(user);

        if (merchantInfo != null) {
            merchantInfo.setUserId(user.getId());
            merchantInfo.setLevelId(1L);
            merchantInfo.setTotalSales(0);
            merchantInfo.setRating(BigDecimal.valueOf(5.0));
            merchantInfo.setAuditStatus(0);
            merchantMapper.insert(merchantInfo);
        }

        // 初始化钱包
        Wallet wallet = new Wallet();
        wallet.setUserId(user.getId());
        wallet.setBalance(BigDecimal.ZERO);
        wallet.setFrozenAmount(BigDecimal.ZERO);
        walletMapper.insert(wallet);

        // 初始化积分
        Points points = new Points();
        points.setUserId(user.getId());
        points.setBalance(0);
        points.setTotalEarned(0);
        pointsMapper.insert(points);

        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", user);
        return result;
    }

    @Override
    public Map<String, Object> login(String username, String password) {
        User user = getOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (!user.getPassword().equals(DigestUtil.md5Hex(password))) {
            throw new BusinessException("密码错误");
        }
        if (user.getStatus() == 2) {
            throw new BusinessException("账号待审核，请等待管理员审核后登录");
        }
        if (user.getStatus() == 0) {
            throw new BusinessException("账号已被禁用");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        user.setPassword(null);
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", user);
        return result;
    }

    @Override
    public User getUserInfo(Long userId) {
        User user = getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setPassword(null);
        return user;
    }

    @Override
    public void updateUserInfo(User user) {
        user.setPassword(null);
        user.setRole(null);
        user.setStatus(null);
        updateById(user);
    }

    @Override
    public void updatePassword(Long userId, String oldPassword, String newPassword) {
        User user = getById(userId);
        if (!user.getPassword().equals(DigestUtil.md5Hex(oldPassword))) {
            throw new BusinessException("原密码错误");
        }
        User update = new User();
        update.setId(userId);
        update.setPassword(DigestUtil.md5Hex(newPassword));
        updateById(update);
    }
}
