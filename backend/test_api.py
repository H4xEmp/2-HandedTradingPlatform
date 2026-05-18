import urllib.request, json

def post(url, data, token=None):
    body = json.dumps(data, ensure_ascii=False).encode('utf-8')
    req = urllib.request.Request(url, data=body, headers={'Content-Type': 'application/json; charset=utf-8'})
    if token:
        req.add_header('Authorization', 'Bearer ' + token)
    with urllib.request.urlopen(req) as r:
        return json.loads(r.read().decode('utf-8'))

def get(url, token=None):
    req = urllib.request.Request(url)
    if token:
        req.add_header('Authorization', 'Bearer ' + token)
    with urllib.request.urlopen(req) as r:
        return json.loads(r.read().decode('utf-8'))

base = 'http://localhost:8080/api'

print("=== 1. 注册卖家 ===")
r = post(base+'/user/register', {'username':'seller1','password':'123456','nickname':'卖家小王','studentId':'2024001','school':'XX大学'})
print(f"code={r['code']} msg={r.get('message','')}")
seller_token = r['data']['token']
seller_id = r['data']['user']['id']

print("\n=== 2. 注册买家 ===")
r = post(base+'/user/register', {'username':'buyer1','password':'123456','nickname':'买家小李','studentId':'2024002','school':'XX大学'})
print(f"code={r['code']}")
buyer_token = r['data']['token']

print("\n=== 3. 买家充值 100 元 ===")
r = post(base+'/wallet/recharge', {'amount': 100}, buyer_token)
print(f"code={r['code']}")

print("\n=== 4. 卖家发布商品 ===")
r = post(base+'/product/publish', {
    'title': '二手高数教材', 'category': '书籍', 'price': 15.00, 'originalPrice': 45.00,
    'conditionLevel': '九成新', 'stock': 2, 'negotiable': 1, 'usageInstructions': '无笔记，品相好'
}, seller_token)
print(f"code={r['code']} 商品ID={r['data']['id'] if r['data'] else None}")
product_id = r['data']['id']

print("\n=== 5. 查看店铺 ===")
r = get(f"{base}/shop/{seller_id}")
d = r['data']
print(f"code={r['code']} 等级={d['levelName']} 在售商品={d['productCount']} 服务评分={d['serviceRating']}")

print("\n=== 6. 买家下单 ===")
r = post(base+'/order/create', {'productId': product_id, 'quantity': 1}, buyer_token)
print(f"code={r['code']} 订单ID={r['data']['id'] if r['data'] else r['message']}")
order_id = r['data']['id']

print("\n=== 7. 买家付款 ===")
r = post(f"{base}/order/pay/{order_id}", {}, buyer_token)
print(f"code={r['code']}")

print("\n=== 8. 卖家发货 ===")
r = post(f"{base}/order/ship/{order_id}", {}, seller_token)
print(f"code={r['code']}")

print("\n=== 9. 买家确认收货 ===")
r = post(f"{base}/order/confirm/{order_id}", {}, buyer_token)
print(f"code={r['code']}")

print("\n=== 10. 验证卖家到账（15元 - 0.1%手续费0.02 = 14.98）===")
r = get(f"{base}/wallet/balance", seller_token)
print(f"卖家余额={r['data']['balance']}（预期 14.99）")

print("\n=== 11. 买家评价（商品5星 + 服务4星）===")
r = post(base+'/review/add', {'orderId': order_id, 'rating': 5, 'serviceRating': 4, 'content': '商品不错，发货快'}, buyer_token)
print(f"code={r['code']}")

print("\n=== 12. 再查店铺，验证评分和销量更新 ===")
r = get(f"{base}/shop/{seller_id}")
d = r['data']
print(f"服务评分={d['serviceRating']} 销量={d['totalSales']} 近期评价数={len(d['recentReviews'])}")

print("\n=== 13. 商家等级列表 ===")
r = get(f"{base}/admin/merchant-level/list")
for lv in r['data']:
    print(f"  {lv['levelName']} 手续费={float(lv['feeRate'])*100}%")

print("\n全部测试完成")
