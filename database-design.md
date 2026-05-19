# 校园二手交易市场 — 数据库设计文档

---

## 一、E-R 图（实体关系图）

```mermaid
erDiagram
    users ||--o| merchants : "升级为"
    users ||--|| wallets : "拥有"
    users ||--|| points : "拥有"
    users ||--o{ products : "发布"
    users ||--o{ orders : "购买(buyer)"
    users ||--o{ orders : "售出(seller)"
    users ||--o{ cart_items : "加入"
    users ||--o{ reviews : "评价(reviewer)"
    users ||--o{ reviews : "被评价(target)"
    users ||--o{ wallet_records : "产生"
    users ||--o{ point_records : "产生"
    products ||--o{ orders : "被购买"
    products ||--o{ cart_items : "被加入"
    orders ||--|| reviews : "产生"
    wallets ||--o{ wallet_records : "流水"
    merchants ||--|| merchant_levels : "属于"
    merchants }o--|| users : "对应"

    users {
        bigint id PK "用户ID"
        varchar username UK "用户名"
        varchar password "密码(MD5)"
        varchar nickname "昵称"
        varchar avatar "头像URL"
        varchar phone "手机号"
        varchar email "邮箱"
        tinyint role "角色 0-普通用户 1-商家 2-管理员"
        tinyint status "状态 0-禁用 1-正常 2-待审核"
        varchar name "真实姓名"
        varchar city "城市"
        tinyint gender "0-未知 1-男 2-女"
        char bank_account "银行账号(16位)"
        varchar student_id "学号"
        varchar school "学校"
        datetime create_time "创建时间"
        datetime update_time "更新时间"
    }

    merchants {
        bigint id PK "商家ID"
        bigint user_id UK "关联用户ID"
        bigint level_id FK "等级ID"
        int total_sales "累计销量"
        decimal rating "综合评分"
        varchar real_name "真实姓名"
        tinyint gender "1-男 2-女"
        varchar phone "手机号"
        char bank_account "银行账号"
        varchar business_license "营业执照图片"
        varchar id_card_image "身份证图片"
        tinyint audit_status "0-待审核 1-已通过 2-已拒绝"
        varchar audit_remark "审核备注"
        datetime create_time "创建时间"
    }

    merchant_levels {
        bigint id PK "等级ID"
        varchar level_name "等级名称"
        int min_score "最低积分门槛"
        decimal discount "折扣"
        decimal fee_rate "手续费率"
        varchar badge "徽章图标"
        varchar description "描述"
        datetime create_time "创建时间"
    }

    products {
        bigint id PK "商品ID"
        bigint seller_id FK "卖家ID"
        varchar title "标题"
        text description "描述"
        decimal price "售价"
        decimal original_price "原价"
        varchar category "分类"
        varchar images "图片URL(逗号分隔)"
        tinyint quality "成色 1-10"
        varchar condition_level "新旧描述"
        varchar size "尺寸"
        varchar usage_instructions "使用说明"
        tinyint negotiable "可否议价"
        int stock "库存"
        tinyint status "0-下架 1-在售 2-已售罄"
        int view_count "浏览量"
        datetime create_time "创建时间"
        datetime update_time "更新时间"
    }

    orders {
        bigint id PK "订单ID"
        varchar order_no UK "订单编号"
        bigint buyer_id FK "买家ID"
        bigint seller_id FK "卖家ID"
        bigint product_id FK "商品ID"
        int quantity "数量"
        decimal total_amount "总金额"
        decimal platform_fee "平台手续费"
        decimal seller_income "卖家到账"
        tinyint status "0-待付款 1-已付款 2-已发货 3-已完成 4-已取消 5-退款中"
        datetime pay_time "付款时间"
        datetime ship_time "发货时间"
        datetime finish_time "完成时间"
        datetime return_request_time "退货申请时间"
        datetime auto_confirm_deadline "自动确认截止"
        varchar remark "备注"
        datetime create_time "创建时间"
        datetime update_time "更新时间"
    }

    cart_items {
        bigint id PK
        bigint user_id FK "用户ID"
        bigint product_id FK "商品ID"
        int quantity "数量"
        datetime create_time
    }

    reviews {
        bigint id PK "评价ID"
        bigint order_id UK FK "订单ID"
        bigint reviewer_id FK "评价人ID"
        bigint target_id FK "被评价人ID"
        bigint product_id FK "商品ID"
        tinyint rating "商品评分(1-5)"
        tinyint service_rating "服务评分(1-5)"
        varchar content "评价内容"
        varchar images "图片"
        datetime create_time "创建时间"
    }

    wallets {
        bigint id PK "钱包ID"
        bigint user_id UK FK "用户ID"
        decimal balance "余额"
        decimal frozen_amount "冻结金额"
        datetime create_time
        datetime update_time
    }

    wallet_records {
        bigint id PK "流水ID"
        bigint wallet_id FK "钱包ID"
        tinyint type "1-充值 2-提现 3-支付 4-收入 5-退款"
        decimal amount "金额"
        bigint order_id FK "关联订单"
        varchar description "描述"
        datetime create_time
    }

    points {
        bigint id PK "积分ID"
        bigint user_id UK FK "用户ID"
        int balance "当前积分"
        int total_earned "累计获得"
        datetime create_time
        datetime update_time
    }

    point_records {
        bigint id PK "流水ID"
        bigint user_id FK "用户ID"
        tinyint type "1-购物奖励 2-签到 3-评价奖励 4-消费抵扣"
        int points "积分数"
        varchar description "描述"
        datetime create_time
    }
```

---

## 二、数据类图（UML 类图）

```mermaid
classDiagram
    class User {
        -Long id
        -String username
        -String password
        -String nickname
        -String avatar
        -String phone
        -String email
        -Integer role
        -Integer status
        -String name
        -String city
        -Integer gender
        -String bankAccount
        -String studentId
        -String school
        -LocalDateTime createTime
        -LocalDateTime updateTime
    }

    class Merchant {
        -Long id
        -Long userId
        -Long levelId
        -Integer totalSales
        -BigDecimal rating
        -String realName
        -Integer gender
        -String phone
        -String bankAccount
        -String businessLicense
        -String idCardImage
        -Integer auditStatus
        -String auditRemark
        -LocalDateTime createTime
    }

    class MerchantLevel {
        -Long id
        -String levelName
        -Integer minScore
        -BigDecimal discount
        -BigDecimal feeRate
        -String badge
        -String description
        -LocalDateTime createTime
    }

    class Product {
        -Long id
        -Long sellerId
        -String title
        -String description
        -BigDecimal price
        -BigDecimal originalPrice
        -String category
        -String images
        -Integer quality
        -String conditionLevel
        -String size
        -String usageInstructions
        -Integer negotiable
        -Integer stock
        -Integer status
        -Integer viewCount
        -LocalDateTime createTime
        -LocalDateTime updateTime
    }

    class Order {
        -Long id
        -String orderNo
        -Long buyerId
        -Long sellerId
        -Long productId
        -Integer quantity
        -BigDecimal totalAmount
        -BigDecimal platformFee
        -BigDecimal sellerIncome
        -Integer status
        -LocalDateTime payTime
        -LocalDateTime shipTime
        -LocalDateTime finishTime
        -LocalDateTime returnRequestTime
        -LocalDateTime autoConfirmDeadline
        -String remark
        -LocalDateTime createTime
        -LocalDateTime updateTime
    }

    class CartItem {
        -Long id
        -Long userId
        -Long productId
        -Integer quantity
        -LocalDateTime createTime
    }

    class Review {
        -Long id
        -Long orderId
        -Long reviewerId
        -Long targetId
        -Long productId
        -Integer rating
        -Integer serviceRating
        -String content
        -String images
        -LocalDateTime createTime
    }

    class Wallet {
        -Long id
        -Long userId
        -BigDecimal balance
        -BigDecimal frozenAmount
        -LocalDateTime createTime
        -LocalDateTime updateTime
    }

    class WalletRecord {
        -Long id
        -Long walletId
        -Integer type
        -BigDecimal amount
        -Long orderId
        -String description
        -LocalDateTime createTime
    }

    class Points {
        -Long id
        -Long userId
        -Integer balance
        -Integer totalEarned
        -LocalDateTime createTime
        -LocalDateTime updateTime
    }

    class PointRecord {
        -Long id
        -Long userId
        -Integer type
        -Integer points
        -String description
        -LocalDateTime createTime
    }

    User "1" --> "0..1" Merchant : 升级为商家
    User "1" --> "1" Wallet : 拥有
    User "1" --> "1" Points : 拥有
    User "1" --> "*" Product : 发布
    User "1" --> "*" Order : 购买
    User "1" --> "*" CartItem : 加入
    User "1" --> "*" Review : 评价
    User "1" --> "*" WalletRecord : 产生
    User "1" --> "*" PointRecord : 产生
    Merchant "*" --> "1" MerchantLevel : 属于
    Product "1" --> "*" Order : 被购
    Product "1" --> "*" CartItem : 暂存
    Order "1" --> "1" Review : 产生
    Wallet "1" --> "*" WalletRecord : 流水
```

---

## 三、数据表清单

| 表名 | 实体类 | 说明 | 核心关系 |
|------|--------|------|----------|
| `users` | User | 用户表（含普通用户/商家/管理员） | 被 merchants/products/orders/reviews 引用 |
| `merchants` | Merchant | 商家扩展信息（营业执照/身份证/审核） | `user_id` → users |
| `merchant_levels` | MerchantLevel | 商家5级费率（0.1%~1%） | 被 merchants 引用 |
| `products` | Product | 商品（标题/价格/成色/库存） | `seller_id` → users |
| `orders` | Order | 订单（含平台手续费/自动确认） | buyer/seller → users, product → products |
| `cart_items` | CartItem | 购物车（用户-商品唯一约束） | user → users, product → products |
| `reviews` | Review | 评价（双向：商品评分+服务态度） | reviewer/target → users, product → products |
| `wallets` | Wallet | 钱包（余额+冻结金额） | `user_id` → users, 1:1 |
| `wallet_records` | WalletRecord | 钱包流水（充值/提现/支付/收入/退款） | wallet → wallets |
| `points` | Points | 积分（1元=1积分，100积分=1元抵扣） | `user_id` → users, 1:1 |
| `point_records` | PointRecord | 积分流水（购物奖励/签到/评价/抵扣） | user → users |

## 四、核心关系说明

| 关系 | 类型 | 说明 |
|------|------|------|
| User ↔ Wallet | 1:1 | 注册时自动创建钱包 |
| User ↔ Points | 1:1 | 注册时自动创建积分账户 |
| User ↔ Merchant | 1:0..1 | 用户可升级为商家，扩展信息存 merchants 表 |
| User → Products | 1:N | 一个用户（商家）可发布多个商品 |
| User → Orders(buyer) | 1:N | 一个买家可下多个订单 |
| User → Orders(seller) | 1:N | 一个卖家对应多个售出订单 |
| Product → Orders | 1:N | 一个商品可被多次购买 |
| Order → Review | 1:1 | 每个订单产生一条评价 |
| Merchant → MerchantLevel | N:1 | 商家属于一个等级 |
| Wallet → WalletRecord | 1:N | 钱包流水记录 |
| User → Points → PointRecord | 1:1:N | 积分流水 |
