package com.campus.system.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.campus.system.common.Result;
import com.campus.system.entity.Order;
import com.campus.system.service.OrderService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Resource
    private OrderService orderService;

    @PostMapping("/create")
    public Result<?> create(HttpServletRequest request, @RequestBody Map<String, Object> params) {
        Long userId = (Long) request.getAttribute("userId");
        Long productId = Long.valueOf(params.get("productId").toString());
        Integer quantity = Integer.valueOf(params.getOrDefault("quantity", 1).toString());
        String remark = (String) params.get("remark");
        Order order = orderService.createOrder(userId, productId, quantity, remark);
        return Result.success(order);
    }

    @PostMapping("/pay/{id}")
    public Result<?> pay(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        orderService.payOrder(id, userId);
        return Result.success();
    }

    @PostMapping("/ship/{id}")
    public Result<?> ship(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        orderService.shipOrder(id, userId);
        return Result.success();
    }

    @PostMapping("/confirm/{id}")
    public Result<?> confirm(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        orderService.confirmReceive(id, userId);
        return Result.success();
    }

    @PostMapping("/cancel/{id}")
    public Result<?> cancel(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        orderService.cancelOrder(id, userId);
        return Result.success();
    }

    @PostMapping("/return/{id}")
    public Result<?> requestReturn(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        orderService.requestReturn(id, userId);
        return Result.success();
    }

    @PostMapping("/return/{id}/review")
    public Result<?> reviewReturn(HttpServletRequest request, @PathVariable Long id,
                                  @RequestBody Map<String, Object> body) {
        Long userId = (Long) request.getAttribute("userId");
        boolean approve = Boolean.TRUE.equals(body.get("approve"));
        orderService.reviewReturn(id, userId, approve);
        return Result.success();
    }

    @GetMapping("/buyer")
    public Result<?> buyerOrders(HttpServletRequest request,
                                 @RequestParam(defaultValue = "1") int page,
                                 @RequestParam(defaultValue = "10") int size,
                                 @RequestParam(required = false) Integer status) {
        Long userId = (Long) request.getAttribute("userId");
        IPage<Order> result = orderService.listBuyerOrders(page, size, userId, status);
        return Result.success(result);
    }

    @GetMapping("/seller")
    public Result<?> sellerOrders(HttpServletRequest request,
                                  @RequestParam(defaultValue = "1") int page,
                                  @RequestParam(defaultValue = "10") int size,
                                  @RequestParam(required = false) Integer status) {
        Long userId = (Long) request.getAttribute("userId");
        IPage<Order> result = orderService.listSellerOrders(page, size, userId, status);
        return Result.success(result);
    }
}
