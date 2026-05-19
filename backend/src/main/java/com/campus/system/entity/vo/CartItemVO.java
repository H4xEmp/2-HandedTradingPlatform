package com.campus.system.entity.vo;

import com.campus.system.entity.CartItem;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
public class CartItemVO extends CartItem {

    private String productTitle;

    private BigDecimal productPrice;

    private String productImage;

    private Integer productStock;

    private Integer productStatus;

    private Long sellerId;

    private String sellerName;
}
