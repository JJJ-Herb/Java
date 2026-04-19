# 员工端「开考 + 取卷」与前端对接说明

## 1. 问题判断（根因在哪一侧）

| 现象 | 结论 |
|------|------|
| 后端日志出现「加载试卷成功」或「取卷即将返回 JSON」且 `questionCount ≥ 1` | 后端已正确返回试卷；若界面仍报错，多为**前端对 `Result.data` 结构理解错误** |
| 前端把「解包后的 `data`」当成 `PaperQuestion[]`（题目数组），并对其调用 `.forEach` 或当作 `v-for` 根数据 | **错误**：会在运行时报错并进入 `EmployeeExamTakeView.vue` 的 `catch`，提示「试卷数据格式异常：缺少题目列表」或泛化的「加载试卷失败」 |
| 后端 `GET .../paper` 的约定 | **`data` 始终为「试卷对象」**，题目在字段 **`questions`** 中，**不会**把题目数组单独作为 `data` 根节点返回 |

**结论**：功能要正常，前端必须在 `code === 0` 后使用 **`data.questions`**（及 `data.title` 等），而不是把 `data` 本身当作题目列表。后端无需改为「只返回题目数组」；若改为数组会破坏与其它接口一致的 `Result<T>` 约定，且丢失考试标题、时长等元数据。

---

## 2. 后端正式约定（与实现一致）

- **开考**：`POST /api/employee/exams/{examId}/start`  
  - 成功时 `data`：`{ recordId, examId, startTime }`（与现有 `StartExamData` 一致）

- **取卷**：`GET /api/employee/exams/{examId}/paper`  
  - 成功时 `data`：见下文 **试卷对象**（Java：`ExamPaperResponse`）  
  - 题目列表字段名：**`questions`**（camelCase）  
  - 选项**不含** `correct` 字段

- **统一外壳**：与其它接口相同，HTTP 常为 200，**业务成功与否看 `code`**：`0` 成功，非 `0` 失败（见 [`api.md`](./api.md)「统一响应格式」）。

---

## 3. 取卷成功时响应示例（节选）

```json
{
  "code": 0,
  "message": "ok",
  "data": {
    "examId": 1,
    "title": "测试",
    "description": null,
    "durationMinutes": 60,
    "passScore": 60,
    "totalScore": 10,
    "courseId": null,
    "questions": [
      {
        "id": 1,
        "type": "SINGLE",
        "content": "题干……",
        "score": 10,
        "sortOrder": 0,
        "options": [
          {
            "id": 1,
            "optionLabel": "A",
            "content": "选项内容",
            "sortOrder": 0
          }
        ]
      }
    ]
  }
}
```

`type` 取值：`SINGLE` | `MULTIPLE` | `ESSAY`。

---

## 4. 与项目内 `request` 拦截器的关系

若使用 `src/utils/request.ts` 中配置的 axios 实例，且响应拦截器在 **`code === 0` 时返回 `payload.data`**：

- `await getPaper(examId)` 得到的是**上面的 `data` 对象**（试卷对象），**不是**最外层的 `{ code, message, data }`。
- **不是**题目数组；题目在 **`(await getPaper(examId)).questions`**。

业务失败时拦截器通常会 `ElMessage` 并 `Promise.reject`，`await` 仍会抛错，进入答题页 `onMounted` 的 `catch` 属正常流程。

---

## 5. 前端建议写法（类型与初始化）

### 5.1 类型（与后端对齐）

```ts
export interface ExamPaperData {
  examId: number
  title: string
  description?: string
  durationMinutes?: number
  passScore?: number
  totalScore?: number
  courseId?: number | null
  questions: PaperQuestion[]
}
```

`getPaper` 的返回类型应为 **`ExamPaperData`**，而不是 `PaperQuestion[]`。

### 5.2 `EmployeeExamTakeView` 挂载逻辑（要点）

1. `await startExam(examId)` → 得到 `recordId`、`startTime`。
2. `const paperData = await getPaper(examId)`。
3. 校验：`Array.isArray(paperData?.questions)`；若不成立，说明响应与约定不符或解包错误，应打日志并提示，不要假设 `paperData` 本身是数组。
4. 绑定题目：`paper.value = paperData.questions`（或等价状态）。
5. 标题：优先 `paperData.title`，再回退路由参数等。

### 5.3 错误提示与 `catch`

- `catch (e)` 中若 `e instanceof Error`，可展示 `e.message`（含业务/校验信息）。
- 非 `Error` 时可回退文案「加载试卷失败」。
- 若需返回列表：`router.push({ name: 'employee-exams' })` 等由产品决定。

---

## 6. 常见误判对照

| 前端假设 | 实际后端 | 结果 |
|----------|----------|------|
| `data` 根就是题目 `[]` | `data` 是 `{ questions: [] }` | `Array.isArray(data)` 为 false 或误把对象当数组遍历报错 |
| 使用 `duration_minutes` 等 snake_case | 默认 Jackson 为 **camelCase** | 字段 `undefined`，一般不致取卷失败，但展示/计时可能错 |
| 仅用 `response.status === 200` 判断成功 | 未登录可能仍为 200 + `code: 401` | 应用 **`code === 0`**（或在拦截器内统一处理） |

---

## 7. 仍异常时如何排查

1. 浏览器 **Network** → 选中 `.../paper` 请求 → 查看 **Response JSON** 的 `code` 与 `data` 是否为上文对象形态。  
2. 在取卷 `await` 之后 **`console.log` 解包后的值**，确认是否为对象且含 `questions`。  
3. 对照后端日志：`[员工考试] 取卷即将返回 JSON` 与 `[员工考试-服务] 加载试卷成功` 中的 `questionCount`。

---

## 8. 后端实现索引（便于联调对照）

- DTO：[`ExamPaperResponse`](../src/main/java/com/exam/dto/ExamPaperResponse.java)  
- 接口：[`EmployeeExamController`](../src/main/java/com/exam/controller/employee/EmployeeExamController.java) `GET /exams/{examId}/paper`  
- 业务：[`EmployeeExamServiceImpl.getPaper`](../src/main/java/com/exam/service/impl/EmployeeExamServiceImpl.java)
