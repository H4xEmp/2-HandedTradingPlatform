package com.campus.system.controller;

import com.campus.system.common.Result;
import com.campus.system.entity.MerchantLevel;
import com.campus.system.service.MerchantLevelService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/api/admin/merchant-level")
public class AdminMerchantLevelController {

    @Resource
    private MerchantLevelService merchantLevelService;

    @GetMapping("/list")
    public Result<?> list() {
        List<MerchantLevel> levels = merchantLevelService.listAll();
        return Result.success(levels);
    }

    @PostMapping("/add")
    public Result<?> add(HttpServletRequest request, @RequestBody MerchantLevel level) {
        checkAdmin(request);
        merchantLevelService.addLevel(level);
        return Result.success();
    }

    @PutMapping("/update")
    public Result<?> update(HttpServletRequest request, @RequestBody MerchantLevel level) {
        checkAdmin(request);
        merchantLevelService.updateLevel(level);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(HttpServletRequest request, @PathVariable Long id) {
        checkAdmin(request);
        merchantLevelService.deleteLevel(id);
        return Result.success();
    }

    private void checkAdmin(HttpServletRequest request) {
        Integer role = (Integer) request.getAttribute("role");
        if (role == null || role != 2) {
            throw new com.campus.system.common.exception.BusinessException(403, "无管理员权限");
        }
    }
}
