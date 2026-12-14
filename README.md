# Retail API

一个用于代码审查练习的 Spring Boot 零售后端。项目使用内存仓储，重启后数据会恢复为初始样例；无需数据库即可启动。

## 运行

需要 Java 21 或更高版本。运行 `./mvnw spring-boot:run`，服务监听 `8080`。

## API 概览

- `GET /api/products`：支持 `keyword`、`category`、`page`、`size`、`sort` 筛选与分页；页码从 0 开始，搜索匹配商品名称、SKU 和描述（忽略大小写），只返回在售商品。排序值为 `name`、`price-asc`、`price-desc`、`newest`。
- `GET|POST|PUT /api/products[/{id}]`：商品查询与维护。SKU 忽略大小写且去除首尾空格后唯一；商品价格非负，库存非负。
- `PATCH /api/products/{id}/stock`：按增量调整库存，最终库存不得为负。
- `GET|POST|PUT|DELETE /api/customers[/{id}]`：客户维护；邮箱忽略大小写唯一，停用客户不可结账，普通查询只返回有效客户。
- `GET /api/customers/{id}/cart`：购物车；每个商品最多一行，数量为正整数，商品价格在结账时按最新目录价计算，`itemCount` 为商品总件数。
- `POST /api/customers/{id}/cart/items`、`PUT|DELETE /api/customers/{id}/cart/items/{productId}`：购物车项目维护；`PUT` 将数量设置为请求值。
- `POST /api/orders`：请求体含 `customerId`、`promotionCode`（可选）和 `shippingAddress`；只允许有效商品和有效客户结账，检查整单库存与优惠规则后创建待付款订单并扣减对应数量。
- 运费规则：小计满 50.00 元免运费，否则收取 5.99 元。金额精确到分。
- 优惠码不区分大小写；百分比按 `value` 的百分比计算，受 `maximumDiscount` 限制；必须在有效期内，且不能超过 `usageLimit`。
- `GET /api/orders/{id}`、`GET /api/customers/{id}/orders`、`POST /api/orders/{id}/cancel`：订单查询和取消，客户订单按最新优先。状态流转为 `PENDING -> PAID -> PROCESSING -> SHIPPED -> DELIVERED`；仅待付款或已付款订单可取消，取消需恢复库存，已付款订单退款。
- `POST /api/orders/{id}/returns`：仅已签收订单可在签收后 30 天内申请退货；每个订单只能申请一次。
- `GET /api/reports/sales?from=...&to=...`：按日期范围统计已完成（`DELIVERED`）订单；结束日期包含当天，平均订单金额按订单数计算，热销商品按该日期范围内的销量统计。

默认样例包括 5 个商品、3 位客户和 `WELCOME10` 优惠码。接口返回 JSON，错误响应包含 `code`、`message` 和时间戳。
