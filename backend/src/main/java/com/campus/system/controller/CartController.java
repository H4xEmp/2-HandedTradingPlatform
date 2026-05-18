package com.campus.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.system.common.Result;
import com.campus.system.common.exception.BusinessException;
import com.campus.system.entity.CartItem;
import com.campus.system.entity.Product;
import com.campus.system.mapper.CartMapper;
import com.campus.system.service.OrderService;
import com.campus.system.service.ProductService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Resource
    private CartMapper cartMapper;

    @Resource
    private ProductService productService;

    @Resource
    private OrderService orderService;

    @GetMapping
    public Result<?> list(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<CartItem> items = cartMapper.selectList(
                new LambdaQueryWrapper<CartItem>().eq(CartItem::getUserId, userId));
        return Result.success(items);
    }

    @PostMapping
    public Result<?> add(HttpServletRequest request, @RequestBody Map<String, Object> body) {
        Long userId = (Long) request.getAttribute("userId");
        Long productId = Long.valueOf(body.get("productId").toString());
        int quantity = body.containsKey("quantity") ? Integer.parseInt(body.get("quantity").toString()) : 1;

        Product product = productService.getById(productId);
        if (product == null || product.getStatus() != 1) throw new BusinessException("商品不存在或已下架");
        if (product.getSellerId().equals(userId)) throw new BusinessException("不能购买自己的商品");

        CartItem existing = cartMapper.selectOne(
                new LambdaQueryWrapper<CartItem>().eq(CartItem::getUserId, userId).eq(CartItem::getProductId, productId));
        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + quantity);
            cartMapper.updateById(existing);
        } else {
            CartItem item = new CartItem();
            item.setUserId(userId);
            item.setProductId(productId);
            item.setQuantity(quantity);
            cartMapper.insert(item);
        }
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<?> update(HttpServletRequest request, @PathVariable Long id,
                            @RequestBody Map<String, Integer> body) {
        Long userId = (Long) request.getAttribute("userId");
        CartItem item = cartMapper.selectById(id);
        if (item == null || !item.getUserId().equals(userId)) throw new BusinessException("无权操作");
        item.setQuantity(body.get("quantity"));
        cartMapper.updateById(item);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        CartItem item = cartMapper.selectById(id);
        if (item == null || !item.getUserId().equals(userId)) throw new BusinessException("无权操作");
        cartMapper.deleteById(id);
        return Result.success();
    }

    @PostMapping("/checkout")
    public Result<?> checkout(HttpServletRequest request, @RequestBody Map<String, Object> body) {
        Long userId = (Long) request.getAttribute("userId");
        @SuppressWarnings("unchecked")
        List<Integer> ids = (List<Integer>) body.get("cartItemIds");
        List<Long> cartItemIds = ids.stream().map(Long::valueOf).toList();
        List<?> orders = orderService.createOrdersFromCart(userId, cartItemIds);
        return Result.success(orders);
    }
}
