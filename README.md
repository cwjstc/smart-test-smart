# 智测云 · Smart Test Cloud

> 面向测试团队的测试用例与测试计划一体化管理平台，支持用例目录树、Excel / XMind 导入导出、计划执行跟踪，并接入 Dify 工作流提供 AI 测试助手。

![Vue 3](https://img.shields.io/badge/Vue-3.5-42b883?logo=vue.js&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0-6db33f?logo=springboot&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8.0-4479a1?logo=mysql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ed?logo=docker&logoColor=white)
![License](https://img.shields.io/badge/License-MIT-yellow.svg)

![首页](docs/screenshots/home.png)

## 项目简介

智测云把测试用例的**编写、组织、导入导出、计划执行与结果统计**放在同一套界面里，减少在 Excel、XMind 和测试管理工具之间来回搬运的成本。系统采用前后端分离架构，提供 Docker Compose 一键部署，并通过 Dify 工作流接入可拖拽的 AI 测试助手。

### 核心能力

| 模块 | 能力 |
|---|---|
| 用例管理 | 目录树组织、多条件筛选、新建/编辑/删除、批量删除、批量移动、用例评论 |
| 测试计划 | 计划增删改查、用例批量加入、执行人与执行状态管理、通过率统计 |
| 导入导出 | Excel / XMind 双向支持，可按目录或根目录导入，导出可按目录过滤 |
| 账号与登录 | 账号密码登录、自助注册（注册后自动登录）、登录态校验 |
| 员工管理 | 账号增删改、密码重置、启用/禁用、负责人与执行人下拉选择 |
| AI 助手 | 登录后加载 Dify 聊天入口，支持拖拽定位，未配置时自动隐藏 |
| 界面主题 | 日间 / 夜间模式切换，覆盖登录页、表格、弹窗和通知面板 |
| 工程化 | Docker Compose 一键启动、GitHub Actions CI、20 个后端单元/接口测试、密钥环境变量化 |

## 系统架构

```mermaid
flowchart LR
    U[浏览器] --> N[nginx<br/>Vue 3 SPA]
    N -->|/api 反向代理| B[Spring Boot<br/>:8089]
    B -->|MyBatis| M[(MySQL 8.0)]
    U -. embed.min.js .-> D[Dify 工作流<br/>智测助手]
```

- 前端：Vue 3 + Vite + Element Plus + Vue Router + Axios
- 后端：Java 17 / Spring Boot 4 + MyBatis + MySQL 8
- 部署：nginx 托管静态资源并反向代理 API，Docker Compose 编排三个服务
- AI：Dify 独立部署，前端通过嵌入脚本接入，token 由环境变量注入

## 快速开始

### 端口说明

| 启动方式 | 前端地址 | 说明 |
|---|---|---|
| Docker Compose | <http://localhost:8080> | nginx 容器，日常演示/部署用这个 |
| 本地 `npm run dev` | <http://localhost:8096> | Vite 开发服务器，支持热更新 |
| 本地后端 | <http://localhost:8089/api> | Spring Boot API |

`8096` 只用于本地开发，`8080` 才是 Docker 部署后的访问端口，两者不要混淆。

### Docker 一键启动（推荐）

```bash
git clone <你的仓库地址>
cd smart-test-cloud

cp .env.example .env
# 编辑 .env，至少设置 MYSQL_ROOT_PASSWORD
# 如需 AI 助手，再填写 VITE_DIFY_BASE_URL 与 VITE_DIFY_TOKEN

docker compose up -d --build
docker compose ps
```

访问 <http://localhost:8080>。

| 演示账号 | 密码 |
|---|---|
| `zyd` | `123456` |
| `cwj` | `888888` |

首次启动会自动执行 [`database/docker-init.sql`](database/docker-init.sql)，建表并写入演示数据。详细说明见 [容器化部署](docs/deployment.md)。

### 本地开发

```bash
# 后端：需要本地 MySQL 8，并先执行 database/schema.sql
cd backend
DB_USERNAME=root DB_PASSWORD=your_password mvn spring-boot:run

# 前端
cd frontend
npm install
npm run dev        # http://localhost:8096，已代理 /api 到 8089
```

## AI 测试助手（Dify）

登录后页面右下角会出现「智测助手」悬浮按钮，点击打开 Dify 聊天窗口。它适合用于：

- 根据需求描述生成测试用例草稿
- 拆分测试计划、补充边界场景
- 对现有用例做查漏补缺

接入方式、DSL 导入步骤和常见问题见 **[docs/dify/README.md](docs/dify/README.md)**。

> `VITE_DIFY_TOKEN` 与 `VITE_DIFY_BASE_URL` 均为构建期变量，修改后需重新构建前端。

## 界面预览

> 截图中的「智测助手」悬浮入口需要配置 `VITE_DIFY_TOKEN` 后才会显示。

| 登录 | 注册 |
|---|---|
| ![登录](docs/screenshots/login.png) | ![注册](docs/screenshots/register.png) |

| 用例库 | 用例详情 |
|---|---|
| ![用例库](docs/screenshots/cases.png) | ![用例详情](docs/screenshots/case-detail.png) |

| 测试计划 | 计划详情 |
|---|---|
| ![测试计划](docs/screenshots/plans.png) | ![计划详情](docs/screenshots/plan-detail.png) |

| 员工管理 | |
|---|---|
| ![员工管理](docs/screenshots/users.png) | |

## 目录结构

```text
smart-test-cloud/
├── backend/                 # Spring Boot 后端
│   ├── src/main/java/       # controller / service / mapper / dto / entity
│   ├── src/main/resources/  # application.properties、MyBatis XML
│   ├── src/test/            # 单元与接口测试
│   ├── Dockerfile
│   └── pom.xml
├── frontend/                # Vue 3 前端
│   ├── src/api/             # 接口封装
│   ├── src/views/           # 页面
│   ├── src/router/          # 路由与登录守卫
│   ├── Dockerfile
│   └── nginx.conf
├── database/                # 表结构、初始化数据
├── docs/                    # 部署、API、Dify、功能说明
├── docker-compose.yml
└── .env.example
```

## API 文档

- [接口文档](docs/api.md)
- 基础地址：`http://localhost:8089/api`
- 认证方式：登录获取 token，请求头传 `Authorization: Bearer <token>` 或 `X-Token`

## 前端体积

Element Plus 按需引入 + 路由懒加载后：

| 指标 | 优化前 | 优化后 |
|---|---|---|
| 最大 JS chunk | 1,259 KB | 131 KB |
| 初始 CSS | 410 KB | 53 KB |

## 测试与 CI

```bash
cd backend && mvn test      # 20 个测试
cd frontend && npm run build
```

GitHub Actions 会在每次 push / PR 时执行后端测试与前端构建，配置见 [`.github/workflows/ci.yml`](.github/workflows/ci.yml)。

## 后续规划

- [ ] 基于角色的权限控制（管理员 / 普通成员）
- [ ] 补充用例、计划、评论模块的自动化测试
- [ ] 测试报告导出与执行趋势图
- [ ] 在线 Demo 与截图 GIF

## 许可证

[MIT](LICENSE) © 2026 椿未尽
