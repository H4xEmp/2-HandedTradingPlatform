package com.campus.system.controller;

import com.campus.system.common.Result;
import com.campus.system.entity.Merchant;
import com.campus.system.entity.User;
import com.campus.system.service.UserService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class UserController {

    @Resource
    private UserService userService;

    @PostMapping("/register")
    public Result<?> register(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = userService.register(params);
        return Result.success(result);
    }

    // 商家注册入口
    @PostMapping("/register/merchant")
    public Result<?> registerMerchant(@RequestBody Map<String, Object> params) {
        params.put("isMerchant", true);
        Map<String, Object> result = userService.register(params);
        return Result.success(result);
    }

    @PostMapping("/login")
    public Result<?> login(@RequestBody Map<String, String> params) {
        Map<String, Object> result = userService.login(params.get("username"), params.get("password"));
        return Result.success(result);
    }

    @GetMapping("/info")
    public Result<?> getUserInfo(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(userService.getUserInfo(userId));
    }

    @PutMapping("/info")
    public Result<?> updateUserInfo(HttpServletRequest request, @RequestBody User user) {
        Long userId = (Long) request.getAttribute("userId");
        user.setId(userId);
        userService.updateUserInfo(user);
        return Result.success();
    }

    @PutMapping("/password")
    public Result<?> updatePassword(HttpServletRequest request, @RequestBody Map<String, String> params) {
        Long userId = (Long) request.getAttribute("userId");
        userService.updatePassword(userId, params.get("oldPassword"), params.get("newPassword"));
        return Result.success();
    }

    /** 获取用户公开信息（昵称），用于聊天显示 */
    @GetMapping("/user/{id}")
    public Result<?> getUserById(@PathVariable Long id) {
        User user = userService.getById(id);
        if (user == null) return Result.error(404, "用户不存在");
        Map<String, Object> info = new java.util.HashMap<>();
        info.put("id", user.getId());
        info.put("nickname", user.getNickname() != null ? user.getNickname() : user.getUsername());
        return Result.success(info);
    }
}
