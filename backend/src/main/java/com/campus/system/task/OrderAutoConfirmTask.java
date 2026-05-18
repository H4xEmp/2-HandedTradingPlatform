package com.campus.system.task;

import com.campus.system.entity.Order;
import com.campus.system.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

@Slf4j
@Component
public class OrderAutoConfirmTask {

    @Resource
    private OrderService orderService;

    @Scheduled(cron = "0 0 * * * ?")
    public void autoConfirmOrders() {
        List<Order> expiredOrders = orderService.findExpiredUnconfirmedOrders();
        for (Order order : expiredOrders) {
            try {
                orderService.confirmReceive(order.getId(), order.getBuyerId());
                log.info("自动确认收货，订单号: {}", order.getOrderNo());
            } catch (Exception e) {
                log.error("自动确认失败，订单号: {}", order.getOrderNo(), e);
            }
        }
    }
}
