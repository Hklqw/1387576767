# 在线商城后端

基于 Spring Boot 3.x 的在线商城管理系统后端服务。

## 技术栈

- **框架**: Spring Boot 3.1.0
- **安全**: Spring Security + JWT
- **数据库**: MySQL 8.0+
- **ORM**: Spring Data JPA
- **文档**: SpringDoc OpenAPI (Swagger)
- **工具**: Lombok, Hutool

## 环境要求

- JDK 17+
- Maven 3.8+
- MySQL 8.0+

## 快速开始

### 1. 创建数据库

```sql
CREATE DATABASE online_mall CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 2. 配置数据库连接

修改 `src/main/resources/application.yml` 中的数据库配置：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/online_mall?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: root
    password: your_password
```

### 3. 运行项目

```bash
mvn spring-boot:run
```

或者打包运行：

```bash
mvn clean package
java -jar target/online-mall-1.0.0.jar
```

## 默认账号

系统首次启动时会自动创建默认账号：

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | admin123 |
| 普通用户 | user | user123 |

## API 文档

启动项目后访问：http://localhost:8080/swagger-ui.html

## 项目结构

```
src/main/java/com/mall/
├── config/          # 配置类
├── controller/      # REST 控制器
├── service/         # 业务逻辑层
├── repository/      # 数据访问层
├── entity/          # JPA 实体类
├── dto/             # 数据传输对象
├── security/        # 安全相关
├── init/            # 初始化
└── OnlineMallApplication.java
```

## API 端点

### 认证
- POST `/api/auth/login` - 用户登录
- POST `/api/auth/register` - 用户注册

### 用户管理（仅管理员）
- GET `/api/users` - 获取用户列表
- GET `/api/users/{id}` - 获取用户详情
- GET `/api/users/profile` - 获取当前用户信息
- PUT `/api/users/{id}` - 更新用户
- DELETE `/api/users/{id}` - 删除用户

### 商品管理
- GET `/api/products` - 获取商品列表
- GET `/api/products/{id}` - 获取商品详情
- POST `/api/products` - 创建商品（管理员）
- PUT `/api/products/{id}` - 更新商品（管理员）
- DELETE `/api/products/{id}` - 删除商品（管理员）
- PUT `/api/products/{id}/stock` - 更新库存（管理员）
- GET `/api/products/low-stock` - 获取低库存商品（管理员）

### 分类管理
- GET `/api/categories` - 获取分类列表
- GET `/api/categories/{id}` - 获取分类详情
- POST `/api/categories` - 创建分类（管理员）
- PUT `/api/categories/{id}` - 更新分类（管理员）
- DELETE `/api/categories/{id}` - 删除分类（管理员）

### 购物车
- GET `/api/cart` - 获取购物车
- POST `/api/cart` - 添加商品到购物车
- PUT `/api/cart/{id}` - 更新购物车项
- DELETE `/api/cart/{id}` - 删除购物车项
- DELETE `/api/cart` - 清空购物车

### 订单管理
- GET `/api/orders` - 获取订单列表
- GET `/api/orders/{id}` - 获取订单详情
- POST `/api/orders` - 创建订单
- PUT `/api/orders/{id}/pay` - 支付订单
- PUT `/api/orders/{id}/cancel` - 取消订单
- PUT `/api/orders/{id}/complete` - 完成订单（管理员）

### 统计分析（仅管理员）
- GET `/api/statistics/overview` - 获取仪表盘数据
- GET `/api/statistics/sales` - 获取销售趋势
- GET `/api/statistics/top-products` - 获取热销商品
