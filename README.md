# 业鉴后端服务

> 业鉴微信小程序后端 —— DDD 领域驱动单体架构，SaaS 多小区支持

## 技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Java | 17 | LTS |
| Spring Boot | 3.2.x | 核心框架 |
| MyBatis-Plus | 3.5.x | ORM + 多租户拦截器 |
| Sa-Token | 1.38.x | 轻量认证框架 |
| MySQL | 8.0 | 主存储 |
| Redis | 7.x | 缓存/会话/分布式锁 |
| MinIO | latest | 对象存储（凭证/图片/语音） |
| RabbitMQ | 3.x | 异步任务（SLA检测/消息推送/存证上链） |
| TBaaS | - | 腾讯云区块链存证 |
| Knife4j | 4.x | API 文档 |

## 项目结构

```
yejian-server/
├── yejian-boot/                    # 启动模块
├── yejian-common/                  # 通用基础设施
│   ├── yejian-common-core/         # 响应封装、异常、枚举
│   ├── yejian-common-redis/        # Redis 配置
│   ├── yejian-common-mybatis/      # MyBatis-Plus 多租户
│   ├── yejian-common-minio/        # 文件存储
│   ├── yejian-common-wx/           # 微信 SDK
│   └── yejian-common-tbaas/        # 区块链存证
├── yejian-domain-identity/         # 身份领域：登录、四级核验
├── yejian-domain-vote/             # 投票领域：表决、存证
├── yejian-domain-repair/           # 报修领域：工单、SLA
├── yejian-domain-finance/          # 财务领域：收支、联署
├── yejian-domain-payment/          # 缴费领域：支付
├── yejian-admin-api/               # 后台管理 API
├── sql/                            # 数据库初始化脚本
├── docker-compose.yml              # Docker 编排
└── Dockerfile                      # 容器构建
```

## 快速开始

### 前置条件

- JDK 17+
- Maven 3.9+
- MySQL 8.0
- Redis 7.x

### 方式一：Docker 一键启动（推荐）

```bash
# 启动所有基础设施 + 后端服务
docker compose up -d

# 查看日志
docker compose logs -f yejian-server
```

### 方式二：本地开发

1. **启动基础设施**
   ```bash
   docker compose up -d mysql redis minio rabbitmq
   ```

2. **初始化数据库**
   ```bash
   mysql -u root -pyejian123 < sql/init.sql
   ```

3. **编译运行**
   ```bash
   mvn clean package -DskipTests
   java -jar yejian-boot/target/yejian-server.jar
   ```

4. **验证启动**
   - API 文档：http://localhost:8080/doc.html
   - 健康检查：http://localhost:8080/actuator/health

## API 概览

| 模块 | 路径前缀 | 说明 |
|------|---------|------|
| 认证 | `/api/auth` | 微信登录、四级核验 |
| 投票 | `/api/vote` | 列表、详情、表决、发起 |
| 报修 | `/api/repair` | 列表、创建、接单、评价 |
| 财务 | `/api/finance` | 列表、详情、汇总、联署 |
| 缴费 | `/api/payment` | 列表、详情、支付 |

详细接口文档见 Swagger：http://localhost:8080/doc.html

## 多租户设计

- 所有业务表含 `community_id` 字段
- MyBatis-Plus `TenantLineInnerInterceptor` 自动注入租户条件
- `sys_user` / `sys_community` / `sys_config` 为系统表，不参与租户过滤
- 超级管理员 (`super_admin`) 可跨租户操作

## 认证流程

```
小程序 wx.login() → code → /api/auth/wx-login → JWT token
                                        ↓
                               Sa-Token 会话管理
                                        ↓
后续请求 Authorization: Bearer {token}
```

## 环境配置

| 配置项 | 开发默认值 | 生产环境 |
|--------|-----------|---------|
| 数据库 | localhost:3306/yejian | 按实际配置 |
| Redis | localhost:6379 | 按实际配置 |
| MinIO | localhost:9000 | 按实际配置 |
| RabbitMQ | localhost:5672 | 按实际配置 |
| 微信 AppID | your-appid | 小程序实际 AppID |
| 微信 Secret | your-secret | 小程序实际 Secret |

---

> **业鉴** — 明镜高鉴，业主当家。
