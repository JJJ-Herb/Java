# 日志说明

## 日志文件位置

- 默认目录：项目**运行工作目录**下的 **`logs/`**（与仓库中预留的 [`logs/`](../logs) 对应；若从 IDE 在项目根启动，日志在 `D:\code\Exam\logs\`）。
- 当前文件：`logs/exam-app.log`。
- 滚动：按**天**与**单文件 50MB** 切割，压缩为 `.gz`，保留约 14 天、总上限约 2GB（见 `src/main/resources/logback-spring.xml`）。
- Git：实际 `.log` / `.gz` 已写入 [`.gitignore`](../.gitignore)，仅保留 `logs/.gitkeep`。

## 统一行格式

```
时间戳 | 级别 | [线程] | 日志器(类名缩写) | 消息
```

示例：

```text
2026-04-04 12:00:00.123 | INFO  | [http-nio-8080-exec-1] | c.e.c.AuthController | [认证] 登录成功 | userId=1 | username=admin | role=MANAGER
```

控制台与文件使用**相同格式**，编码均为 **UTF-8**。

## 级别与包

| 范围 | 默认级别 |
|------|----------|
| `com.exam` | INFO |
| `org.springframework` / MyBatis-Plus / MyBatis | WARN |
| root | INFO |

调试 JWT 可选把 `com.exam.security.JwtAuthenticationFilter` 设为 `DEBUG`（在 `logback-spring.xml` 或 `application.yml` 中覆盖）。

## 中文消息约定

- 使用前缀区分模块，例如：`[认证]`、`[用户]`、`[课程]`、`[考试]`、`[视频存储]`、`[异常]`、`[JWT]`、`[启动]`。
- 关键业务参数用 `key=value` 拼接，**禁止**打印：明文密码、完整 JWT。
- 业务异常（`BizException`）由全局异常处理器记录 **WARN**；未预期异常记录 **ERROR** 并带堆栈。

## 排查问题建议

1. 先查 `logs/exam-app.log` 中与时间戳、用户 `userId` / `username` 相关的行。
2. 交卷、上传失败：搜 `[员工考试-服务]`、`[视频存储]`、`[异常]`。
3. 登录 401：搜 `[异常] 认证失败` 或 `账号已禁用`；Token 无效：开 DEBUG 看 `[JWT]`。
