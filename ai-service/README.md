# 医路通 · 智能客服（Python）

医院挂号系统的智能客服服务：Vue 页面右下角悬浮聊天窗 → FastAPI（8000）→ 大模型（OpenAI 兼容，默认 DeepSeek）→ 工具调用 → 现有 Spring Boot 后端（8080）的公开接口。

不直连数据库，不改 Java 后端代码。

## 目录

```
hospital-ai/
├── main.py          FastAPI 入口：GET /health、POST /chat
├── llm.py           系统提示词、会话历史、工具调用循环
├── tools.py         医院数据工具（调 8080 公开接口）与工具声明
├── config.py        环境变量 / .env 读取
├── requirements.txt
├── .env.example     复制为 .env 填写 LLM_API_KEY
└── .gitignore
```

## 启动步骤

1. 确认医院后端已启动并能在 `http://127.0.0.1:8080` 访问（`GET /api/departments` 有返回）。
2. 安装依赖（首次）：

   ```bash
   cd D:\hospital-ai
   python -m venv .venv
   .venv\Scripts\activate
   pip install -r requirements.txt
   ```

3. 配置模型密钥，二选一：
   - 系统环境变量已有 `DEEPSEEK_API_KEY`（当前机器就是这种情况）则无需操作；
   - 否则复制 `.env.example` 为 `.env`，填入 `LLM_API_KEY`（也支持通义、Kimi 等，只需改 `LLM_BASE_URL` 和 `LLM_MODEL`）。

4. 启动：

   ```bash
   uvicorn main:app --host 127.0.0.1 --port 8000
   ```

5. 自测：

   ```bash
   curl http://127.0.0.1:8000/health
   curl -X POST http://127.0.0.1:8000/chat -H "Content-Type: application/json" -d "{\"message\":\"明天上午有哪些医生出诊？\"}"
   ```

   返回 `{"sessionId":"…","reply":"…"}` 即成功。后续请求带上同一个 `sessionId` 即可多轮对话。

## 工具（模型自动调用）

| 工具 | 作用 | 对应后端接口 |
|---|---|---|
| `list_departments` | 全部科室 | `GET /api/departments` |
| `list_doctors(dept_id?)` | 医生列表，可按科室筛选 | `GET /api/doctors?deptId=` |
| `get_doctor(doctor_id)` | 医生详情 | `GET /api/doctors/{id}` |
| `list_schedules(doctor_id)` | 该医生当前可预约排班（已过滤过期日期和当天已过时段） | `GET /api/schedules?doctorId=` |
| `list_notices` | 医院公告 | `GET /api/notices` |

## 设计说明

- **会话**：内存保存最近 20 条消息（10 轮），2 小时无活动自动过期；仅保存 user/assistant 文本，工具中间过程不入历史。重启服务即清空。
- **安全边界**：客服只读公开数据；不代替用户挂号、退号，不查询个人挂号记录（这些接口需要登录令牌）。
- **排班时效**：`list_schedules` 按与后端一致的就诊时间（上午 09:00 / 下午 14:00）过滤，已过时段不会推荐给用户。
- **异常兜底**：后端不可达 → 工具返回 `error`，模型如实告知；模型超时/限流/密钥失效 → 返回带状态码的中文 `detail`，不泄露堆栈。

## 常见问题

- **日志里出现 `LLM 认证失败`**：`LLM_API_KEY` 无效或过期，检查 `.env` 或环境变量。
- **回答“查询服务暂时不可用”**：医院后端（8080）没启动，或 `HOSPITAL_API_BASE` 配错。
- **端口被占用**：`uvicorn main:app --port 8001`，并同步修改前端 `vite.config.js` 里 `/ai` 代理目标。
- **页面不显示悬浮窗**：前端需先执行 `npm run dev`，并确认已把 `<ChatWidget />` 挂到 `Layout.vue`。
