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
        String username = (String) params.get("username");
        String password = (String) params.get("password");
        String nickname = (String) params.get("nickname");
        String email = (String) params.get("email");
        Boolean isMerchant = Boolean.TRUE.equals(params.get("isMerchant"));

        Merchant merchantInfo = null;
        if (isMerchant) {
            merchantInfo = new Merchant();
            merchantInfo.setRealName((String) params.get("realName"));
            merchantInfo.setPhone((String) params.get("phone"));
            merchantInfo.setBankAccount((String) params.get("bankAccount"));
            merchantInfo.setBusinessLicense((String) params.get("businessLicense"));
            merchantInfo.setIdCardImage((String) params.get("idCardImage"));
            Object gender = params.get("gender");
            if (gender != null) merchantInfo.setGender(Integer.valueOf(gender.toString()));
        }

        Map<String, Object> result = userService.register(username, password, nickname, email, merchantInfo);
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
}
