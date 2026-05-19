package com.campus.system.controller;

import com.campus.system.common.Result;
import com.campus.system.entity.Points;
import com.campus.system.entity.PointRecord;
import com.campus.system.service.PointsService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/api/points")
public class PointsController {

    @Resource
    private PointsService pointsService;

    @GetMapping("/balance")
    public Result<?> balance(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Points points = pointsService.getByUserId(userId);
        return Result.success(points);
    }

    @GetMapping("/records")
    public Result<?> records(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<PointRecord> records = pointsService.getRecords(userId);
        return Result.success(records);
    }
}
