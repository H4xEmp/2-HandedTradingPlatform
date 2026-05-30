package com.campus.system.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.system.common.exception.BusinessException;
import com.campus.system.entity.Order;
import com.campus.system.entity.Product;
import com.campus.system.mapper.CartMapper;
import com.campus.system.mapper.OrderMapper;
import com.campus.system.entity.CartItem;
import com.campus.system.service.MerchantService;
import com.campus.system.service.OrderService;
import com.campus.system.service.PointsService;
import com.campus.system.service.ProductService;
import com.campus.system.service.WalletService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    @Resource
    private ProductService productService;

    @Resource
    private WalletService walletService;

    @Resource
    private MerchantService merchantService;

    @Resource
    private CartMapper cartMapper;

    @Resource
    private PointsService pointsService;

    @Override
    @Transactional
    public List<Order> createOrdersFromCart(Long buyerId, List<Long> cartItemIds) {
        return (List<Order>) createOrdersFromCart(buyerId, cartItemIds, 0).get("orders");
    }

    @Override
    @Transactional
    public java.util.Map<String, Object> createOrdersFromCart(Long buyerId, List<Long> cartItemIds, int usePoints) {
        List<CartItem> items = cartMapper.selectBatchIds(cartItemIds);
        if (items.isEmpty()) throw new BusinessException("购物车为空");

        // 先校验所有商品并计算总金额
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem item : items) {
            if (!item.getUserId().equals(buyerId)) throw new BusinessException("无权操作");
            Product p = productService.getById(item.getProductId());
            if (p == null || p.getStatus() != 1) throw new BusinessException("商品 " + item.getProductId() + " 不存在或已下架");
            if (p.getStock() < item.getQuantity()) throw new BusinessException("商品 " + p.getTitle() + " 库存不足");
            total = total.add(p.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        }

        // 处理积分抵扣
        int discountYuan = 0;
        if (usePoints > 0) {
            com.campus.system.entity.Points userPoints = pointsService.getByUserId(buyerId);
            int maxUsable = Math.min(usePoints, userPoints != null ? userPoints.getBalance() : 0);
            // 取100的整数倍
            int usablePoints = (maxUsable / 100) * 100;
            if (usablePoints > 0) {
                discountYuan = pointsService.deductPoints(buyerId, usablePoints, null);
            }
        }

        // 实际应付金额
        BigDecimal payable = total.subtract(BigDecimal.valueOf(discountYuan));
        if (payable.compareTo(BigDecimal.ZERO) < 0) payable = BigDecimal.ZERO;

        // 一次性扣款
        walletService.pay(buyerId, payable, null);

        // 积分入账：1元=1分（按实付金额）
        int earnedPoints = payable.intValue();
        if (earnedPoints > 0) {
            pointsService.addPoints(buyerId, earnedPoints, 1, "购物奖励");
        }

        // 逐个创建订单（直接已完成）
        List<Order> orders = new java.util.ArrayList<>();
        for (CartItem item : items) {
            Product p = productService.getById(item.getProductId());
            BigDecimal orderAmount = p.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));

            // 按商家等级计算手续费并打款给卖家
            BigDecimal feeRate = merchantService.getFeeRate(p.getSellerId());
            BigDecimal platformFee = orderAmount.multiply(feeRate).setScale(2, RoundingMode.HALF_UP);
            BigDecimal sellerIncome = orderAmount.subtract(platformFee);
            walletService.income(p.getSellerId(), sellerIncome, null);
            merchantService.incrementSales(p.getSellerId(), item.getQuantity());

            Order order = new Order();
            order.setOrderNo(IdUtil.getSnowflakeNextIdStr());
            order.setBuyerId(buyerId);
            order.setSellerId(p.getSellerId());
            order.setProductId(p.getId());
            order.setQuantity(item.getQuantity());
            order.setTotalAmount(orderAmount);
            order.setStatus(3); // 直接已完成
            order.setPayTime(LocalDateTime.now());
            order.setFinishTime(LocalDateTime.now());
            order.setPlatformFee(platformFee);
            order.setSellerIncome(sellerIncome);
            save(order);

            // 扣库存
            Product upd = new Product();
            upd.setId(p.getId());
            upd.setStock(p.getStock() - item.getQuantity());
            if (upd.getStock() == 0) upd.setStatus(2);
            productService.updateById(upd);

            orders.add(order);
        }

        // 清除已下单的购物车项
        cartMapper.deleteBatchIds(cartItemIds);

        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("orders", orders);
        result.put("discountYuan", discountYuan);
        result.put("payable", payable);
        return result;
    }

    @Override
    @Transactional
    public Order createOrder(Long buyerId, Long productId, Integer quantity, String remark) {
        Product product = productService.getById(productId);
        if (product == null || product.getStatus() != 1) {
            throw new BusinessException("商品不存在或已下架");
        }
        if (product.getStock() < quantity) {
            throw new BusinessException("库存不足");
        }
        if (product.getSellerId().equals(buyerId)) {
            throw new BusinessException("不能购买自己的商品");
        }

        // 扣减库存
        Product update = new Product();
        update.setId(productId);
        update.setStock(product.getStock() - quantity);
        if (product.getStock() - quantity == 0) {
            update.setStatus(2);
        }
        productService.updateById(update);

        // 创建订单
        Order order = new Order();
        order.setOrderNo(IdUtil.getSnowflakeNextIdStr());
        order.setBuyerId(buyerId);
        order.setSellerId(product.getSellerId());
        order.setProductId(productId);
        order.setQuantity(quantity);
        order.setTotalAmount(product.getPrice().multiply(BigDecimal.valueOf(quantity)));
        order.setStatus(0);
        order.setRemark(remark);
        save(order);
        return order;
    }

    @Override
    @Transactional
    public void payOrder(Long orderId, Long buyerId) {
        Order order = getById(orderId);
        validateOrder(order, buyerId, 0);

        walletService.pay(buyerId, order.getTotalAmount(), orderId);

        // 积分入账：1元=1分
        int earnedPoints = order.getTotalAmount().intValue();
        if (earnedPoints > 0) {
            pointsService.addPoints(buyerId, earnedPoints, 1, "购物奖励");
        }

        // 按商家等级计算手续费，直接打款给卖家
        BigDecimal feeRate = merchantService.getFeeRate(order.getSellerId());
        BigDecimal platformFee = order.getTotalAmount().multiply(feeRate).setScale(2, RoundingMode.HALF_UP);
        BigDecimal sellerIncome = order.getTotalAmount().subtract(platformFee);
        walletService.income(order.getSellerId(), sellerIncome, orderId);
        merchantService.incrementSales(order.getSellerId(), order.getQuantity());

        Order update = new Order();
        update.setId(orderId);
        update.setStatus(3); // 直接已完成
        update.setPayTime(LocalDateTime.now());
        update.setFinishTime(LocalDateTime.now());
        update.setPlatformFee(platformFee);
        update.setSellerIncome(sellerIncome);
        updateById(update);
    }

    @Override
    public void shipOrder(Long orderId, Long sellerId) {
        Order order = getById(orderId);
        if (order == null || !order.getSellerId().equals(sellerId)) {
            throw new BusinessException("订单不存在或无权操作");
        }
        if (order.getStatus() != 1) {
            throw new BusinessException("订单状态不正确");
        }

        Order update = new Order();
        update.setId(orderId);
        update.setStatus(2);
        update.setShipTime(LocalDateTime.now());
        updateById(update);
    }

    @Override
    @Transactional
    public void confirmReceive(Long orderId, Long buyerId) {
        Order order = getById(orderId);
        validateOrder(order, buyerId, 2);

        // 按商家等级计算手续费
        BigDecimal feeRate = merchantService.getFeeRate(order.getSellerId());
        BigDecimal platformFee = order.getTotalAmount().multiply(feeRate).setScale(2, RoundingMode.HALF_UP);
        BigDecimal sellerIncome = order.getTotalAmount().subtract(platformFee);

        // 扣除手续费后打给卖家
        walletService.income(order.getSellerId(), sellerIncome, orderId);

        // 更新商家销量
        merchantService.incrementSales(order.getSellerId(), order.getQuantity());

        Order update = new Order();
        update.setId(orderId);
        update.setStatus(3);
        update.setFinishTime(LocalDateTime.now());
        update.setPlatformFee(platformFee);
        update.setSellerIncome(sellerIncome);
        updateById(update);
    }

    @Override
    @Transactional
    public void cancelOrder(Long orderId, Long userId) {
        Order order = getById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getBuyerId().equals(userId) && !order.getSellerId().equals(userId)) {
            throw new BusinessException("无权操作此订单");
        }
        if (order.getStatus() > 1) {
            throw new BusinessException("订单已发货，无法取消");
        }

        // 已付款：进入退款审核，等商家同意后才退款
        if (order.getStatus() == 1) {
            Order update = new Order();
            update.setId(orderId);
            update.setStatus(5);
            update.setReturnRequestTime(LocalDateTime.now());
            updateById(update);
            return;
        }

        // 未付款：直接取消，恢复库存
        Product product = productService.getById(order.getProductId());
        Product productUpdate = new Product();
        productUpdate.setId(product.getId());
        productUpdate.setStock(product.getStock() + order.getQuantity());
        productUpdate.setStatus(1);
        productService.updateById(productUpdate);

        Order update = new Order();
        update.setId(orderId);
        update.setStatus(4);
        updateById(update);
    }

    @Override
    public IPage<Order> listBuyerOrders(int page, int size, Long buyerId, Integer status) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getBuyerId, buyerId);
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        wrapper.orderByDesc(Order::getCreateTime);
        return page(new Page<>(page, size), wrapper);
    }

    @Override
    public IPage<Order> listSellerOrders(int page, int size, Long sellerId, Integer status) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getSellerId, sellerId);
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        wrapper.orderByDesc(Order::getCreateTime);
        return page(new Page<>(page, size), wrapper);
    }

    @Override
    @Transactional
    public void requestReturn(Long orderId, Long buyerId) {
        Order order = getById(orderId);
        if (order == null || !order.getBuyerId().equals(buyerId)) throw new BusinessException("订单不存在或无权操作");
        if (order.getStatus() != 3) throw new BusinessException("订单未完成，无法申请退货");
        if (order.getFinishTime() == null || order.getFinishTime().plusHours(24).isBefore(LocalDateTime.now())) {
            throw new BusinessException("已超过24小时退货期限");
        }
        Order update = new Order();
        update.setId(orderId);
        update.setStatus(5);
        update.setReturnRequestTime(LocalDateTime.now());
        updateById(update);
    }

    @Override
    @Transactional
    public void reviewReturn(Long orderId, Long sellerId, boolean approve) {
        Order order = getById(orderId);
        if (order == null || !order.getSellerId().equals(sellerId)) throw new BusinessException("订单不存在或无权操作");
        if (order.getStatus() != 5) throw new BusinessException("订单不在退款审核中");
        if (approve) {
            walletService.refund(order.getBuyerId(), order.getTotalAmount(), orderId);
            boolean isCancelRefund = order.getFinishTime() == null;
            if (isCancelRefund) {
                // 付款后取消：恢复库存，状态改为已取消
                Product product = productService.getById(order.getProductId());
                Product productUpdate = new Product();
                productUpdate.setId(product.getId());
                productUpdate.setStock(product.getStock() + order.getQuantity());
                productUpdate.setStatus(1);
                productService.updateById(productUpdate);
            }
            Order update = new Order();
            update.setId(orderId);
            update.setStatus(isCancelRefund ? 4 : 6);
            updateById(update);
        } else {
            // 拒绝：恢复到取消前的状态
            boolean isCancelRefund = order.getFinishTime() == null;
            Order update = new Order();
            update.setId(orderId);
            update.setStatus(isCancelRefund ? 1 : 3);
            updateById(update);
        }
    }

    @Override
    public List<Order> findExpiredUnconfirmedOrders() {
        return list(new LambdaQueryWrapper<Order>()
                .eq(Order::getStatus, 2)
                .le(Order::getAutoConfirmDeadline, LocalDateTime.now()));
    }

    private void validateOrder(Order order, Long userId, int expectedStatus) {
        if (order == null || !order.getBuyerId().equals(userId)) {
            throw new BusinessException("订单不存在或无权操作");
        }
        if (order.getStatus() != expectedStatus) {
            throw new BusinessException("订单状态不正确");
        }
    }
}
