# 接口文档（完整简明版）

## 0) 基本约定
- Base URL: `/api`
- 认证方式：登录接口返回 `token`，其余接口需登录态校验
  - Header 方式（代码支持）：
    - `Authorization: Bearer {token}`
    - 或 `X-Token: {token}`
  - 也支持 query 参数 `token`
- 通用返回结构（JSON）：
```json
{ "code": 0, "message": "OK", "data": ... }
```
- 失败返回结构：
```json
{ "code": -1, "message": "错误信息", "data": null }
```
- 未登录：拦截器返回 HTTP 401（无 JSON 体）
- 用户相关响应 **不会返回 password**

---

## 1) Auth 认证
### 1.1 登录
- Method + Path: `POST /api/auth/login`
- Header：无需 token
- Body JSON Schema：
  - `username` string（建议必填）
  - `password` string（建议必填）
- Response 示例：
```json
{ "code": 0, "message": "OK", "data": { "token": "abc123", "id": 1, "name": "张三" } }
```
- 失败示例：
```json
{ "code": -1, "message": "用户名或密码错误", "data": null }
```

### 1.2 自助注册
- Method + Path: `POST /api/auth/register`
- Header：无需 token
- Body JSON Schema：
  - `username` string（必填，3-64 位字母/数字/下划线，唯一）
  - `password` string（必填，6-64 位）
  - `name` string（可选，最长 64 位；为空时默认使用账号）
- Response 示例（注册成功直接返回登录 token）：
```json
{ "code": 0, "message": "OK", "data": { "token": "abc123", "id": 3, "name": "新用户" } }
```
- 失败示例：
```json
{ "code": -1, "message": "账号已存在，请直接登录", "data": null }
```

---

## 2) User 员工管理
### 2.1 下拉选择
- Method + Path: `GET /api/users`
- Header：需要 token
- Query：
  - `includeDisabled` boolean（默认 `true`）
- Response 示例：
```json
{ "code": 0, "message": "OK", "data": [ { "id": 1, "name": "张三" } ] }
```

### 2.2 新增员工
- Method + Path: `POST /api/users`
- Header：需要 token
- Body JSON Schema：
  - `username` string（必填，唯一）
  - `password` string（必填）
  - `name` string（必填）
  - `status` string（可选，`ENABLED`/`DISABLED` 或中文旧值）
- Response 示例：
```json
{ "code": 0, "message": "OK", "data": { "id": 10, "username": "u10", "name": "李四", "status": "ENABLED", "createdTime": "2025-01-01T10:00:00" } }
```
- 失败示例（HTTP 400）：
```json
{ "code": -1, "message": "用户名重复或参数不合法", "data": null }
```

### 2.3 修改员工（不改密码）
- Method + Path: `PUT /api/users/{id}`
- Header：需要 token
- Body JSON Schema：
  - `name` string（可选）
  - `status` string（可选，`ENABLED`/`DISABLED` 或中文旧值）
- Response 示例：
```json
{ "code": 0, "message": "OK", "data": { "id": 10, "username": "u10", "name": "新名字", "status": "DISABLED", "createdTime": "2025-01-01T10:00:00" } }
```
- 失败示例（HTTP 400）：
```json
{ "code": -1, "message": "用户不存在或参数不合法", "data": null }
```

### 2.4 重置密码
- Method + Path: `PUT /api/users/{id}/password`
- Header：需要 token
- Body JSON Schema：
  - `password` string（必填）
- Response 示例：
```json
{ "code": 0, "message": "OK", "data": null }
```
- 失败示例（HTTP 400）：
```json
{ "code": -1, "message": "用户不存在", "data": null }
```
或
```json
{ "code": -1, "message": "密码不能为空", "data": null }
```

### 2.5 管理列表（分页筛选）
- Method + Path: `GET /api/users/manage`
- Header：需要 token
- Query：
  - `page` int（默认 1）
  - `size` int（默认 10）
  - `keyword` string（可选，匹配 username/name）
  - `status` string（可选）
- Response 示例：
```json
{ "code": 0, "message": "OK", "data": { "total": 100, "items": [ { "id": 1, "username": "admin", "name": "管理员", "status": "ENABLED", "createdTime": "2025-01-01T10:00:00" } ] } }
```

### 2.6 员工详情
- Method + Path: `GET /api/users/{id}`
- Header：需要 token
- Response 示例：
```json
{ "code": 0, "message": "OK", "data": { "id": 1, "username": "admin", "name": "管理员", "status": "ENABLED", "createdTime": "2025-01-01T10:00:00" } }
```
- 失败示例（HTTP 400）：
```json
{ "code": -1, "message": "用户不存在", "data": null }
```

### 2.7 删除员工
- Method + Path: `DELETE /api/users/{id}`
- Header：需要 token
- Response 示例：
```json
{ "code": 0, "message": "OK", "data": null }
```
- 失败示例（HTTP 400）：
```json
{ "code": -1, "message": "错误信息", "data": null }
```

### 2.8 更新员工状态
- Method + Path: `PUT /api/users/{id}/status`
- Header：需要 token
- Body JSON Schema：
  - `status` string（必填）
- Response 示例：
```json
{ "code": 0, "message": "OK", "data": { "id": 1, "username": "admin", "name": "管理员", "status": "DISABLED", "createdTime": "2025-01-01T10:00:00" } }
```
- 失败示例（HTTP 400）：
```json
{ "code": -1, "message": "状态不能为空", "data": null }
```

---

## 3) Folder 用例目录
### 3.1 获取目录树
- Method + Path: `GET /api/folders/tree`
- Header：需要 token
- Response 示例：
```json
{ "code": 0, "message": "OK", "data": [ { "id": 1, "name": "根目录", "children": [] } ] }
```

### 3.2 新建目录
- Method + Path: `POST /api/folders`
- Header：需要 token
- Body JSON Schema：
  - `name` string（必填）
  - `parentId` number（可选）
- Response 示例：
```json
{ "code": 0, "message": "OK", "data": 123 }
```

### 3.3 更新目录
- Method + Path: `PUT /api/folders/{id}`
- Header：需要 token
- Body JSON Schema：
  - `name` string（必填）
- Response 示例：
```json
{ "code": 0, "message": "OK", "data": null }
```

### 3.4 删除目录
- Method + Path: `DELETE /api/folders/{id}`
- Header：需要 token
- Response 示例：
```json
{ "code": 0, "message": "OK", "data": null }
```
- 失败示例：
```json
{ "code": -1, "message": "目录存在子节点或用例，无法删除", "data": null }
```

---

## 4) Case 用例
### 4.1 用例列表（分页筛选）
- Method + Path: `GET /api/cases`
- Header：需要 token
- Query：
  - `page` int（默认 1）
  - `size` int（默认 10）
  - `keyword` string（可选，匹配标题）
  - `priority` string（可选）
  - `type` string（可选）
  - `ownerId` number（可选）
  - `moduleId` number（可选）
  - `folderId` number（可选）
- Response 示例：
```json
{ "code": 0, "message": "OK", "data": { "total": 100, "items": [ { "id": 1, "title": "登录成功", "priority": "P1", "type": "功能", "moduleId": 2, "folderId": 3, "ownerId": 1, "ownerName": "张三", "precondition": "", "steps": "", "expectedResult": "" } ] } }
```

### 4.2 用例详情
- Method + Path: `GET /api/cases/{id}`
- Header：需要 token
- Response 示例：
```json
{ "code": 0, "message": "OK", "data": { "id": 1, "title": "登录成功", "priority": "P1", "type": "功能", "moduleId": 2, "folderId": 3, "ownerId": 1, "ownerName": "张三", "precondition": "", "steps": "", "expectedResult": "" } }
```
- 失败示例：
```json
{ "code": -1, "message": "用例不存在", "data": null }
```

### 4.3 新建用例
- Method + Path: `POST /api/cases`
- Header：需要 token
- Body JSON Schema：
  - `title` string（必填）
  - `priority` string（可选）
  - `type` string（可选）
  - `moduleId` number（可选）
  - `folderId` number（可选）
  - `ownerId` number（可选）
  - `precondition` string（可选）
  - `steps` string（可选）
  - `expectedResult` string（可选）
- Response 示例：
```json
{ "code": 0, "message": "OK", "data": 123 }
```

### 4.4 更新用例
- Method + Path: `PUT /api/cases/{id}`
- Header：需要 token
- Body JSON Schema：
  - `title` string（可选）
  - `priority` string（可选）
  - `type` string（可选）
  - `moduleId` number（可选）
  - `folderId` number（可选）
  - `ownerId` number（可选）
  - `precondition` string（可选）
  - `steps` string（可选）
  - `expectedResult` string（可选）
- Response 示例：
```json
{ "code": 0, "message": "OK", "data": null }
```
- 失败示例：
```json
{ "code": -1, "message": "用例不存在", "data": null }
```

### 4.5 删除用例
- Method + Path: `DELETE /api/cases/{id}`
- Header：需要 token
- Response 示例：
```json
{ "code": 0, "message": "OK", "data": null }
```
- 失败示例：
```json
{ "code": -1, "message": "用例不存在", "data": null }
```

### 4.6 批量删除
- Method + Path: `POST /api/cases/batch/delete`
- Header：需要 token
- Body JSON Schema：
  - `ids` number[]（必填）
- Response 示例：
```json
{ "code": 0, "message": "OK", "data": null }
```

### 4.7 批量移动（moduleId）
- Method + Path: `POST /api/cases/batch/move`
- Header：需要 token
- Body JSON Schema：
  - `ids` number[]（必填）
  - `moduleId` number（必填）
- Response 示例：
```json
{ "code": 0, "message": "OK", "data": null }
```

### 4.8 批量移动（folderId）
- Method + Path: `POST /api/cases/batch/move-folder`
- Header：需要 token
- Body JSON Schema：
  - `ids` number[]（必填）
  - `folderId` number（必填）
- Response 示例：
```json
{ "code": 0, "message": "OK", "data": null }
```
- 说明：当前实现不做参数校验，`ids` 为空时直接返回成功；`folderId` 传 null 会更新为 null。

---

## 5) Comment 评论
### 5.1 查询用例评论
- Method + Path: `GET /api/cases/{caseId}/comments`
- Header：需要 token
- Response 示例：
```json
{ "code": 0, "message": "OK", "data": [ { "id": 1, "caseId": 10, "content": "很好", "createdBy": 1, "createdByName": "张三", "createdTime": "2025-01-01T10:00:00" } ] }
```

### 5.2 新增评论
- Method + Path: `POST /api/cases/{caseId}/comments`
- Header：需要 token
- Body JSON Schema：
  - `content` string（必填）
- Response 示例：
```json
{ "code": 0, "message": "OK", "data": 1 }
```
- 失败示例：
```json
{ "code": -1, "message": "用例不存在", "data": null }
```

---

## 6) Plan 测试计划
### 6.1 计划列表（分页）
- Method + Path: `GET /api/plans`
- Header：需要 token
- Query：
  - `page` int（默认 1）
  - `size` int（默认 10）
  - `status` string（可选）
- Response 示例：
```json
{ "code": 0, "message": "OK", "data": { "total": 10, "items": [ { "id": 1, "name": "回归测试", "status": "进行中", "ownerId": 1, "ownerName": "张三" } ] } }
```

### 6.2 计划详情
- Method + Path: `GET /api/plans/{id}`
- Header：需要 token
- Response 示例：
```json
{ "code": 0, "message": "OK", "data": { "id": 1, "name": "回归测试", "status": "进行中", "ownerId": 1, "ownerName": "张三" } }
```
- 失败示例：
```json
{ "code": -1, "message": "计划不存在", "data": null }
```

### 6.3 新建计划
- Method + Path: `POST /api/plans`
- Header：需要 token
- Body JSON Schema：
  - `name` string（必填）
  - `status` string（可选）
  - `ownerId` number（可选）
  - `startTime` string（可选，时间格式）
  - `endTime` string（可选，时间格式）
- Response 示例：
```json
{ "code": 0, "message": "OK", "data": 1 }
```
- 时间校验失败（HTTP 400）：
```json
{ "code": -1, "message": "开始时间不能晚于结束时间", "data": null }
```

### 6.4 更新计划
- Method + Path: `PUT /api/plans/{id}`
- Header：需要 token
- Body JSON Schema：
  - `name` string（可选）
  - `status` string（可选）
  - `ownerId` number（可选）
  - `startTime` string（可选）
  - `endTime` string（可选）
- Response 示例：
```json
{ "code": 0, "message": "OK", "data": null }
```
- 失败示例：
```json
{ "code": -1, "message": "计划不存在", "data": null }
```

### 6.5 删除计划
- Method + Path: `DELETE /api/plans/{id}`
- Header：需要 token
- Response 示例：
```json
{ "code": 0, "message": "OK", "data": null }
```
- 失败示例：
```json
{ "code": -1, "message": "计划不存在", "data": null }
```

### 6.6 计划统计
- Method + Path: `GET /api/plans/{planId}/stats`
- Header：需要 token
- Response 示例：
```json
{ "code": 0, "message": "OK", "data": { "total": 10, "pass": 6, "fail": 1, "blocked": 1, "untested": 2, "passRate": 60.0, "statusDistribution": { "通过": 6, "失败": 1 } } }
```

---

## 7) PlanCase 计划内用例
### 7.1 添加用例到计划
- Method + Path: `POST /api/plans/{planId}/cases`
- Header：需要 token
- Body JSON Schema：
  - `caseIds` number[]
  - `executorId` number
- Response 示例：
```json
{ "code": 0, "message": "OK", "data": null }
```

### 7.2 更新执行人/执行状态
- Method + Path: `PUT /api/plans/{planId}/cases/{caseId}`
- Header：需要 token
- Body JSON Schema：
  - `executorId` number（可选）
  - `executeStatus` string（可选）
- Response 示例：
```json
{ "code": 0, "message": "OK", "data": null }
```

### 7.3 查询计划下用例执行列表
- Method + Path: `GET /api/plans/{planId}/cases`
- Header：需要 token
- Response 示例：
```json
{ "code": 0, "message": "OK", "data": [ { "planId": 1, "caseId": 10, "caseTitle": "登录成功", "executorId": 2, "executorName": "李四", "executeStatus": "通过" } ] }
```

### 7.4 从计划中移除用例
- Method + Path: `POST /api/plans/{planId}/cases/remove`
- Header：需要 token
- Body JSON Schema：
  - `caseIds` number[]
- Response 示例：
```json
{ "code": 0, "message": "OK", "data": null }
```

---

## 8) Import/Export
### 8.1 Excel 导入
- Method + Path: `POST /api/cases/import/excel`
- Header：需要 token
- Body：`multipart/form-data`，字段名 `file`
- Query：
  - `baseFolderId` number（可选）
- Response 示例：
```json
{ "code": 0, "message": "OK", "data": { "importedCount": 20, "duplicates": [ { "modulePath": "登录/成功", "title": "登录成功" } ] } }
```

### 8.2 XMind 导入
- Method + Path: `POST /api/cases/import/xmind`
- Header：需要 token
- Body：`multipart/form-data`，字段名 `file`
- Query：
  - `baseFolderId` number（可选）
- Response 示例：
```json
{ "code": 0, "message": "OK", "data": { "importedCount": 20, "duplicates": [ { "modulePath": "登录/成功", "title": "登录成功" } ] } }
```

### 8.3 Excel 导出
- Method + Path: `GET /api/cases/export/excel`
- Header：需要 token
- Query：
  - `folderId` number（可选）
  - `folder_id` number（可选，兼容历史参数）
- Response：文件流（无 ApiResponse 包装）

### 8.4 XMind 导出
- Method + Path: `GET /api/cases/export/xmind`
- Header：需要 token
- Query：
  - `folderId` number（可选）
- Response：文件流（无 ApiResponse 包装）

---

## 9) 备注：枚举/字段值约束
- `User.status`：服务端允许 `ENABLED`/`DISABLED` 或中文旧值；对外返回统一为 `ENABLED/DISABLED`
- `Case.priority/type`、`Plan.status`、`PlanCase.executeStatus`：代码未做枚举校验，前端自行约束

---

## 10) 前端调用顺序建议
1) 登录获取 token
2) 拉用户下拉：`GET /api/users`
3) 拉目录树：`GET /api/folders/tree`
4) 选中目录后拉用例列表：`GET /api/cases?folderId=...`
5) 进入用例详情后拉评论：`GET /api/cases/{caseId}/comments`
6) 计划模块：`GET /api/plans`，进入计划详情后 `GET /api/plans/{planId}/cases` + `GET /api/plans/{planId}/stats`
