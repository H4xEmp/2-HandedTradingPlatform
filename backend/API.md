# 校园二手交易市场 API 文档

Base URL: `http://localhost:8080/api`

所有需要登录的接口须在请求头携带：
```
Authorization: Bearer <token>
```

---

## 认证模块 `/auth`

### 登录
`POST /auth/login`

请求体：
```json
{ "username": "string", "password": "string" }
```
响应：
```json
{ "code": 200, "data": { "token": "string", "username": "string", "role": "USER|MERCHANT", "status": "PENDING|ACTIVE|REJECTED" } }
```
> 登录时若 `status` 为 `PENDING` 或 `REJECTED`，不返回 token，前端展示对应提示。

### 普通用户注册
`POST /auth/register`

请求体：
```json
{ "username": "string", "name": "string", "phone": "string", "email": "string", "city": "string", "gender": "MALE|FEMALE|OTHER", "bankAccount": "string", "password": "string" }
```
> 注册后状态为 `PENDING`，需管理员审核。

### 商家注册
`POST /auth/register/merchant`

请求体：
```json
{ "username": "string", "name": "string", "gender": "MALE|FEMALE", "phone": "string", "bankAccount": "string", "idCardUrl": "string", "licenseUrl": "string", "password": "string" }
```
> 注册后状态为 `PENDING`，需管理员审核。

### 退出
`POST /auth/logout` 🔒

---

## 管理员模块 `/admin`（预留）

### 待审核用户列表
`GET /admin/users/pending` 🔒管理员

### 审核通过
`PUT /admin/users/{id}/approve` 🔒管理员

### 审核拒绝
`PUT /admin/users/{id}/reject` 🔒管理员

请求体：`{ "reason": "string" }`

---

## 商品模块 `/products`

### 商品列表
`GET /products`

查询参数：

| 参数 | 类型 | 说明 |
|------|------|------|
| page | int | 页码，默认 1 |
| size | int | 每页数量，默认 12 |
| keyword | string | 标题关键词 |
| category | string | 分类 |
| sort | string | `createdAt` / `priceAsc` / `priceDesc` |
| minPrice | number | 最低价格 |
| maxPrice | number | 最高价格 |

响应：
```json
{
  "code": 200,
  "data": {
    "records": [{ "id": 1, "title": "", "price": 0, "category": "", "imageUrl": "", "status": "AVAILABLE", "sellerName": "", "createdAt": "" }],
    "total": 100
  }
}
```

### 商品详情
`GET /products/{id}`

响应 data 字段额外包含：`description`、`sellerId`、`contact`

### 发布商品
`POST /products` 🔒

请求体：
```json
{ "title": "", "category": "", "price": 0, "description": "", "contact": "", "imageUrl": "" }
```

### 更新商品
`PUT /products/{id}` 🔒

请求体同发布，可只传需要更新的字段（如 `{ "status": "SOLD" }`）

### 删除商品
`DELETE /products/{id}` 🔒

### 我的商品
`GET /products/my` 🔒

返回当前登录用户发布的所有商品列表。

---

## 留言模块 `/messages`

### 发送留言
`POST /messages` 🔒

请求体：
```json
{ "receiverId": 1, "productId": 1, "content": "string" }
```

### 我的消息
`GET /messages` 🔒

返回发给当前用户的所有留言，每条包含：`senderName`、`productTitle`、`content`、`createdAt`

---

## 文件上传 `/upload`

### 上传图片
`POST /upload` 🔒

请求格式：`multipart/form-data`，字段名 `file`

响应：
```json
{ "code": 200, "data": "https://..." }
```

---

## 统一响应格式

```json
{ "code": 200, "message": "success", "data": {} }
```

错误时 `code` 为非 200，`message` 为错误描述。

🔒 = 需要登录
