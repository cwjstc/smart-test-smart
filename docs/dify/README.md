# Dify 智能助手集成

「智测助手」通过 Dify 的网站嵌入能力接入本系统，为测试用例编写、测试计划拆解等场景提供 AI 辅助。Dify 是独立部署的服务，本仓库只负责前端接入。

## 交互形态

- 登录后，页面右下角出现可拖拽的「智测助手」悬浮按钮。
- 点击按钮打开 Dify 聊天窗口，窗口位置会跟随按钮自动调整。
- 未登录时不加载任何 Dify 资源。
- 未配置 `VITE_DIFY_TOKEN` 时不显示入口，不影响系统其他功能。

## 代码位置

| 位置 | 作用 |
|---|---|
| [`frontend/src/main.js`](../../frontend/src/main.js) | 注入 Dify embed 脚本、创建悬浮按钮、处理拖拽与窗口定位 |
| [`frontend/Dockerfile`](../../frontend/Dockerfile) | 接收 `VITE_DIFY_BASE_URL` / `VITE_DIFY_TOKEN` 构建参数 |
| [`docker-compose.yml`](../../docker-compose.yml) | 从根目录 `.env` 读取并传给前端构建 |
| [`.env.example`](../../.env.example) | 环境变量模板 |

关键逻辑：`main.js` 读取 `VITE_DIFY_TOKEN` 与 `VITE_DIFY_BASE_URL`，向页面注入 `${VITE_DIFY_BASE_URL}/embed.min.js`，并设置 `window.difyChatbotConfig`。token 不再写死在源码中。

## 复现步骤

### 1. 部署 Dify

可使用 Dify 官方 Docker Compose 部署，确保浏览器可以直接访问其地址（例如 `http://localhost` 或 `http://192.168.1.10`）。

### 2. 导入工作流

本仓库不包含具体的工作流 DSL（它依赖你使用的模型、知识库和提示词）。导出与导入方式：

1. 在现有 Dify 工作区打开「智测助手」应用；
2. 应用编排页面选择 **导出 DSL**，得到 `workflow.yml`；
3. 将文件放到本目录：`docs/dify/workflow.yml`（建议提交，便于他人复现）；
4. 在目标 Dify 中新建应用 → **导入 DSL** → 选择该文件；
5. 重新配置模型供应商、知识库与 API Key（DSL 不包含密钥），然后发布。

### 3. 获取嵌入 token

在 Dify 应用中进入 **发布 → 嵌入网站**，复制嵌入代码里的 `token`。

### 4. 配置并启动

```bash
cp .env.example .env
# 编辑 .env
# VITE_DIFY_BASE_URL=http://localhost
# VITE_DIFY_TOKEN=你的token

docker compose up -d --build
```

修改这两个变量后必须重新构建前端：

```bash
docker compose build frontend && docker compose up -d frontend
```

### 5. 验证

登录系统后，右下角应出现「智测助手」按钮；点击后能打开聊天窗口。

## 常见问题

| 现象 | 原因与处理 |
|---|---|
| 登录后没有助手按钮 | `VITE_DIFY_TOKEN` 为空，或前端未重新构建 |
| 按钮出现但窗口打不开 | 浏览器无法访问 `VITE_DIFY_BASE_URL`，检查地址、端口和防火墙 |
| 控制台报 CORS / 跨域 | 在 Dify 侧确认允许前端来源，或让两者同域部署 |
| 修改 `.env` 后无变化 | Vite 变量在构建期注入，需要重新 `docker compose build frontend` |

## 安全说明

- `VITE_DIFY_TOKEN` 会出现在前端构建产物中，属于**可公开的嵌入凭据**，但仍不应提交到仓库；请通过 `.env` 注入。
- 如果 token 曾出现在提交历史或公开代码中，请在 Dify 后台重新生成并更新 `.env`。
- 工作流 DSL 可能包含提示词和业务逻辑，提交前确认其中不含 API Key、内部地址或客户数据。
