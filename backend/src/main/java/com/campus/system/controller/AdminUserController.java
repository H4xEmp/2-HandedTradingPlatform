package com.campus.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.system.common.Result;
import com.campus.system.common.exception.BusinessException;
import com.campus.system.entity.User;
import com.campus.system.service.UserService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/api/admin/user")
public class AdminUserController {

    @Resource
    private UserService userService;

    // 待审核用户列表
    @GetMapping("/pending")
    public Result<?> pending(HttpServletRequest request) {
        checkAdmin(request);
        List<User> list = userService.list(new LambdaQueryWrapper<User>().eq(User::getStatus, 2));
        list.forEach(u -> u.setPassword(null));
        return Result.success(list);
    }

    // 全部用户列表
    @GetMapping("/list")
    public Result<?> list(HttpServletRequest request,
                          @RequestParam(defaultValue = "1") int page,
                          @RequestParam(defaultValue = "10") int size,
                          @RequestParam(required = false) String keyword) {
        checkAdmin(request);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>()
                .ne(User::getRole, 2)
                .orderByDesc(User::getCreateTime);
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(User::getUsername, keyword).or().like(User::getNickname, keyword);
        }
        IPage<User> result = userService.page(new Page<>(page, size), wrapper);
        result.getRecords().forEach(u -> u.setPassword(null));
        return Result.success(result);
    }

    // 审核通过
    @PutMapping("/{id}/approve")
    public Result<?> approve(HttpServletRequest request, @PathVariable Long id) {
        checkAdmin(request);
        User u = new User();
        u.setId(id);
        u.setStatus(1);
        userService.updateById(u);
        return Result.success();
    }

    // 审核拒绝
    @PutMapping("/{id}/reject")
    public Result<?> reject(HttpServletRequest request, @PathVariable Long id) {
        checkAdmin(request);
        User u = new User();
        u.setId(id);
        u.setStatus(0);
        userService.updateById(u);
        return Result.success();
    }

    // 修改用户信息
    @PutMapping("/{id}")
    public Result<?> update(HttpServletRequest request, @PathVariable Long id, @RequestBody User user) {
        checkAdmin(request);
        user.setId(id);
        user.setPassword(null);
        userService.updateById(user);
        return Result.success();
    }

    // 删除用户
    @DeleteMapping("/{id}")
    public Result<?> delete(HttpServletRequest request, @PathVariable Long id) {
        checkAdmin(request);
        userService.removeById(id);
        return Result.success();
    }

    private void checkAdmin(HttpServletRequest request) {
        Integer role = (Integer) request.getAttribute("role");
        if (role == null || role != 2) throw new BusinessException(403, "无管理员权限");
    }
}
