# 小鸟购物系统 · 电商平台（Spring Boot 3 + Vue 3）

![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.4-6DB33F?logo=springboot&logoColor=white)
![Vue](https://img.shields.io/badge/Vue-3-42B883?logo=vuedotjs&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8-4479A1?logo=mysql&logoColor=white)
![License](https://img.shields.io/badge/License-MIT-blue)
![PRs Welcome](https://img.shields.io/badge/PRs-welcome-brightgreen)
[![build](https://github.com/Guoice44/bird-mall/actions/workflows/build.yml/badge.svg)](https://github.com/Guoice44/bird-mall/actions/workflows/build.yml)

> 毕业设计项目重构版：后端按业务域拆分为 11 个模块，前端重做为完整的购物平台界面，并集中修复了一批编译、分页、鉴权、越权、库存与退款流程上的问题。

> 一个前后端分离的多角色电商系统（消费者 / 商家 / 平台管理员），覆盖入驻审核、商品审核、按商家拆单、模拟支付、双级退款审核、收藏与统计等完整链路，适合作为 Spring Boot 3 + Vue 3 的学习范例与二次开发底座。

## 界面预览

| 商城首页 | 登录页 |
| --- | --- |
| ![商城首页](docs/screenshots/shop-home-light.png) | ![登录页](docs/screenshots/auth-login-light.png) |

| 平台后台 | 商家工作台 |
| --- | --- |
| ![平台后台](docs/screenshots/admin-console.png) | ![商家工作台](docs/screenshots/merchant-dark.png) |

> 更多截图见 `docs/screenshots/`（含深色主题）。

---

## 一、技术栈

| 层次 | 技术 |
| --- | --- |
| 后端 | Java 17、Spring Boot 3.4.4、MyBatis-Plus 3.5.12、MySQL 8、JWT（jjwt 0.11.5）、Bean Validation |
| 前端 | Vue 3、TypeScript、Vite 7、Vue Router、Element Plus（后台复用）、Axios |
| 鉴权 | 无状态 JWT + 自定义拦截器（`@PublicApi` / `@RequireRole`） |
| 密码 | BCrypt（只引入 `spring-security-crypto`，不启用整套 Spring Security） |
| 邮件 | Spring Mail + QQ 邮箱 SMTP（找回密码验证码，可切换为开发模式） |

---

## 二、目录结构

```
springboot
├── pom.xml                        # 依赖与构建（已修复非法 scope / 缺失依赖）
├── sql
│   ├── schema.sql                 # 全新部署建库脚本（12 张表）
│   └── migrations.sql             # 已有库增量升级（可重复执行）
├── src/main/java/com/guoxiaopeng/springboot
│   ├── SpringbootApplication.java
│   ├── common                     # 基础设施
│   │   ├── constant               # 角色、订单/商品/审核状态枚举
│   │   ├── exception              # BizException + 全局异常处理
│   │   ├── result                 # ApiResult / PageResult 统一响应
│   │   └── util                   # JwtUtils、Validators、ImageStorage、OrderNoUtils
│   ├── config                     # AppProperties、WebConfig(CORS/静态资源/拦截器)、MybatisPlusConfig、PasswordConfig
│   ├── security                   # LoginUser、UserContext、JwtAuthInterceptor、@PublicApi、@RequireRole
│   └── module                     # 业务域（每个域自带 controller/service/mapper/entity/vo）
│       ├── user                   # 注册登录、资料、后台用户管理
│       ├── address                # 收货地址
│       ├── merchant               # 入驻、审核、商家工作台
│       ├── product                # 商品、分类、图片
│       ├── cart                   # 购物车
│       ├── order                  # 下单（单商品/购物车拆单）、发货、收货、取消
│       ├── payment                # 模拟支付与流水
│       ├── refund                 # 退款（商家初审 + 平台终审）
│       ├── favorite               # 收藏
│       └── statistics             # 平台概览与商家经营数据
└── frontend-vue
    └── src
        ├── styles/theme.css       # 设计系统（颜色/字体/组件/Element Plus 主题）
        ├── api                    # http 封装 + 强类型接口 + 旧后台兼容层
        ├── store/session.ts       # 会话与购物车角标
        ├── utils/format.ts        # 金额/日期/状态/占位图
        ├── components             # 商城主视觉组件
        ├── views/shop             # 首页/列表/详情/购物车/结算/订单/收藏/个人中心
        ├── views/auth             # 登录 / 注册
        ├── views/admin            # 平台后台（保留原有功能，统一视觉）
        └── views/merchant         # 商家工作台（保留原有功能，统一视觉）
```

---

## 三、本次重构与修复清单

### 1. 构建与配置

1. `pom.xml` 中 Lombok 重复声明且 `<scope>true</scope>` 是非法作用域 —— 直接导致 Maven 无法读取工程；现已清理为单一 `optional` 依赖。
2. 缺失 JWT 依赖（删掉后又编译不过）—— 补齐 `jjwt-api/impl/jackson`。
3. 使用了 Spring Boot 2 的 `mybatis-plus-boot-starter` —— 与 Boot 3 / Spring 6.2 不兼容，启动即报 `Invalid value type for attribute 'factoryBeanObjectType'`；已换成 `mybatis-plus-spring-boot3-starter`。
4. 未注册分页插件 —— `selectPage()` 实际不做分页；新增 `MybatisPlusConfig`（含单页上限 100）。
5. `application.properties` 把数据库密码、JWT 密钥、上传目录写死 —— 改为 `application.yml` + 环境变量覆盖。
6. `spring.mvc.static-path-pattern=/**` 把所有请求交给静态资源处理器 —— 改为只映射 `/uploads/**` 与历史 `/avatars/**`。
7. `@ComponentScan` 覆盖了默认扫描范围，`common/config/security` 不会被扫描 —— 移除，交由 `@SpringBootApplication` 默认扫描。

### 2. 鉴权与安全

8. 旧的 `TokenFilter` 对所有请求强制校验 token：**未登录连商品都看不了**；401 只 setStatus 不返回 JSON；还在过滤器里重复手写 CORS 头。现改为注解驱动的 `JwtAuthInterceptor`。
9. 登录接口把整个 `SysUser` 塞进响应，**BCrypt 密码哈希被直接返回** —— 改为 `UserVO`，实体密码字段加 `@JsonIgnore`。
10. 30 多处接口各自解析 token + 查用户 —— 统一为 `UserContext.require()`。
11. `/order/list`、`/cart/*`、`/merchant/info`、`/merchant/product/list`、`/refund/list` 等直接信任前端传的 `userId/merchantId`，可越权查看他人订单、购物车、店铺数据 —— 全部改为以登录身份为准。
12. `checkUserBindMerchant()` 永远返回 `true`（注释里就写着"临时示例"）—— 移除此伪校验，改用真实的商品归属 SQL 判断。
13. `@RestControllerAdvice` 被误标在 `UserController` / `ProductController` 上，异常处理不生效且结构不统一 —— 移到独立的 `GlobalExceptionHandler`。
14. 头像上传只校验 `Content-Type`，可改扩展名上传任意文件，且保存路径写死 `D:/uploads`、返回 URL 写死 `localhost:8080` —— 增加扩展名白名单、随机文件名、可配置目录与相对 URL。

### 3. 订单 / 库存 / 退款

15. 库存"先查后改"存在并发超卖 —— 改为原子 SQL：`UPDATE ... SET stock = stock - ? WHERE stock >= ?`。
16. 订单只支持单商品，购物车里勾选多件**无法结算** —— 新增 `/order/createFromCart`，按商家拆单（与真实平台一致）。
17. 订单列表用 `selectOne` 查明细，遇到多条明细会抛 `TooManyResultsException`，且只返回首件商品 —— 改为按订单批量查询明细并返回 `items[]`。
18. 订单状态校验把"已取消(4)"排除、取消订单不回补库存、退款通过后订单不关闭 —— 统一状态机并在取消/退款时回补库存。
19. 支付只更新订单、不写流水；重复支付无防护 —— 新增 `payment_record` 落库 + `WHERE status = 0` 条件更新，并支持拆单后的批量支付 `/pay/payOrders`。
20. 退款可重复申请；商家可审核别家订单的退款；管理员终审前不校验商家结果 —— 补全归属校验、重复校验与双审核流程。
21. 商家发货不校验订单是否属于本店，也不校验是否全部为本店商品 —— 增加 `countMerchantItems` 判断。

### 4. 前端

22. 旧 axios 拦截器把 400/500 `resolve` 成"假成功"，`msg/message` 两套字段混用，商家 `id/merchantId` 混用 —— 重写为统一解包、统一报错、401 自动清理会话。
23. `/consumer` 单页面承载所有功能，没有真正的购物流程 —— 重做为首页 / 列表 / 详情 / 购物车 / 结算 / 订单 / 收藏 / 个人中心。
24. 各页面自行读写 localStorage，状态不同步 —— 抽出 `store/session.ts` 与购物车角标事件。
25. 管理员商品列表调用的是消费者接口，看不到"待审核"商品 —— 新增 `/product/admin/list`。
26. Vite 代理缺 `/uploads`、`/avatars`，头像与商品图 404 —— 已补全。
27. 接口路径与前端页面路由冲突：`/product/1`、`/cart`、`/orders`、`/merchant` 会被 Vite 直接代理到后端，页面打开变成一段 JSON —— 前端所有请求统一加 `/api` 前缀，代理只转发 `/api`，页面路由与接口彻底解耦。
28. 大量 `console.log`、`alert()`、无类型 `any` 与重复样式 —— 清理并统一为设计系统。
29. 商品无图或外链失效时页面破图 —— 增加 SVG 占位图与 `@error` 兜底（`utils/format.ts`）。
30. 通过局域网 IP（如 `192.168.1.8:5173`）访问时，POST 接口全部 403：浏览器会带上 `Origin`，而后端 CORS 白名单只写了 `localhost/127.0.0.1` → 改为 `allowedOriginPatterns("*")` 且关闭 Cookie 凭证（JWT 走 Authorization 头，不依赖 Cookie）。
31. `/order/list` 不传 `status` 时被误判为非法参数返回 400 —— 改为 `status == null` 表示“全部订单”。

### 5. 界面改版

- 新增设计系统 `styles/theme.css`：暖白背景 + 朱砂红品牌色 + 衬线标题，统一圆角、阴影、按钮、标签、分页、空状态。
- 商城前台：分类导航 + 轮播主视觉 + 快捷分类 + 精选卡位 + 商品墙 + 品牌说明 + 服务承诺页脚。
- 商品详情：多图画廊、价格区、数量步进器、加入购物车/立即购买、收藏、图文详情与售后说明。
- 购物车：单选/全选、库存受限的数量调整、批量删除、吸底结算栏。
- 结算页：地址选择与新增、按商家拆单提示、支付方式、收银台弹窗（模拟扫码）。
- 订单页：状态筛选、支付/取消/退款/确认收货/再次购买、物流与收货信息。
- 登录注册：品牌分屏 + 动态推荐商品 + 与后端一致的前端校验。
- 后台与商家工作台：保留原有全部功能，仅替换为同一套视觉语言（暖色卡片、圆角标签页、统一表格与按钮）。

---

## 四、启动方式

### 1. 数据库

已有数据库（旧版本）请执行增量脚本：

```bash
mysql -u root -p ecommerce_platform < sql/migrations.sql
```

全新部署请执行：

```bash
mysql -u root -p < sql/schema.sql
```

### 2. 后端

```bash
# 可选：覆盖默认配置
set DB_USERNAME=root
set DB_PASSWORD=你的密码
set JWT_SECRET=至少32字节的随机字符串
set UPLOAD_DIR=D:/uploads

mvn spring-boot:run
# 或打包：mvn clean package -DskipTests && java -jar target/ecommerce-platform-1.0.0.jar
```

后端默认端口 `8080`。

### 3. 前端

```bash
cd frontend-vue
npm install
npm run dev        # http://localhost:5173
npm run build      # 产物在 dist/
```

开发环境通过 Vite 代理访问后端：前端所有接口以 `/api` 开头，Vite 去掉前缀后转发到 `http://localhost:8080`，
页面路由（/cart、/orders、/product/1）不会再被代理规则误伤。

### 4. 生产部署（Nginx 示例）

```nginx
server {
    listen 80;
    root /var/www/bird-mall/dist;

    # 接口：去掉 /api 前缀后转发到后端
    location /api/ {
        proxy_pass http://127.0.0.1:8080/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }

    # 上传图片
    location /uploads/ { proxy_pass http://127.0.0.1:8080/uploads/; }
    location /avatars/ { proxy_pass http://127.0.0.1:8080/avatars/; }

    # 前端单页应用
    location / {
        try_files $uri $uri/ /index.html;
    }
}
```

### 5. 找回密码（邮箱验证码）

1. 登录页点击「忘记密码？」进入 `/forgot-password`；
2. 输入注册邮箱 → 后端生成 6 位数字验证码，写入 `password_reset_code` 表；
3. 配置了 QQ 邮箱 SMTP 授权码时真实发信；未配置时进入**开发模式**，验证码打印在后端日志：
   ```
   [DEV MODE] password reset code for xxx@qq.com is 123456 (valid 10 min).
   ```
4. 输入验证码 + 新密码 → 校验通过后重置密码并作废该邮箱所有验证码。

安全与限制：

- 同一邮箱 60 秒内只能发送一次，重新发送会作废旧验证码；
- 验证码 10 分钟有效，连续输错 5 次作废；
- 未注册邮箱也返回"发送成功"，避免被用来探测账号是否存在；
- 老账号可以在「个人中心 → 基本资料」补绑邮箱。

要启用真实发信，设置环境变量（QQ 邮箱 → 设置 → 账户 → 开启 SMTP 后生成授权码）：

```bash
set MAIL_AUTH_CODE=你的QQ邮箱SMTP授权码
# 可选：改发件邮箱
set MAIL_USERNAME=你的QQ邮箱@qq.com
```

> 授权码不是邮箱登录密码；未配置时系统不会尝试连接 SMTP，而是走开发模式。

### 6. 本次重构的验证记录

重构过程中使用临时 MySQL 实例 + 打包后的 jar 做过一轮接口级端到端验证，覆盖：

- 注册消费者 / 商家 / 管理员，三种角色登录；
- 商家提交入驻 → 管理员审核通过；
- 商家发布商品 → 平台审核上架 → 前台可见；
- 加购、修改数量、库存上限校验；
- 购物车结算按商家拆单 → 批量模拟支付 → 商家发货 → 确认收货；
- 消费者访问管理员接口返回 403，未登录访问购物车返回 401；
- 退款申请 → 商家初审 → 平台终审 → 订单关闭 + 库存回补（30 → 27，符合预期）；
- `/statistics/overview`、`/statistics/merchant` 数据与订单一致。

> 验证用临时数据库与脚本已清理，不随项目提交；实际部署按上面的步骤连接你自己的 MySQL 即可。

---

## 五、物流查询

商家发货时填写运单号，订单页显示物流单号；消费者点击「查看物流」后，直接在新标签页打开菜鸟裹裹 H5 查询页：

```
https://page.cainiao.com/guoguo/app-myexpress-taobao/express-detail.html?mailNo=运单号&cpCode=
```

由用户在菜鸟页面完成查询（如需滑块验证也在浏览器里完成），系统不再保存/抓取物流轨迹，避免第三方接口限流和风控问题。

## 六、主要接口（响应统一为 `{code, msg, data}`）

| 模块 | 方法 | 路径 | 说明 |
| --- | --- | --- | --- |
| 认证 | POST | `/user/login` | 登录，返回 `{token, user}` |
| 认证 | POST | `/user/register` | 注册（consumer / merchant） |
| 用户 | GET | `/user/info` | 当前登录用户 |
| 用户 | GET/POST | `/user/list`、`/user/updateStatus` | 管理员用户管理 |
| 地址 | GET/POST | `/user/address/list|add|update|delete|setDefault` | 收货地址 |
| 分类 | GET | `/category/tree`、`/category/list` | 分类树 / 直接子分类（公开） |
| 商品 | GET | `/product/list`、`/product/{id}`、`/product/recommend` | 商城商品（公开，仅上架） |
| 商品 | GET | `/product/admin/list` | 管理员商品列表（含待审核） |
| 商品 | POST | `/product/add|update|updateStatus` | 商家发布/修改、平台审核 |
| 购物车 | GET/POST | `/cart/list|add|update|delete|count` | 购物车 |
| 订单 | POST | `/order/create`、`/order/createFromCart` | 立即购买 / 购物车结算 |
| 订单 | GET | `/order/list`、`/order/detail/{id}` | 我的订单 / 详情 |
| 订单 | POST | `/order/cancel|confirmReceipt|updateStatus` | 取消 / 确认收货 / 商家发货 |
| 支付 | POST | `/pay/payOrder`、`/pay/payOrders` | 单笔 / 拆单批量支付 |
| 退款 | POST | `/order/refund`、`/refund/merchant/audit`、`/refund/admin/audit` | 申请与双审核 |
| 收藏 | GET/POST | `/favorite/list|add|remove|check` | 收藏 |
| 统计 | GET | `/statistics/overview`、`/statistics/merchant`、`/statistics/home` | 平台 / 商家 / 首页数据 |
| 商家 | GET/POST | `/merchant/info|submit|list|audit|product/list|order/list` | 工作台 |

---

## 七、演示流程建议

1. 注册消费者账号 → 首页浏览 → 收藏商品 → 加入购物车 → 结算并模拟支付 → 查看订单。
2. 注册商家账号（默认待审核）→ 在商家工作台提交入驻资料 → 管理员在后台审核通过 → 商家发布商品 → 平台审核上架。
3. 消费者下单 → 商家发货填写物流单号 → 消费者确认收货 → 售后：申请退款 → 商家初审 → 平台终审（订单关闭并回补库存）。

---

## 八、配置项一览

所有敏感配置都通过环境变量注入，仓库中不保存任何真实口令。启动前按需覆盖：

| 环境变量 | 默认值 | 说明 |
| --- | --- | --- |
| `SERVER_PORT` | `8080` | 后端端口 |
| `DB_URL` | `jdbc:mysql://localhost:3306/ecommerce_platform?...` | 数据库连接串 |
| `DB_USERNAME` | `root` | 数据库账号 |
| `DB_PASSWORD` | `123456` | 数据库密码（示例默认值，部署时务必覆盖） |
| `JWT_SECRET` | 内置演示密钥 | JWT 签名密钥，HS256 要求 ≥ 32 字节 |
| `JWT_EXPIRE_HOURS` | `24` | Token 有效期（小时） |
| `UPLOAD_DIR` | `D:/uploads` | 图片物理存储目录（Linux 建议 `/var/www/uploads`） |
| `CORS_ORIGINS` | `*` | 允许的前端来源，多个用英文逗号分隔 |
| `MAIL_HOST` / `MAIL_PORT` | `smtp.qq.com` / `465` | SMTP 服务 |
| `MAIL_USERNAME` | 空 | 发件邮箱；留空则不发信 |
| `MAIL_AUTH_CODE` | 空 | QQ 邮箱 SMTP 授权码；留空进入开发模式（验证码打印到日志） |

> 安全提示：`DB_PASSWORD` 与 `JWT_SECRET` 的默认值仅用于本地演示，正式环境请改用环境变量或外部配置中心，切勿把真实口令提交进仓库。

---

## 九、说明与限制

- 支付为**模拟流程**，不接入真实第三方支付；退款通过后仅在系统内关闭订单并回补库存。
- 评价、优惠券属于后续规划，当前版本未实现。
- 与论文对照用的旧代码备份、论文正文与本地日志均已在 `.gitignore` 中排除，不随开源仓库发布。

---

## 十、参与贡献

欢迎提 Issue 与 PR：

1. Fork 本仓库并从 `main` 拉出特性分支；
2. 保持现有代码风格（后端按 `module/*` 分域、前端统一走 `api/` 层）；
3. 提交前跑一遍 `mvn -q clean package -DskipTests` 与 `npm run build`；
4. 在 PR 描述里说明改动动机、影响范围与验证方式。

---

## 十一、开源协议

本项目基于 [MIT License](LICENSE) 开源，可自由用于学习、二次开发与商业项目，保留版权声明即可。

如果这个项目对你有帮助，点个 Star 就是最好的支持 ⭐

