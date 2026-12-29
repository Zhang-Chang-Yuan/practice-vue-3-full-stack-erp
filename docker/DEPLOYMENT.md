# Docker 部署说明（MySQL 8 + Spring Boot + Nginx）

> 目标：一条命令起全套，浏览器打开就能做题。本机没装 Docker 的话，看最后一节「不用 Docker 的本地跑法」。

## 1. 目录约定

```
practice-vue-3-full-stack-erp/
├── backend/        # Spring Boot 2.7 + MyBatis（Maven 工程，JDK8）
├── frontend/       # Vue 3 + Vite + Element Plus
└── docker/
    ├── docker-compose.yml
    ├── .env.example
    └── mysql/init/         # 01-schema.sql、02-data.sql（首次启动自动执行）
```

## 2. 前置条件

- Docker Desktop（macOS/Windows）或 Docker Engine 20.10+ / Compose v2（Linux）
- 空闲端口：`8090`（前端）、`8080`（后端）、`3307`（MySQL 宿主机映射，避免和本机 3306 撞）
- 首次构建要拉 `maven`、`node`、`mysql`、`nginx` 镜像 + Maven/npm 依赖，需要能访问外网；国内网络建议先配镜像加速。

检查：

```bash
docker -v
docker compose version
```

## 3. 一键启动

```bash
cd docker
cp .env.example .env        # 想改密码/端口就改这里，不改也能跑
docker compose up -d --build
```

首次构建大约 3~6 分钟（Maven 下依赖最慢），看进度：

```bash
docker compose logs -f backend
```

当出现 `Started ErpApplication in x.xxx seconds` 就可以访问了。

| 入口 | 地址 | 说明 |
|---|---|---|
| 前端 | http://localhost:8090 | 题库主界面（hash 路由） |
| 后端 | http://localhost:8080/api/bi/kpi | 直接验接口 |
| MySQL | `127.0.0.1:3307`，库 `erp_practice`，账号 `erp/erp123456` | Navicat / DBeaver 可连 |

默认演示账号：`admin/admin123`、`wangfang/123456`（销售）、`lichen/123456`（财务）、`zhaolei/123456`（计划）。

## 4. 初始化逻辑（重要）

MySQL 官方镜像只在**数据卷为空**时执行 `/docker-entrypoint-initdb.d/*.sql`，顺序按文件名：

1. `01-schema.sql`：建库 `erp_practice` + 7 张表
2. `02-data.sql`：灌入 2026 全年演示数据（12 客户 / 15 物料 / 72 订单 / 216 行 / 24 工单 / 32 发票）

想重新灌数据（比如做题时把数据改乱了）：

```bash
docker compose down -v      # -v 会删掉 mysql-data 卷
docker compose up -d
```

只重建表不删卷：

```bash
docker compose exec -T mysql mysql -uroot -proot123456 < mysql/init/01-schema.sql
docker compose exec -T mysql mysql -uroot -proot123456 < mysql/init/02-data.sql
```

> 注意：镜像里 `erp` 用户是镜像创建的，重新执行 sql 不影响它；如果你手动 drop 了 database，`erp` 的授权会丢，需要重跑 `GRANT ALL ON erp_practice.* TO 'erp'@'%';`。

## 5. 常用运维命令

```bash
docker compose ps                       # 看状态
docker compose logs -f backend          # 后端日志
docker compose restart backend          # 改完代码只重启后端
docker compose up -d --build backend    # 重新构建后端镜像
docker compose exec mysql mysql -uerp -perp123456 erp_practice   # 进 MySQL 命令行
docker compose down                     # 停止（保留数据）
docker compose down -v                  # 停止并删数据卷
```

## 6. 改了代码怎么生效

| 改了什么 | 需要做什么 |
|---|---|
| 前端页面 / 组件 / TODO | `docker compose up -d --build frontend` |
| 后端 Java / Mapper XML | `docker compose up -d --build backend` |
| `docker/mysql/init/*.sql` | `docker compose down -v && docker compose up -d --build` |
| 端口 / 密码 | 改 `.env` 后 `docker compose up -d` |

做题阶段更推荐用**本地热更新**（见下），Docker 只用来接近「交付环境」。

## 7. 不用 Docker 的本地跑法（做题时推荐）

前提：JDK8+、Maven 3.6+、Node 18+、一个 MySQL 8（或用 Docker 只起 MySQL）。

**只起 MySQL（Docker）**

```bash
cd docker
docker compose up -d mysql
```

**起后端**

```bash
cd backend
mvn -DskipTests package
java -jar target/erp-server.jar \
  --spring.datasource.url="jdbc:mysql://127.0.0.1:3307/erp_practice?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai" \
  --spring.datasource.username=erp \
  --spring.datasource.password=erp123456
```

或直接改 `src/main/resources/application.yml` 的默认值，然后 `mvn spring-boot:run`。
后端端口默认 8080，被占用就加 `--server.port=8081`。

**起前端**

```bash
cd frontend
npm install
npm run dev          # http://localhost:5173
```

如果后端不在 8080：

```bash
VITE_PROXY_TARGET=http://127.0.0.1:8081 npm run dev
```

**完全不装 Docker 也能跑**：本机装 MySQL 8 → 依次 `source docker/mysql/init/01-schema.sql`、`02-data.sql` →
`CREATE USER 'erp'@'%' IDENTIFIED BY 'erp123456'; GRANT ALL ON erp_practice.* TO 'erp'@'%';` → 起后端 → 起前端。

## 8. 排错

| 现象 | 原因 / 处理 |
|---|---|
| 前端打开空白 | 看 `docker compose logs frontend`；多半是构建失败或 nginx 配置路径错 |
| 页面能开但表格空、接口 502 | 后端没起来或没连上 MySQL：`logs backend` 里找 `Communications link failure` |
| 后端启动即退出 | 常见是 MySQL 还没 ready。healthcheck 已配 `depends_on: service_healthy`，若仍失败就 `docker compose restart backend` |
| 中文乱码 | 库里字符集不是 utf8mb4；检查 `01-schema.sql` 是否被执行（`SHOW CREATE DATABASE erp_practice;`） |
| 端口被占 | 改 `.env` 里的 `*_HOST_PORT`，或 `lsof -i:8090` 找占用进程 |
| Maven 构建慢/失败 | 配 `~/.m2/settings.xml` 阿里云镜像；或在 `backend/pom.xml` 同目录放 `settings.xml` 挂进构建 |
| 日期显示差 8 小时 | 容器 `TZ` 与 JDBC `serverTimezone` 都要是 `Asia/Shanghai`（已配好，改过就检查） |
