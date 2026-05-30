package com.campus.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.system.common.Result;
import com.campus.system.common.exception.BusinessException;
import com.campus.system.entity.Merchant;
import com.campus.system.entity.User;
import com.campus.system.service.MerchantService;
import com.campus.system.service.UserService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/merchant")
public class MerchantController {

    @Resource
    private MerchantService merchantService;

    @Resource
    private UserService userService;

    @PostMapping("/apply")
    public Result<?> apply(HttpServletRequest request, @RequestBody Merchant form) {
        Long userId = (Long) request.getAttribute("userId");
        if (merchantService.getByUserId(userId) != null) {
            throw new BusinessException("已提交过申请");
        }
        form.setUserId(userId);
        form.setLevelId(1L);
        form.setTotalSales(0);
        form.setRating(BigDecimal.valueOf(5.0));
        form.setAuditStatus(0);
        merchantService.save(form);
        return Result.success();
    }

    @GetMapping("/status")
    public Result<?> status(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Merchant m = merchantService.getByUserId(userId);
        return Result.success(m);
    }

    // 管理员接口
    @GetMapping("/admin/pending")
    public Result<?> pending(HttpServletRequest request) {
        checkAdmin(request);
        List<Merchant> list = merchantService.list(
                new LambdaQueryWrapper<Merchant>().eq(Merchant::getAuditStatus, 0));
        return Result.success(list);
    }

    @PutMapping("/admin/{id}/level")
    public Result<?> setLevel(HttpServletRequest request, @PathVariable Long id,
                              @RequestBody Map<String, Object> body) {
        checkAdmin(request);
        Merchant m = merchantService.getById(id);
        if (m == null) throw new BusinessException("记录不存在");
        m.setLevelId(Long.valueOf(body.get("levelId").toString()));
        merchantService.updateById(m);
        return Result.success();
    }

    @GetMapping("/admin/all")
    public Result<?> all(HttpServletRequest request) {
        checkAdmin(request);
        List<Merchant> list = merchantService.list(
                new LambdaQueryWrapper<Merchant>().eq(Merchant::getAuditStatus, 1));
        return Result.success(list);
    }

    @PutMapping("/admin/{id}/approve")
    public Result<?> approve(HttpServletRequest request, @PathVariable Long id) {
        checkAdmin(request);
        Merchant m = merchantService.getById(id);
        if (m == null) throw new BusinessException("记录不存在");
        m.setAuditStatus(1);
        merchantService.updateById(m);
        // 升级用户角色为商家
        User u = new User();
        u.setId(m.getUserId());
        u.setRole(1);
        userService.updateById(u);
        return Result.success();
    }

    @PutMapping("/admin/{id}/reject")
    public Result<?> reject(HttpServletRequest request, @PathVariable Long id,
                            @RequestBody(required = false) Map<String, String> body) {
        checkAdmin(request);
        Merchant m = merchantService.getById(id);
        if (m == null) throw new BusinessException("记录不存在");
        m.setAuditStatus(2);
        if (body != null) m.setAuditRemark(body.get("remark"));
        merchantService.updateById(m);
        return Result.success();
    }

    private void checkAdmin(HttpServletRequest request) {
        Integer role = (Integer) request.getAttribute("role");
        if (role == null || role != 2) throw new BusinessException(403, "无管理员权限");
    }
}
