# 容器化部署

用 Docker Compose 一键启动「智测云」的前端、后端与数据库。Dify 智能助手作为独立服务接入，不包含在本仓库中。

## 架构

```
浏览器
  │
  ├── http://localhost:8080 ──► frontend 容器 (nginx:80)
  │                                ├─ 静态资源 dist（Vue SPA）
  │                                └─ /api/* ──► backend 容器 (8089)
  │                                                └──► mysql 容器 (3306)
  │
  └── http://localhost:80 ────► Dify（独立部署）
                                   └─ 智能助手 embed.min.js / 工作流
```

- 前端、后端、数据库位于同一 Docker 网络 `zc-net`，只有前端端口对外暴露。
- Dify 不在本仓库内；前端通过构建期变量 `VITE_DIFY_BASE_URL` 和 `VITE_DIFY_TOKEN` 接入。

## 前置条件

- Docker Desktop（或 Docker Engine + Compose v2）
- 至少 2 GB 可用内存

## 启动

```bash
# 1. 准备环境变量
cp .env.example .env
# 修改 .env 中的 MYSQL_ROOT_PASSWORD（必填）
# 可选：填写 VITE_DIFY_BASE_URL / VITE_DIFY_TOKEN 启用智能助手

# 2. 构建并启动
docker compose up -d --build

# 3. 查看状态
docker compose ps
```

访问 <http://localhost:8080>。

首次启动时 MySQL 会自动执行 [database/docker-init.sql](../database/docker-init.sql)，创建表结构并写入演示数据。默认账号：

| 账号 | 密码 |
|---|---|
| `zyd` | `123456` |
| `cwj` | `888888` |

> 演示账号仅用于本地体验，部署到公网前请重置密码或删除。

## 关键文件

| 文件 | 作用 |
|---|---|
| [`docker-compose.yml`](../docker-compose.yml) | 编排 mysql / backend / frontend 三个服务 |
| [`backend/Dockerfile`](../backend/Dockerfile) | 多阶段构建后端 jar（Maven → JRE） |
| [`frontend/Dockerfile`](../frontend/Dockerfile) | 构建 Vue 产物并由 nginx 托管 |
| [`frontend/nginx.conf`](../frontend/nginx.conf) | SPA 路由回退 + `/api` 反向代理 |
| [`database/docker-init.sql`](../database/docker-init.sql) | 首次启动时初始化表结构与演示数据 |
| [`.env.example`](../.env.example) | 环境变量模板（`.env` 不提交） |

## 配置说明

### 数据库

后端通过环境变量注入连接信息，由 compose 自动拼装：

| 变量 | 说明 |
|---|---|
| `MYSQL_ROOT_PASSWORD` | MySQL root 密码，**必填** |
| `MYSQL_DATABASE` | 数据库名，默认 `casecontroller` |
| `DB_URL` / `DB_USERNAME` / `DB_PASSWORD` | 后端连接参数，compose 内部自动生成 |

### 跨域

后端只放行 `CORS_ALLOWED_ORIGINS` 中列出的前端来源，默认是 `http://localhost:8080` 和 `http://127.0.0.1:8080`。如果修改了 `FRONTEND_PORT` 或部署到自定义域名，必须同步修改该变量，否则浏览器登录会返回 `403 Invalid CORS request`。

### Dify 智能助手

`VITE_DIFY_BASE_URL` 与 `VITE_DIFY_TOKEN` 在**构建期**注入，修改后需要重新构建前端：

```bash
docker compose build frontend && docker compose up -d frontend
```

- `VITE_DIFY_BASE_URL`：Dify 的访问地址，例如 `http://192.168.1.10`
- `VITE_DIFY_TOKEN`：Dify 应用的嵌入 token，见 [Dify 集成说明](dify/README.md)
- 留空 `VITE_DIFY_TOKEN` 时前端不会加载智能助手，其余功能不受影响

## 数据持久化与重置

- MySQL 数据存放在命名卷 `zccloud_mysql_data`，容器重启不丢数据。
- 初始化脚本只在**数据卷首次创建**时执行。
- 恢复初始演示数据：

  ```bash
  docker compose down -v   # 删除容器与数据卷，谨慎使用
  docker compose up -d --build
  ```

## 常用命令

```bash
docker compose logs -f backend     # 查看后端日志
docker compose logs -f frontend    # 查看 nginx 日志
docker compose restart backend     # 重启后端
docker compose down                # 停止并移除容器（保留数据卷）
```

## 本地开发

容器化适合打包演示，日常开发建议本地运行以获得热更新：

```bash
# 后端（需要本地 MySQL）
cd backend
DB_USERNAME=root DB_PASSWORD=your_password mvn spring-boot:run

# 前端
cd frontend
npm install
npm run dev        # http://localhost:8096，已代理 /api 到 8089
```

> `8096` 是 Vite 开发服务器端口；Docker 部署请访问 `http://localhost:8080`。
