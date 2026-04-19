# 前端修改计划（配合后端近期变更）

本文说明在与当前后端（JWT 角色分流、员工注册、经理用户管理、本地上传视频）对接时，前端建议做的改造与新增。**详细接口仍以 [api.md](./api.md) 为准。**

---

## 1. 认证与路由（最重要）

### 1.1 去掉「经理 / 员工」应用内切换

- **不要**在登录后再提供 Tab 或开关在同一账号下切换经理端与员工端。
- **做法**：登录或注册成功后读取响应 `data.role`（`MANAGER` | `EMPLOYEE`），写入全局状态（如 Pinia / Redux / Context），**路由守卫**按角色跳转：
  - `MANAGER` → 默认进入管理后台布局（仅请求 `/api/manager/**`，按需请求 `/api/employee/**` 预览学习端）。
  - `EMPLOYEE` → 默认进入员工端布局（仅请求 `/api/employee/**`）。
- 若用户手动访问无权限路径（员工访问 `/manager`），应重定向到其首页或 403 页，而不是调后端「切换身份」接口（不存在该接口）。

### 1.2 持久化登录信息

- 保存 `token`、`userId`、`username`、`realName`、`role`（与现有登录响应字段一致）。
- 路由守卫：无 `token` 进登录/注册页；有 `token` 时根据 `role` 限制可访问路由。

### 1.3 401 / 403 处理

- `code === 401`：清除本地 Token，跳转登录页；若 `message` 为「账号已禁用」，可单独 Toast 提示。
- `code === 403`：提示无权限，勿反复重试经理接口。

---

## 2. 起始页：员工注册

### 2.1 新增注册流程

- 在员工侧起始页（或独立 `/register`）提供表单：`username`、`password`（≥6 位）、`realName`（可选）。
- 调用 `POST /api/auth/register`（无需 Authorization）。
- 成功且 `code === 0`：与登录一致处理——保存 `data` 中 `token` 与用户信息，`role` 恒为 `EMPLOYEE`，**直接进入员工端首页**，无需再调登录。

### 2.2 错误提示

- `用户名已存在` 等业务错误：`code !== 0`，展示 `message`。

---

## 3. 经理端：用户管理

### 3.1 创建用户（原「仅创建员工」）

- 请求体改为与后端一致：`CreateUserRequest`
  - `username`、`password`、`realName`（可选）
  - `role`（可选）：省略或 `EMPLOYEE` 表示员工；`MANAGER` 表示新增经理账号。
- 接口仍为 `POST /api/manager/users`，需经理 Token。

### 3.2 用户列表

- `GET /api/manager/users?current=&size=`  
- 可选查询参数 `role=MANAGER` 或 `role=EMPLOYEE` 做 Tab/筛选；不传则返回在职经理 + 员工。
- 列表项需展示 `role`（及必要时的 `userId`，供删除使用）。

### 3.3 禁用用户（原「删除」）

- 调用 `DELETE /api/manager/users/{id}`（`id` 为 `userId`）。
- 语义为**禁用账号**，非物理删除；禁用后该用户无法登录。
- 前端需处理接口错误提示：不能删自己、不能删最后一个经理等（展示后端 `message`）。

---

## 4. 经理端：课程视频

### 4.1 两种添加方式并存

- **外链**：继续 `POST .../videos`，JSON：`title`、`videoUrl`（完整 URL）、`durationSec`、`sortOrder`。
- **本地上传**：`POST .../videos/upload`，`multipart/form-data`：
  - 字段名：`file`（文件）、`title`（必填）、`durationSec`、`sortOrder`（可选）。
  - 请求头除 `Authorization` 外由浏览器自动带 `multipart` 边界，**不要**再设 `Content-Type: application/json`。

### 4.2 播放地址（员工端 / 预览）

- 若 `videoUrl` 以 `/files/videos/` 开头，为站内相对路径：  
  `src = API_BASE_URL.replace(/\/$/, '') + videoUrl`  
  例如后端 `http://localhost:8080`，则 `http://localhost:8080/files/videos/xxx.mp4`。
- 该资源 **GET 无需 Token**；跨域时需后端已配置 CORS（后端已对 `/files/**` 配置，前端开发代理注意把 `/files` 一并代理到后端）。

---

## 5. 请求封装与开发环境

- 统一在请求拦截器附加 `Authorization: Bearer <token>`（登录、注册接口除外）。
- 本地开发若前端端口与后端不同，建议 devServer `proxy` 同时代理 `/api` 与 `/files`，避免 `<video>` 跨域或路径错误。

---

## 6. 建议实施顺序

| 顺序 | 内容 |
|------|------|
| 1 | 登录响应解析与按 `role` 的路由守卫；移除身份切换 UI |
| 2 | 注册页 + `POST /api/auth/register` |
| 3 | 经理用户列表（含 `role` 筛选）+ 创建用户表单（含可选 `role`）+ `DELETE` 禁用 |
| 4 | 经理视频上传表单（multipart）+ 列表/播放处拼接 `videoUrl` |

---

## 7. 不需改动（若已按旧版对接）

- 统一响应 `{ code, message, data }`、分页 `current/size/total/records` 结构未变。
- 员工课程、考试、交卷等 `/api/employee/**` 路径与字段若此前已对接，可保持不变（除非此前错误地混用了经理接口）。

完成以上项后，前端行为将与「不同账号不同角色、员工可注册、经理可管用户与上传视频」的后端模型一致。
