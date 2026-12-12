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

### 2. 导出并提交工作流

本仓库已包含导出的 [workflow.yml](workflow.yml) 作为可复现示例；其中的模型、知识库和凭据仍需在目标 Dify 中重新配置。Dify 从 **1.18.0** 开始，导出默认生成 `.ifpkg` 应用包——它是 ZIP 容器，里面包含 DSL、应用图标和插件依赖，并不是纯文本 YAML。

公开仓库建议提交 YAML 版本，便于 review、diff 和跨版本导入：

- **优先**：导出时选择 **YAML / DSL**，保存为 `docs/dify/workflow.yml`
- **如果只拿到 `.ifpkg`**：
  1. 复制一份并改名为 `.zip`，解压；
  2. 取出其中的 `app.yaml`（应用 DSL），重命名为 `workflow.yml`；
  3. 提交前检查文件里是否含 API Key、内部地址、知识库 ID 等敏感信息。
- **版本兼容性**：

  | 格式 | 最低 Dify 版本 |
  |---|---|
  | `.ifpkg` 应用包 | 1.18.0 |
  | 本仓库的 `workflow.yml`（DSL 0.7.0） | 1.16.0 |

  如果目标环境还是 1.13.x / 1.15.x，需要先升级 Dify；仅修改 YAML 里的 `version` 字段无效。本仓库的 `workflow.yml` 从 1.18+ 的应用包中提取，DSL 版本为 0.7.0。
- 将文件放到本目录并在目标 Dify 中新建应用 → 导入 → 重新配置模型、知识库和凭据后发布。
- 当前工作流依赖两个 Marketplace 插件：`langgenius/deepseek` 和 `bowenliang123/md_exporter`，导入时按提示安装。

> 本仓库的 `.gitignore` 默认忽略 `*.ifpkg`，避免把二进制包和可能残留的配置提交到公开仓库。如果希望提供一键导入包，可以把 `.ifpkg` 作为 GitHub Release 附件，而不是提交进 Git 历史。

### 3. 获取嵌入 token

在 Dify 应用中进入 **发布 → 嵌入网站**，复制嵌入代码里的 `token`；也可以直接使用 Web App 地址 `https://udify.app/chat/<code>` 中的 `<code>`。

这里有两个容易混淆的凭据，不能混用：

| 凭据 | 形态 | 用途 |
|---|---|---|
| 嵌入 token | `token` 字段，或 `/chat/<code>` 中的 code | 前端聊天窗口，可公开 |
| API 密钥 | `app-...` | 服务端调用 `https://api.dify.ai/v1`，**绝不能放进前端** |

- `VITE_DIFY_BASE_URL` 填 Web App 地址：Dify Cloud 是 `https://udify.app`，不是 `https://api.dify.ai/v1`。
- `VITE_DIFY_TOKEN` 填嵌入 token / Web App code，不是 `app-...` 的 API 密钥。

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
| 聊天窗口返回 401 | `VITE_DIFY_TOKEN` 用了 API 密钥而不是嵌入 token，或 token 属于另一个 Dify 实例 |
| 修改 `.env` 后无变化 | Vite 变量在构建期注入，需要重新 `docker compose build frontend` |
| 导出文件是 `.ifpkg` | Dify 1.18+ 的默认应用包格式；改选 YAML 导出，或解压后取 `app.yaml` |

## 安全说明

- `VITE_DIFY_TOKEN` 会出现在前端构建产物中，属于**可公开的嵌入凭据**，但仍不应提交到仓库；请通过 `.env` 注入。
- 如果 token 曾出现在提交历史或公开代码中，请在 Dify 后台重新生成并更新 `.env`。
- 工作流 DSL 可能包含提示词和业务逻辑，提交前确认其中不含 API Key、内部地址或客户数据。
