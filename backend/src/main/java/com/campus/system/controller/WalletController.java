package com.campus.system.controller;

import com.campus.system.common.Result;
import com.campus.system.common.exception.BusinessException;
import com.campus.system.entity.Wallet;
import com.campus.system.entity.WalletRecord;
import com.campus.system.service.WalletService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/wallet")
public class WalletController {

    @Resource
    private WalletService walletService;

    @GetMapping("/balance")
    public Result<?> balance(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Wallet wallet = walletService.getByUserId(userId);
        return Result.success(wallet);
    }

    @PostMapping("/recharge")
    public Result<?> recharge(HttpServletRequest request, @RequestBody Map<String, Object> params) {
        Long userId = (Long) request.getAttribute("userId");
        BigDecimal amount = new BigDecimal(params.get("amount").toString());
        walletService.recharge(userId, amount);
        return Result.success();
    }

    /** 管理员给指定用户充值 */
    @PostMapping("/admin/recharge")
    public Result<?> adminRecharge(HttpServletRequest request, @RequestBody Map<String, Object> params) {
        checkAdmin(request);
        Long targetUserId = Long.valueOf(params.get("userId").toString());
        BigDecimal amount = new BigDecimal(params.get("amount").toString());
        walletService.recharge(targetUserId, amount);
        return Result.success();
    }

    @GetMapping("/records")
    public Result<?> records(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<WalletRecord> records = walletService.getRecords(userId);
        return Result.success(records);
    }

    private void checkAdmin(HttpServletRequest request) {
        Integer role = (Integer) request.getAttribute("role");
        if (role == null || role != 2) throw new BusinessException(403, "无管理员权限");
    }
}
