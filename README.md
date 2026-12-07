# 物资库存储管理系统

> 基于 **Vue 3 + Spring Boot 3** 的前后端分离物资库存管理平台，覆盖物资档案、出入库流水、低库存预警、可视化统计报表与用户权限管理。

<p>
  <img alt="Vue" src="https://img.shields.io/badge/Vue-3.5-42b883?logo=vue.js&logoColor=white" />
  <img alt="Vite" src="https://img.shields.io/badge/Vite-8-646cff?logo=vite&logoColor=white" />
  <img alt="Element Plus" src="https://img.shields.io/badge/Element%20Plus-2.14-409eff" />
  <img alt="ECharts" src="https://img.shields.io/badge/ECharts-6-e43961" />
  <img alt="Spring Boot" src="https://img.shields.io/badge/Spring%20Boot-3.2-6db33f?logo=springboot&logoColor=white" />
  <img alt="MySQL" src="https://img.shields.io/badge/MySQL-8-4479a1?logo=mysql&logoColor=white" />
  <img alt="License" src="https://img.shields.io/badge/License-MIT-blue" />
</p>

<p>
  <a href="https://jiang-shuaige.github.io/wz-warehouse/">
    <img alt="在线演示" src="https://img.shields.io/badge/%E5%9C%A8%E7%BA%BF%E6%BC%94%E7%A4%BA-GitHub%20Pages-2ea44f?logo=github&logoColor=white" />
  </a>
  <a href="https://github.com/Jiang-shuaige/wz-warehouse">
    <img alt="GitHub" src="https://img.shields.io/badge/GitHub-wz--warehouse-181717?logo=github&logoColor=white" />
  </a>
</p>

## 界面预览

![工作台](docs/screenshots/dashboard.png)

| 登录页 | 物资管理 |
| :---: | :---: |
| ![登录页](docs/screenshots/login.png) | ![物资管理](docs/screenshots/materials.png) |

![统计报表](docs/screenshots/reports.png)

> **在线演示：** <https://jiang-shuaige.github.io/wz-warehouse/>  
> 前端内置 Mock 数据，**无需数据库即可直接运行完整演示**。

---

## 项目简介

传统仓库管理常依赖手工台账，存在库存不透明、出入库记录难追溯、低库存发现滞后等问题。本项目实现了一套轻量级物资库存储管理系统：

- **物资全生命周期管理**：物资编号自动生成、分类检索、图片上传、最低库存阈值设置。
- **出入库闭环**：入库自动累加库存，出库校验库存并防止负库存，操作人自动记录。
- **库存可视化**：工作台实时 KPI、近 7/14/30 天出入库趋势、库存概览、低库存预警。
- **统计分析**：分类库存占比、月度出入库趋势、物资流转 TOP10、CSV 报表导出。
- **安全与权限**：JWT 无状态认证、BCrypt 密码加密、管理员/操作员角色控制、路由守卫与 Axios 拦截器。

## 功能模块

| 模块 | 主要能力 |
| --- | --- |
| 认证与权限 | 登录 / 登出、JWT 鉴权、BCrypt 加密、admin/operator 角色、路由守卫、401 自动跳转 |
| 工作台 | 核心指标卡、库存健康度、7/14/30 天出入库趋势、低库存预警、库存概览、最近动态 |
| 物资管理 | 分页查询、关键词/分类筛选、新增/编辑/删除、编号自动生成、图片 Base64 上传 |
| 入库管理 | 新增入库单、库存自动累加、按物资/日期筛选、操作人自动填充 |
| 出库管理 | 新增出库单、库存不足拦截、领用部门/领用人记录、按物资/部门/日期筛选 |
| 统计报表 | 分类分布环形图、月度趋势折线图、流转 TOP10 条形图、数据表视图、CSV 导出 |
| 用户管理 | 仅管理员可见、用户 CRUD、启用/禁用、密码修改 |

## 技术栈

| 层次 | 技术 |
| --- | --- |
| 前端 | Vue 3（Composition API / `<script setup>`）、Vite 8、Vue Router 4、Pinia 3 |
| UI / 可视化 | Element Plus 2、Element Plus Icons、ECharts 6 |
| 网络 | Axios（请求/响应拦截器、统一错误处理、Mock Adapter） |
| 后端 | Spring Boot 3.2、Spring Security、JWT（jjwt）、MyBatis-Plus 3.5、Bean Validation |
| 数据库 | MySQL 8、事务、外键约束 |
| 文档 / 工具 | Knife4j / OpenAPI 3、Maven、GitHub Actions |

## 系统架构

```mermaid
flowchart LR
    U[浏览器] --> V["Vue 3 + Element Plus"]
    V -->|Axios + JWT| API["Spring Boot REST API"]
    API --> SEC[Spring Security / JWT Filter]
    API --> SVC[Service / 事务]
    SVC --> MP[MyBatis-Plus]
    MP --> DB[(MySQL 8)]
    V -. VITE_USE_MOCK=true .-> MOCK[前端 Mock 服务]
```

## 数据库设计

4 张核心业务表：

| 表 | 说明 |
| --- | --- |
| `sys_user` | 系统用户，密码 BCrypt 加密，角色 admin/operator，状态启用/禁用 |
| `material` | 物资档案，`code` 唯一，`stock` 当前库存，`min_stock` 预警阈值，`photo` 存 Base64 |
| `inbound_record` | 入库流水，外键关联物资，记录供应商、数量、操作人 |
| `outbound_record` | 出库流水，外键关联物资，记录领用部门、领用人、数量 |

```mermaid
erDiagram
    MATERIAL ||--o{ INBOUND_RECORD : "material_id"
    MATERIAL ||--o{ OUTBOUND_RECORD : "material_id"
    SYS_USER {
        bigint id PK
        varchar username
        varchar password
        varchar real_name
        varchar role
        tinyint status
    }
    MATERIAL {
        bigint id PK
        varchar code
        varchar name
        varchar category
        int stock
        int min_stock
    }
    INBOUND_RECORD {
        bigint id PK
        bigint material_id FK
        int quantity
        varchar supplier
        varchar operator
    }
    OUTBOUND_RECORD {
        bigint id PK
        bigint material_id FK
        int quantity
        varchar department
        varchar recipient
    }
```

建表脚本见 [`wz-server/sql/init.sql`](wz-server/sql/init.sql)，接口定义见 [`API接口文档.json`](API接口文档.json)。

## 快速开始

### 方式一：纯前端演示（推荐）

无需 MySQL 和后端，前端内置 Mock 服务会自动接管所有 `/api` 请求。

```bash
cd wz-web
npm install
npm run dev
```

打开 <http://localhost:5173>，使用演示账号登录：

| 角色 | 用户名 | 密码 |
| --- | --- | --- |
| 管理员 | `admin` | `admin123` |
| 操作员 | `operator` | `oper123` |

> Mock 模式由 `wz-web/.env` 中的 `VITE_USE_MOCK=true` 控制，内置近 8 个月出入库流水，刷新页面后数据重置。

### 方式二：前后端完整运行

**环境要求**：Node.js ≥ 20.19（推荐 22）、JDK 21、MySQL 8、Maven 3.9+。

1. 初始化数据库：

   ```bash
   mysql -u root -p < wz-server/sql/init.sql
   ```

2. 通过环境变量配置数据库（**不要把真实密码写进配置文件**）：

   ```bash
   # macOS / Linux
   export DB_USERNAME=root
   export DB_PASSWORD=你的数据库密码

   # Windows PowerShell
   $env:DB_USERNAME="root"
   $env:DB_PASSWORD="你的数据库密码"
   ```

3. 启动后端（默认端口 `8081`）：

   ```bash
   cd wz-server
   mvn spring-boot:run
   ```

   启动后访问 Knife4j 接口文档：<http://localhost:8081/doc.html>

4. 启动前端并关闭 Mock：

   ```bash
   cd wz-web
   # 修改 .env：VITE_USE_MOCK=false
   npm install
   npm run dev
   ```

   开发服务器已将 `/api` 代理到 `http://localhost:8081`（见 `vite.config.js`）。

## 目录结构

```text
物资库存储管理系统/
├── wz-web/                        # 前端工程
│   ├── src/
│   │   ├── api/                   # Axios 实例与接口封装
│   │   ├── mock/                  # 内置 Mock 数据服务
│   │   ├── stores/                # Pinia 状态管理
│   │   ├── router/                # 路由与权限守卫
│   │   ├── layouts/               # 主布局 / 空白布局
│   │   ├── components/            # 通用组件（侧边栏、页头、统计卡、图片上传）
│   │   └── views/                 # 登录、工作台、物资、入库、出库、报表、用户
│   ├── .env                       # VITE_USE_MOCK 开关
│   └── vite.config.js
├── wz-server/                     # 后端工程
│   ├── src/main/java/com/wz/
│   │   ├── controller/            # REST 接口
│   │   ├── service/               # 业务逻辑
│   │   ├── mapper/                # MyBatis-Plus Mapper
│   │   ├── security/              # JWT 过滤器与工具类
│   │   ├── config/                # Security / CORS / 初始化配置
│   │   └── common/                # 统一响应、分页、异常处理
│   ├── sql/init.sql               # 数据库初始化脚本
│   └── pom.xml
├── docs/screenshots/              # 界面截图
└── README.md
```

## 技术亮点

- **前后端彻底解耦 + Mock 演示模式**：通过自定义 Axios Adapter 把请求转发到前端 Mock 服务，一份代码既支持真实后端，也能零依赖演示（[`request.js`](wz-web/src/api/request.js)、[`mock/index.js`](wz-web/src/mock/index.js)）。
- **统一请求层**：自动附加 JWT、401 失效跳转、业务错误统一提示，并在拦截器中兼容前后端分页参数命名差异。
- **JWT 无状态认证**：Spring Security 过滤器链 + BCrypt 密码加密 + 方法级角色控制（[`SecurityConfig.java`](wz-server/src/main/java/com/wz/config/SecurityConfig.java)）。
- **库存安全**：入库/出库在事务中完成；出库使用 `UPDATE ... SET stock = stock - ? WHERE stock >= ?` 原子扣减，并配合前端库存上限校验，避免并发超卖（[`OutboundRecordController.java`](wz-server/src/main/java/com/wz/controller/OutboundRecordController.java)）。
- **可视化设计**：图表采用校验通过的分类色板，统一文字、网格、圆角与提示交互，支持数据表视图与 CSV 导出，兼顾可读性与可访问性。
- **配置安全**：数据库密码、JWT 密钥全部通过环境变量注入，仓库内不保留任何明文凭据。

## 在线演示与部署

前端已以 Mock 模式构建并发布到 `gh-pages` 分支，由 GitHub Pages 托管：

**<https://jiang-shuaige.github.io/wz-warehouse/>**

演示账号：`admin / admin123`（管理员）、`operator / oper123`（操作员）。

更新线上版本：

```bash
cd wz-web
npm run build
# 将 wz-web/dist 内容更新到 gh-pages 分支后推送即可
```

## 可扩展方向

- Docker Compose 一键部署前端 + 后端 + MySQL；
- Redis 缓存统计结果，提升报表查询性能；
- 出库库存扣减进一步引入乐观锁版本号，支持更高并发场景；
- 物资 Excel 批量导入导出、操作审计日志、消息通知。

## License

本项目基于 [MIT License](LICENSE) 开源。
