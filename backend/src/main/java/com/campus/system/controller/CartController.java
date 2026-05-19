package com.campus.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.system.common.Result;
import com.campus.system.common.exception.BusinessException;
import com.campus.system.entity.CartItem;
import com.campus.system.entity.Product;
import com.campus.system.entity.User;
import com.campus.system.entity.Wallet;
import com.campus.system.entity.vo.CartItemVO;
import com.campus.system.mapper.CartMapper;
import com.campus.system.service.OrderService;
import com.campus.system.service.ProductService;
import com.campus.system.service.UserService;
import com.campus.system.service.WalletService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Resource
    private CartMapper cartMapper;

    @Resource
    private ProductService productService;

    @Resource
    private OrderService orderService;

    @Resource
    private UserService userService;

    @Resource
    private WalletService walletService;

    @GetMapping
    public Result<?> list(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<CartItem> items = cartMapper.selectList(
                new LambdaQueryWrapper<CartItem>().eq(CartItem::getUserId, userId));

        List<CartItemVO> vos = items.stream().map(item -> {
            CartItemVO vo = new CartItemVO();
            vo.setId(item.getId());
            vo.setUserId(item.getUserId());
            vo.setProductId(item.getProductId());
            vo.setQuantity(item.getQuantity());
            vo.setCreateTime(item.getCreateTime());

            Product p = productService.getById(item.getProductId());
            if (p != null) {
                vo.setProductTitle(p.getTitle());
                vo.setProductPrice(p.getPrice());
                vo.setProductImage(p.getImages() != null ? p.getImages().split(",")[0] : null);
                vo.setProductStock(p.getStock());
                vo.setProductStatus(p.getStatus());
                vo.setSellerId(p.getSellerId());

                User seller = userService.getById(p.getSellerId());
                if (seller != null) {
                    vo.setSellerName(seller.getNickname() != null ? seller.getNickname() : seller.getUsername());
                }
            }
            return vo;
        }).collect(Collectors.toList());

        Wallet wallet = walletService.getByUserId(userId);
        Map<String, Object> result = new HashMap<>();
        result.put("items", vos);
        result.put("total", vos.stream()
                .filter(v -> v.getProductStatus() != null && v.getProductStatus() == 1)
                .map(v -> v.getProductPrice().multiply(BigDecimal.valueOf(v.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        result.put("walletBalance", wallet != null ? wallet.getBalance() : BigDecimal.ZERO);
        return Result.success(result);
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
        int usePoints = body.containsKey("usePoints") ? Integer.parseInt(body.get("usePoints").toString()) : 0;
        Map<String, Object> orderResult = orderService.createOrdersFromCart(userId, cartItemIds, usePoints);
        Wallet wallet = walletService.getByUserId(userId);
        orderResult.put("remainBalance", wallet != null ? wallet.getBalance() : BigDecimal.ZERO);
        return Result.success(orderResult);
    }
}
