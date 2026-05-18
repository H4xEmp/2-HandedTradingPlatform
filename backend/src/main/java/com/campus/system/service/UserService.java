package com.campus.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.system.entity.Merchant;
import com.campus.system.entity.User;

import java.util.Map;

public interface UserService extends IService<User> {

    Map<String, Object> register(String username, String password, String nickname, String email);

    Map<String, Object> register(String username, String password, String nickname, String email, Merchant merchantInfo);

    Map<String, Object> login(String username, String password);

    User getUserInfo(Long userId);

    void updateUserInfo(User user);

    void updatePassword(Long userId, String oldPassword, String newPassword);
}
