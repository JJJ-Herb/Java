# 员工考试系统 — 后端 REST 接口说明（前端对接）

基址示例：`http://localhost:8080`。除登录外均需请求头：

```http
Authorization: Bearer <JWT>
Content-Type: application/json
```

## 统一响应格式

成功或业务失败均可能返回 **HTTP 200**，通过 `code` 区分：

```json
{
  "code": 0,
  "message": "ok",
  "data": {}
}
```

| code | 含义 |
|------|------|
| 0 | 成功 |
| 400 | 参数或业务错误（`message` 为说明） |
| 401 | 未登录或令牌无效 |
| 403 | 无权限（角色不符） |
| 500 | 服务器错误 |

分页结构 `data`：

```json
{
  "current": 1,
  "size": 10,
  "total": 100,
  "records": []
}
```

---

## 1. 认证

### POST `/api/auth/login`

无需 Token。

**请求体**

```json
{
  "username": "admin",
  "password": "admin123"
}
```

**响应 `data`**

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "userId": 1,
  "username": "admin",
  "realName": "默认经理",
  "role": "MANAGER"
}
```

`role` 取值：`MANAGER` | `EMPLOYEE`。

### POST `/api/auth/register`

无需 Token。普通员工自助注册，角色固定为 **EMPLOYEE**（经理账号仍由初始化数据或经理端创建接口维护）。

**请求体**

```json
{
  "username": "emp_new",
  "password": "123456",
  "realName": "李四"
}
```

- `username`、`password` 必填；`password` 至少 **6** 位。
- `realName` 可选，可省略或传空字符串。

用户名已存在时返回 `code: 400`，`message` 为「用户名已存在」。

**响应 `data`**

与登录接口相同：含 `token`、`userId`、`username`、`realName`、`role`（均为 `EMPLOYEE`）。前端可直接保存 Token，无需再调登录。

### 前端按角色呈现页面（约定）

- 登录或注册成功后，**仅根据响应里的 `role` 决定路由与菜单**，不要在应用内提供「切换经理/员工身份」：不同人使用不同账号登录即可。
- `MANAGER`：只应调用 `/api/manager/**` 管理端接口（及按需调用 `/api/employee/**` 联调学习端）。
- `EMPLOYEE`：调用 `/api/employee/**`；访问 `/api/manager/**` 会返回 403。
- 后端不提供身份切换 API；JWT 中的角色与库中 `sys_user.role` 一致。

---

## 2. 经理端 `/api/manager/*`

需 **MANAGER** 角色。

### 2.1 用户管理（员工与经理）

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/manager/users` | 创建用户；默认同原「员工」逻辑，也可指定 `role` 创建经理 |
| GET | `/api/manager/users?current=1&size=10&role=EMPLOYEE` | 分页列表（仅 `status=1` 在职）；`role` 可选：`MANAGER` / `EMPLOYEE`，不传则两种都查 |
| DELETE | `/api/manager/users/{id}` | **软删除（禁用）**：`status` 置 0，用户无法再登录；非物理删库 |

**POST 请求体**

```json
{
  "username": "emp01",
  "password": "123456",
  "realName": "张三",
  "role": "EMPLOYEE"
}
```

- `role` 可选；省略时默认为 **EMPLOYEE**。创建其他经理时传 `"role": "MANAGER"`。
- 不能禁用自己；不能禁用**最后一个**在职经理（否则系统无人可管理）。

禁用后该用户登录会返回 `401`，`message` 为「账号已禁用」。已签发的 JWT 在后续带 Token 的请求中也会被视为未登录（需重新登录）。

---

### 2.2 课程

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/manager/courses?current=1&size=10` | 我创建的课程 |
| GET | `/api/manager/courses/{id}` | 课程详情 |
| POST | `/api/manager/courses` | 新建 |
| PUT | `/api/manager/courses/{id}` | 更新 |
| DELETE | `/api/manager/courses/{id}` | 删除 |
| POST | `/api/manager/courses/{id}/publish?published=true` | 发布；`published=false` 下架 |

**POST/PUT 请求体**

```json
{
  "title": "新员工培训",
  "description": "说明",
  "coverUrl": "https://..."
}
```

---

### 2.3 课程视频（某课程下）

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/manager/courses/{courseId}/videos` | 列表（按 sortOrder） |
| POST | `/api/manager/courses/{courseId}/videos` | 新增（`videoUrl` 可填外链） |
| POST | `/api/manager/courses/{courseId}/videos/upload` | **上传视频到服务器本地目录**（multipart） |
| PUT | `/api/manager/courses/{courseId}/videos/{videoId}` | 更新 |
| DELETE | `/api/manager/courses/{courseId}/videos/{videoId}` | 删除（若为本地文件会同步删磁盘） |

**POST/PUT JSON 请求体**（外链或已有路径）

```json
{
  "title": "第一节",
  "videoUrl": "https://cdn.example.com/a.mp4",
  "durationSec": 3600,
  "sortOrder": 0
}
```

**POST `/videos/upload`**（`Content-Type: multipart/form-data`）

需 **MANAGER** Token（与其它经理接口相同）。

| 表单字段 | 必填 | 说明 |
|----------|------|------|
| `file` | 是 | 视频文件 |
| `title` | 是 | 课时标题 |
| `durationSec` | 否 | 时长（秒），默认 0 |
| `sortOrder` | 否 | 排序，默认 0 |

允许扩展名：`mp4`、`webm`、`ogg`、`mov`、`m4v`。单文件大小受服务端 `spring.servlet.multipart.max-file-size` 限制（默认配置为 512MB）。

**响应 `data` 示例**

```json
{
  "id": 12,
  "videoUrl": "/files/videos/550e8400-e29b-41d4-a716-446655440000.mp4",
  "title": "第一节"
}
```

**`videoUrl` 说明**

- 本地上传成功后为 **`/files/videos/{uuid}.{ext}`**（相对后端根路径）。
- 前端播放地址：`{后端 origin}{videoUrl}`，例如 `http://localhost:8080/files/videos/xxx.mp4`。
- **GET `/files/videos/**` 无需登录**（便于 `<video src>` 播放）；文件名使用 UUID，请勿对外广播链接。

删除或修改 `videoUrl` 时，若旧值为上述本地上传路径，服务端会尝试删除对应磁盘文件。

---

### 2.4 考试

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/manager/exams?current=1&size=10` | 我创建的考试 |
| GET | `/api/manager/exams/{id}` | 详情（含题目、选项、**含正确答案**） |
| POST | `/api/manager/exams` | 新建 |
| PUT | `/api/manager/exams/{id}` | 更新元数据 |
| DELETE | `/api/manager/exams/{id}` | 删除（级联题目选项） |
| POST | `/api/manager/exams/{id}/publish?published=true` | 发布（要求已配置题目且 `totalScore>0`） |
| POST | `/api/manager/exams/{id}/questions` | **全量替换**题目与选项 |

**POST 考试请求体**

```json
{
  "courseId": null,
  "title": "安全规范测验",
  "description": "说明",
  "durationMinutes": 60,
  "passScore": 60
}
```

`courseId` 可空；若填写须为本账号名下课程。

**POST 题目（全量替换）请求体**

```json
{
  "questions": [
    {
      "type": "SINGLE",
      "content": "单选题干",
      "score": 10,
      "sortOrder": 0,
      "options": [
        { "optionLabel": "A", "content": "选项1", "correct": 0, "sortOrder": 0 },
        { "optionLabel": "B", "content": "选项2", "correct": 1, "sortOrder": 1 }
      ]
    },
    {
      "type": "MULTIPLE",
      "content": "多选题干",
      "score": 20,
      "sortOrder": 1,
      "options": [
        { "optionLabel": "A", "content": "对", "correct": 1, "sortOrder": 0 },
        { "optionLabel": "B", "content": "错", "correct": 0, "sortOrder": 1 }
      ]
    },
    {
      "type": "ESSAY",
      "content": "简答题干",
      "score": 15,
      "sortOrder": 2,
      "options": []
    }
  ]
}
```

规则简述：

- `SINGLE`：必须恰好一个 `correct: 1`。
- `MULTIPLE`：至少一个 `correct: 1`。
- `ESSAY`：可不传 `options`。
- 保存后服务端会重算考试 `totalScore` 为各题 `score` 之和。

**经理端考试详情 `data` 结构示例**

- `exam`：考试实体字段（含 `totalScore`、`published` 等）。
- `questions[]`：每题含 `options[]`，选项含 `correct`（0/1）。

---

## 3. 员工端 `/api/employee/*`

需 **EMPLOYEE** 或 **MANAGER**（经理也可调用来联调）。

### 3.1 课程学习

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/employee/courses?current=1&size=10` | 已发布课程分页 |
| GET | `/api/employee/courses/{id}` | 详情 + 视频列表 |

`data` 为 `{ "course": {...}, "videos": [...] }`。

`videos[].videoUrl` 若为 `/files/videos/...`，播放时拼接后端地址即可，例如：`<video :src="apiBase + video.videoUrl" controls />`。

---

### 3.2 考试

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/employee/exams?current=1&size=10` | 已发布考试分页 |
| GET | `/api/employee/exams/{examId}/paper` | 试卷（**选项不含 correct 字段**） |
| POST | `/api/employee/exams/{examId}/start` | 开考；返回 `recordId` |
| POST | `/api/employee/exams/submit` | 交卷（客观题自动判分） |
| GET | `/api/employee/exam-records?current=1&size=10` | 我的答卷记录 |
| GET | `/api/employee/exam-records/{recordId}` | 某次答卷详情 |

**对接说明（含取卷）**：上述接口与全局一致——**仅以 JSON 内 `code === 0` 视为成功**，业务数据在 `data`；**勿仅用 HTTP 状态码判断**（未登录时也可能 HTTP 200 且 `code` 为 401）。取卷路径为 **`/api/employee/exams/{examId}/paper`**（`exams` 为复数）。失败时请展示服务端返回的 `message`（如「考试不存在或未发布」「试卷题目为空，请联系管理员检查该考试配置」）。

取卷成功时 **`data` 为试卷对象**（含 `questions` 数组），不是题目数组本身；答题页与 axios 解包约定详见 [`employee-exam-paper-frontend.md`](./employee-exam-paper-frontend.md)。

**POST start 响应 `data`**

```json
{
  "recordId": 1,
  "examId": 2,
  "startTime": "2026-04-04T10:00:00"
}
```

若同一考试已存在未交卷记录，会返回同一条 `recordId`（幂等）。

**POST submit 请求体**

```json
{
  "recordId": 1,
  "answers": [
    { "questionId": 10, "userChoice": "[1]" },
    { "questionId": 11, "userChoice": "[2,3]" },
    { "questionId": 12, "userChoice": "简答文字内容" }
  ]
}
```

`userChoice` 约定：

- 单选 / 多选：推荐 JSON 数组字符串，元素为**选项主键 id**（与试卷中 `options[].id` 一致），例如 `"[5]"`、`"[5,7]"`；单选也可传单个数字字符串 `"5"`。
- 简答题：纯文本；当前版本不参与自动得分（`gradedScore` 为空），总分仅统计客观题。

**submit 响应 `data`**

```json
{
  "score": 30,
  "passScore": 60,
  "passed": false
}
```

交卷后不可重复提交；超过 `durationMinutes` 不允许交卷。

**exam-records 列表** `records[]` 为 `ExamRecord` 实体（含 `examId`、`score`、`passed`、`status` 等）。

**答卷详情** `data`：`record`、`examTitle`、`answers[]`（含题干、用户作答、`gradedScore` 等）。

---

## 4. CORS

若前端与后端不同源，请在 Spring 侧增加跨域配置（本仓库可按部署域名自行补充 `WebMvcConfigurer`）。

---

## 5. 默认账号（首次启动）

应用内置 `DataInitializer`：当不存在 `username=admin` 的用户时自动创建：

- 用户名：`admin`
- 密码：`admin123`
- 角色：`MANAGER`

数据库请先执行 [`schema.sql`](schema.sql) 建表，并修改 [`application.yml`](../src/main/resources/application.yml) 中的数据源账号密码。
