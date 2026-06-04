# 图书管理系统（Spring Cloud Alibaba 微服务）

基于 Spring Cloud Alibaba 的分布式图书管理系统，覆盖 **Nacos 注册/配置中心、Spring Cloud Gateway 路由与限流、Sentinel 熔断降级、Seata 分布式事务、SkyWalking 调用链追踪、MinIO 分布式文件存储** 等关键技术。

> 设计与实现报告见 [`docs/图书管理系统-设计与实现报告.md`](docs/图书管理系统-设计与实现报告.md)（含架构图/ER 图/时序图），同目录已附 `.docx` 版本可直接提交。

## 一、技术栈与版本

| 组件 | 版本 |
|---|---|
| JDK | 17 |
| Spring Boot | 2.6.13 |
| Spring Cloud | 2021.0.5 |
| Spring Cloud Alibaba | 2021.0.5.0 |
| Nacos | 2.2.3 |
| Seata | 1.5.2 |
| SkyWalking | 9.4.0（Agent 9.2.0） |
| MinIO | RELEASE.2023-09-23 |
| MyBatis-Plus | 3.5.3.1 |
| MySQL | 8.0 |

## 二、模块结构

```
library-cloud (父工程)
├── library-common   公共模块：统一响应 R、异常处理、共享 DTO
├── library-gateway  网关 :8080  路由 + Sentinel 限流
├── library-user     用户服务 :8001  注册/登录
├── library-book     图书服务 :8002  CRUD/库存（Seata RM、Nacos Config）
├── library-file     文件服务 :8003  封面上传（MinIO）
└── library-borrow   借阅服务 :8004  借/还书（Seata TM、Feign、Sentinel 熔断）
deploy/  docker-compose 基础设施 + 应用编排 + SQL + Nacos 配置模板
scripts/ 本地以 jar 启动/停止脚本
api/     接口测试用例（test.http）
docs/    报告与图（架构/ER/时序）及生成脚本
```

## 三、快速开始

### 步骤 1：启动基础设施（MySQL/Nacos/Seata/SkyWalking/MinIO）

```bash
cd deploy
docker compose up -d
```

启动后核对：

| 组件 | 地址 | 账号 |
|---|---|---|
| Nacos 控制台 | http://localhost:8848/nacos | nacos / nacos |
| Seata 控制台 | http://localhost:7091 | seata / seata |
| SkyWalking UI | http://localhost:8088 | — |
| MinIO 控制台 | http://localhost:9001 | minioadmin / minioadmin |
| MySQL | localhost:3306 | root / root123456 |

> MySQL 首次启动会自动执行 `deploy/sql/init.sql`，创建 3 个库、表与演示数据。

### 步骤 2（可选）：导入 Nacos 动态配置（演示配置中心热更新）

在 Nacos 控制台新建配置：`Data ID = library-book.yaml`、`Group = DEFAULT_GROUP`、格式 `YAML`，内容粘贴 [`deploy/nacos/library-book.yaml`](deploy/nacos/library-book.yaml) 后发布。

### 步骤 3：打包

```bash
mvn -DskipTests clean package
```

### 步骤 4：启动 5 个微服务（任选其一）

**方式 A —— Docker（推荐，自带 SkyWalking 探针）**

```bash
cd deploy
docker compose -f docker-compose-app.yml up -d --build
```

**方式 B —— 本地 jar**

```bash
bash scripts/start-all.sh          # 启动
# 如需开启链路追踪，先下载 SkyWalking Agent，再：
# SW_AGENT=/path/skywalking-agent.jar SW_OAP=127.0.0.1:11800 bash scripts/start-all.sh
bash scripts/stop-all.sh           # 停止
```

### 步骤 5：验证

统一入口 `http://localhost:8080`。可用 `api/test.http`（VS Code REST Client / IDEA）逐条执行，或：

```bash
# 登录（内置 admin/123456）
curl -X POST http://localhost:8080/api/user/login \
  -H 'Content-Type: application/json' \
  -d '{"username":"admin","password":"123456"}'

# 图书分页
curl 'http://localhost:8080/api/book/page?current=1&size=10'

# 借书（Seata 分布式事务）
curl -X POST http://localhost:8080/api/borrow \
  -H 'Content-Type: application/json' \
  -d '{"userId":2,"bookId":1}'
```

### 步骤 6：启动前端（读者端 / 管理端）

前端为 Vue 3 + Vite + Element Plus 单页应用（全中文），统一经网关 `http://localhost:8080/api` 调用后端。

```bash
cd frontend
npm install
npm run dev   # 默认 http://localhost:5173
```

访问入口：

| 端 | 地址 | 演示账号 |
|---|---|---|
| 读者端 | http://localhost:5173/reader/books | reader / 123456 |
| 管理端 | http://localhost:5173/admin/login | admin / 123456 |

> 网关已开启 CORS（`globalcors`），前端可直接跨域调用；如修改了网关端口，请同步调整 `frontend/src/api/index.js` 中的 `baseURL`。

## 四、关键接口

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | /api/user/register | 注册 |
| POST | /api/user/login | 登录 |
| GET  | /api/book/page | 图书分页/检索 |
| POST | /api/book | 新增/修改图书 |
| PUT  | /api/book/{id}/stock/decrease | 扣库存（内部，Seata 分支） |
| POST | /api/file/upload | 上传封面到 MinIO |
| POST | /api/borrow | 借书（分布式事务） |
| PUT  | /api/borrow/{id}/return | 还书 |
| GET  | /api/book/notice | Nacos 动态配置公告 |

## 五、演示账号 / 数据

- 管理员：`admin / 123456`，读者：`reader / 123456`
- 初始化 4 本图书（含库存为演示分布式事务回滚做准备）

## 六、分布式事务回滚验证（重点）

```sql
UPDATE library_book.tb_book SET stock = 0 WHERE id = 1;
```

随后借该书会返回「库存不足」，检查 `library_borrow.tb_borrow` 无新增记录、`tb_book.stock` 未变化，即证明 Seata 全局回滚生效。
