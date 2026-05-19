package com.campus.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.system.entity.Order;

import java.util.List;

public interface OrderService extends IService<Order> {

    Order createOrder(Long buyerId, Long productId, Integer quantity, String remark);

    void payOrder(Long orderId, Long buyerId);

    void shipOrder(Long orderId, Long sellerId);

    void confirmReceive(Long orderId, Long buyerId);

    void cancelOrder(Long orderId, Long userId);

    IPage<Order> listBuyerOrders(int page, int size, Long buyerId, Integer status);

    IPage<Order> listSellerOrders(int page, int size, Long sellerId, Integer status);

    List<Order> createOrdersFromCart(Long buyerId, List<Long> cartItemIds);

    /** 从购物车下单，支持积分抵扣（返回包含折扣信息的map） */
    java.util.Map<String, Object> createOrdersFromCart(Long buyerId, List<Long> cartItemIds, int usePoints);

    void requestReturn(Long orderId, Long buyerId);

    void reviewReturn(Long orderId, Long sellerId, boolean approve);

    List<Order> findExpiredUnconfirmedOrders();
}
