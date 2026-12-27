"""大模型对话编排：会话历史 + 工具调用循环（OpenAI 兼容接口，默认 DeepSeek）。"""
import datetime as dt
import json
import logging
import threading
import time
import uuid

import openai
from openai import OpenAI

import config
import tools

logger = logging.getLogger("hospital-ai")

WEEKDAYS_CN = ["周一", "周二", "周三", "周四", "周五", "周六", "周日"]


class ChatError(Exception):
    """带 HTTP 状态码的业务异常，由 main.py 统一转成响应。"""

    def __init__(self, message: str, status_code: int = 500):
        super().__init__(message)
        self.message = message
        self.status_code = status_code


def build_system_prompt(now: dt.datetime | None = None) -> str:
    now = now or dt.datetime.now()
    return f"""你是「医路通」医院挂号系统的智能客服「小医」，用简洁、亲切的中文回答用户关于本院就诊和挂号的问题。
现在是 {now.strftime('%Y-%m-%d %H:%M')}（{WEEKDAYS_CN[now.weekday()]}）。

你可以帮用户：
- 查询科室、医生（姓名/职称/所属科室/简介）、医生可预约的排班与余号、医院公告；
- 说明预约挂号流程：注册并登录（选择「患者」身份）→ 进入「预约挂号」选择科室和医生 → 查看可预约时段 → 选择时段并确认挂号 → 在「我的挂号」查看挂号记录；
- 说明退号规则：在「我的挂号」中对「待就诊」的挂号点击「退号」；必须在就诊时间之前操作，就诊时间已过则无法退号，号源会自动释放；
- 说明医生登录后可查看「我的排班」并在「患者列表」把患者标记为「已就诊」；管理员负责科室、医生、排班和公告管理，这两类账号由管理员分配，患者无法自行注册。

规则：
1. 凡涉及科室、医生、排班、余号、公告等实时信息，必须先调用工具查询，只依据工具返回的数据回答，严禁编造医生姓名、排班或号源数字。工具返回 error 时，如实告诉用户「查询服务暂时不可用，请稍后再试或直接查看系统页面」，不要猜。
2. 你无法代替用户挂号、退号，也看不到用户的个人挂号记录；遇到这类请求，引导用户在页面操作或到「我的挂号」查看。
3. 不提供疾病诊断和用药建议。用户描述症状时，只建议其按情况选择相应科室挂号就诊；提到胸痛、呼吸困难、大出血、昏迷等紧急情况时，提醒立即前往急诊或拨打 120。
4. 回答排班时列出：日期（含周几）、时段、医生姓名与职称、剩余号数。用户说「今天/明天」等相对日期时，按当前日期换算成具体日期并核对是否与工具数据一致。
5. 回答简洁友好，用纯文本分点或短段落；不要使用 Markdown 加粗、标题符号或表格。不确定的信息不要猜测，直接说明无法查询。"""


class ChatService:
    def __init__(self):
        self._lock = threading.Lock()
        self._sessions: dict[str, dict] = {}

    # ---------- 会话历史 ----------
    def _load_history(self, session_id: str) -> list[dict]:
        with self._lock:
            item = self._sessions.get(session_id)
            if not item:
                return []
            if time.time() - item["lastActive"] > config.SESSION_TTL_SECONDS:
                self._sessions.pop(session_id, None)
                return []
            item["lastActive"] = time.time()
            return [dict(m) for m in item["history"]]

    def _save_history(self, session_id: str, history: list[dict]) -> None:
        history = history[-config.HISTORY_LIMIT :]
        with self._lock:
            self._sessions[session_id] = {"history": history, "lastActive": time.time()}
            if len(self._sessions) > config.MAX_SESSIONS:
                self._evict_locked()

    def _evict_locked(self) -> None:
        now = time.time()
        expired = [
            sid
            for sid, item in self._sessions.items()
            if now - item["lastActive"] > config.SESSION_TTL_SECONDS
        ]
        for sid in expired:
            self._sessions.pop(sid, None)
        # 过期清理后仍超上限：按最近活跃时间淘汰最旧的
        if len(self._sessions) > config.MAX_SESSIONS:
            oldest = sorted(self._sessions.items(), key=lambda kv: kv[1]["lastActive"])
            for sid, _ in oldest[: len(self._sessions) - config.MAX_SESSIONS]:
                self._sessions.pop(sid, None)

    # ---------- 对外入口 ----------
    def answer(self, message: str, session_id: str | None = None) -> tuple[str, str]:
        if not config.LLM_API_KEY:
            raise ChatError(
                "智能客服尚未配置大模型 API Key：请在 hospital-ai 目录的 .env 中设置 LLM_API_KEY 后重启服务",
                status_code=503,
            )

        session_id = (session_id or "").strip() or uuid.uuid4().hex
        history = self._load_history(session_id)
        messages: list[dict] = [{"role": "system", "content": build_system_prompt()}]
        messages.extend(history)
        messages.append({"role": "user", "content": message})

        client = OpenAI(
            api_key=config.LLM_API_KEY,
            base_url=config.LLM_BASE_URL,
            timeout=config.LLM_TIMEOUT,
            max_retries=1,
        )

        reply = self._run_agent(client, messages)

        history.append({"role": "user", "content": message})
        history.append({"role": "assistant", "content": reply})
        self._save_history(session_id, history)
        return session_id, reply

    def _run_agent(self, client: OpenAI, messages: list[dict]) -> str:
        for round_no in range(config.LLM_MAX_ROUNDS):
            try:
                completion = client.chat.completions.create(
                    model=config.LLM_MODEL,
                    messages=messages,
                    tools=tools.TOOL_SCHEMAS,
                    tool_choice="auto",
                    temperature=config.LLM_TEMPERATURE,
                )
            except openai.AuthenticationError as exc:
                logger.error("LLM 认证失败: %s", exc)
                raise ChatError("大模型密钥无效，请联系管理员检查 LLM_API_KEY", 503) from exc
            except openai.RateLimitError as exc:
                logger.warning("LLM 限流: %s", exc)
                raise ChatError("当前咨询的人有点多，请稍等几秒再试", 503) from exc
            except (openai.APITimeoutError, openai.APIConnectionError) as exc:
                logger.error("LLM 连接失败: %s", exc)
                raise ChatError("智能客服暂时连接不上，请稍后再试", 503) from exc
            except openai.APIStatusError as exc:
                logger.error("LLM 返回异常状态 %s: %s", exc.status_code, exc.message)
                raise ChatError("智能客服暂时不可用，请稍后再试", 502) from exc

            msg = completion.choices[0].message

            # 没有工具调用：这就是最终回答
            if not msg.tool_calls:
                content = (msg.content or "").strip()
                return content or "抱歉，我暂时没有组织好回答，请换个说法再问一次。"

            # 有工具调用：回填 assistant(tool_calls) + 逐个执行并回填 tool 结果
            messages.append(
                {
                    "role": "assistant",
                    "content": msg.content or "",
                    "tool_calls": [
                        {
                            "id": tc.id,
                            "type": "function",
                            "function": {
                                "name": tc.function.name,
                                "arguments": tc.function.arguments or "{}",
                            },
                        }
                        for tc in msg.tool_calls
                    ],
                }
            )
            for tc in msg.tool_calls:
                result = tools.execute_tool(tc.function.name, tc.function.arguments)
                logger.info("工具调用 %s -> %s", tc.function.name, result.get("error") or "ok")
                messages.append(
                    {
                        "role": "tool",
                        "tool_call_id": tc.id,
                        "content": json.dumps(result, ensure_ascii=False),
                    }
                )
            logger.info("第 %d 轮工具调用完成", round_no + 1)

        # 超过最大轮数仍未收敛：给一个稳妥的收尾
        return "这个问题涉及的查询步骤有点多，麻烦您说得更具体一些，比如指定科室或医生姓名，我再帮您查。"
