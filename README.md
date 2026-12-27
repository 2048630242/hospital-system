# 医路通 · 医院挂号管理系统

一套前后端分离的医院预约挂号系统，包含 **Vue 3 患者/医生/管理员三端页面**、**Spring Boot 后端**，以及接入大模型的 **Python 智能客服**（支持工具调用实时查询科室、医生、排班余号与公告）。

## 功能概览

| 角色 | 功能 |
|---|---|
| 患者 | 注册登录、首页科室导航与公告、按科室筛选医生、选择时段预约挂号、我的挂号与退号、个人中心 |
| 医生 | 查看「我的排班」、查看预约患者并标记「已就诊」、个人中心 |
| 管理员 | 科室管理（增删改查）、医生管理（新增/编辑/删除）、排班管理（新增/调整总号数/删除，已有挂号的排班不可删除）、公告管理（发布/删除） |
| 智能客服 | 页面右下角悬浮窗，支持多轮对话；可查科室、医生、可预约排班、公告，解答挂号/退号流程（只读，不代办业务） |

## 技术栈

- **后端**：Java 17、Spring Boot 3.3.4、MyBatis（注解 SQL）、MySQL 8、Redis（登录令牌）、BCrypt（`spring-security-crypto`）
- **前端**：Vue 3（`<script setup>`）、Vite、Element Plus、Pinia、Vue Router、Axios
- **智能客服**：Python 3.10+、FastAPI、httpx、OpenAI 兼容 SDK（默认 DeepSeek `deepseek-chat`，function calling）

## 目录结构

```
hospital-system/
├── backend/        Spring Boot 后端（端口 8080）
│   ├── src/main/java/com/        控制器 / 服务 / Mapper / 拦截器
│   ├── src/main/resources/application.yml
│   ├── hospital.sql              建表 + 初始化数据（含 6 张表与样例数据）
│   └── hospital-schema.sql       纯建表语句
├── frontend/       Vue 3 前端（开发端口 5173，/api 代理到 8080，/ai 代理到 8000）
│   └── src/
│       ├── api/                  接口封装与 Axios 拦截器
│       ├── components/ChatWidget.vue   智能客服悬浮窗
│       ├── layout/Layout.vue     后台布局 + 角色菜单
│       ├── store/user.js         Pinia 登录态
│       └── views/                登录、注册、首页、挂号、医生端、管理员端页面
└── ai-service/     Python 智能客服（FastAPI，端口 8000）
    ├── main.py      /health、/chat
    ├── llm.py       提示词、会话历史、工具调用循环
    ├── tools.py     调后端公开接口的 5 个工具
    └── config.py    环境变量 / .env
```

## 快速开始

### 0. 环境要求

JDK 17、Maven 3.9+、MySQL 8.x、Redis（`127.0.0.1:6379`）、Node.js 18+、Python 3.10+。

### 1. 初始化数据库

在 MySQL 中执行 `backend/hospital.sql`（会重建 `hospital` 库的 6 张表并写入示例数据，排班日期基于 `CURDATE()` 动态生成）：

```bash
mysql -uroot -p < backend/hospital.sql
```

示例账号（密码均为 `123456`，仅用于本地演示；数据库内为 BCrypt 哈希）：

| 角色 | 账号 |
|---|---|
| 管理员 | `admin` |
| 医生 | `doc_zhang`、`doc_li`、`doc_wang`、`doc_chen`、`doc_zhao` |
| 患者 | `patient01` |

### 2. 启动后端（8080）

数据库密码不写在仓库里，通过环境变量传入：

```bash
cd backend
# Windows PowerShell: $env:DB_PASSWORD="你的MySQL密码"
export DB_PASSWORD=你的MySQL密码
mvn spring-boot:run
# 或打包后运行：mvn clean package && DB_PASSWORD=... java -jar target/big-event-1.0-SNAPSHOT.jar
```

可选环境变量：`DB_HOST`、`DB_PORT`、`DB_NAME`、`DB_USERNAME`、`REDIS_HOST`、`REDIS_PORT`（见 `application.yml`）。

验证：`GET http://127.0.0.1:8080/api/departments` 返回 `code: 0` 即可。

### 3. 启动前端（5173）

```bash
cd frontend
npm install
npm run dev
```

打开 http://localhost:5173 ，未登录时跳转登录页；Vite 已将 `/api` 代理到 `http://localhost:8080`、`/ai` 重写后代理到 `http://localhost:8000`。

### 4. 启动智能客服（8000，可选）

```bash
cd ai-service
python -m venv .venv
# Windows: .venv\Scripts\activate    macOS/Linux: source .venv/bin/activate
pip install -r requirements.txt
# 配置大模型密钥（二选一）：
#   a) 设置环境变量 LLM_API_KEY 或 DEEPSEEK_API_KEY
#   b) 复制 .env.example 为 .env 并填写 LLM_API_KEY
uvicorn main:app --host 127.0.0.1 --port 8000
```

环境要求：先启动后端（8080）；智能客服通过 `http://127.0.0.1:8080` 的公开接口查数据，不直连数据库。支持任何 OpenAI 兼容模型（改 `LLM_BASE_URL`、`LLM_MODEL` 即可）。未配置密钥时 `/chat` 返回 503 与中文提示，前端聊天框会显示该提示。

自测：

```bash
curl -X POST http://127.0.0.1:8000/chat -H "Content-Type: application/json" -d "{\"message\":\"明天上午有哪些医生出诊？\"}"
```

## Docker Compose 一键启动（可选）

不想手动安装 JDK / MySQL / Redis / Node / Python 时，可用 Docker 一次拉起全部 5 个服务（MySQL 8、Redis 7、后端、智能客服、Nginx 前端）：

```bash
cp .env.example .env        # Windows PowerShell: Copy-Item .env.example .env
# 编辑 .env，填写必填的 DB_PASSWORD；LLM_API_KEY 可选（不填则智能客服不可用）
docker compose up -d --build
```

启动后打开 http://localhost:8088 （端口可通过 `.env` 的 `WEB_PORT` 修改）。MySQL 首次启动时会自动执行 `backend/hospital.sql` 建库并写入演示数据；重置数据库用 `docker compose down -v`。

> 说明：此方式仍需在 `.env` 中填写数据库密码与模型密钥；构建阶段会跳过后端测试（仓库中的 `JwtTest` 已过期）。

## 核心设计

- **认证**：`TokenService` 统一管理登录令牌——登录生成随机令牌写入 Redis（`login:token:<token>`，**闲置 12 小时失效、每次请求自动续期**），并按用户维护 `login:user:<userId>` 索引；前端通过 `Authorization: Bearer <token>` 携带，拦截器校验令牌、回查账号是否仍存在（账号被删立即失效）后把用户信息放入 `ThreadLocal`，控制器用 `AuthContext` 取当前用户与角色。`POST /api/auth/logout` 退出当前设备，`POST /api/auth/revoke-all` 一次作废该账号全部设备令牌（删除用户时也会自动调用）。前端菜单/路由按角色控制，后端接口同样按角色校验。
- **排班号数调整**：`PUT /api/admin/schedules/{id}` 修改总号数时，`remain` 按「总号数 − 已占用（待就诊 + 已就诊）」在一条 UPDATE 内重算；总号数不得小于已挂号数，已有挂号的排班不允许删除。
- **挂号防超卖**：`update schedule set remain = remain - 1 where id = ? and remain > 0` 原子扣减 + `appointment` 表生成列 `active_flag` 唯一索引防止同一患者重复挂同一待就诊时段；事务包裹，失败回滚。
- **退号**：仅本人、仅待就诊状态、且就诊时间未到才可取消，取消后回补号源；医生仅能把归属自己的待就诊挂号标记为已就诊。
- **密码**：使用 BCrypt 哈希存储与校验；示例账号密码为演示用途。
- **智能客服工具**：`list_departments`、`list_doctors(dept_id?)`、`get_doctor(doctor_id)`、`list_schedules(doctor_id)`（已过滤过期日期与当天已过时段）、`list_notices`；模型只依据工具返回数据回答，不编造医生、排班或号源。

## 已知限制

- 排班列表尚未过滤过期日期与当天已过时段；挂号后的就诊时间按「上午 09:00 / 下午 14:00」固定生成。
- 删除科室、医生时不做关联数据校验（数据库未建外键）；新建/删除医生的多表写入未加事务包裹。
- 前端暂未提供「调整号数」「退出所有设备」的界面入口，对应接口需直接调用。
- 智能客服会话保存在进程内存中（最近 20 条消息、2 小时过期），重启服务后清空；目前仅支持页面登录后使用。
- 智能客服无流式输出；单次提问可能触发多轮工具调用。

## 说明

本项目为学习/演示用途，未做生产级安全加固（如登录限流、验证码、审计日志、CSRF、HTTPS 等），请勿直接用于真实医疗业务。
