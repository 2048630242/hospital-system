"""智能客服 HTTP 服务（FastAPI）。

启动：
    uvicorn main:app --host 127.0.0.1 --port 8000 --reload

接口：
    GET  /health  -> {"status": "ok", "llmConfigured": true, ...}
    POST /chat    -> {"sessionId": "…", "reply": "…"}   请求体 {"message": "…", "sessionId": "可选"}
"""
import logging
import time

from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import JSONResponse
from pydantic import BaseModel, Field

import config
from llm import ChatError, ChatService

logging.basicConfig(
    level=logging.INFO,
    format="%(asctime)s [%(levelname)s] %(name)s: %(message)s",
)
logger = logging.getLogger("hospital-ai")

app = FastAPI(title="医路通智能客服", version="1.0.0")

# 开发期直连时允许前端本地地址；走 Vite 代理时同源，不受 CORS 限制
app.add_middleware(
    CORSMiddleware,
    allow_origins=[
        "http://localhost:5173",
        "http://127.0.0.1:5173",
    ],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

chat_service = ChatService()


class ChatRequest(BaseModel):
    message: str = Field(min_length=1, max_length=2000, description="用户问题")
    sessionId: str | None = Field(default=None, max_length=64, description="会话ID，缺省则自动生成")


class ChatResponse(BaseModel):
    sessionId: str
    reply: str


@app.get("/health")
def health():
    return {
        "status": "ok",
        "llmConfigured": bool(config.LLM_API_KEY),
        "llmModel": config.LLM_MODEL,
        "hospitalApi": config.HOSPITAL_API_BASE,
    }


@app.post("/chat", response_model=ChatResponse)
def chat(req: ChatRequest):
    message = req.message.strip()
    if not message:
        raise ChatError("消息不能为空", status_code=400)

    started = time.time()
    try:
        session_id, reply = chat_service.answer(message, req.sessionId)
    except ChatError:
        raise
    except Exception:  # noqa: BLE001 兜底，避免把堆栈暴露给前端
        logger.exception("处理对话时发生未预期异常")
        raise ChatError("智能客服开小差了，请稍后再试", status_code=500) from None

    logger.info(
        "chat session=%s 耗时=%.2fs 问：%s | 答：%s",
        session_id[:8],
        time.time() - started,
        message[:60],
        reply[:80].replace("\n", " "),
    )
    return ChatResponse(sessionId=session_id, reply=reply)


@app.exception_handler(ChatError)
def handle_chat_error(_request, exc: ChatError):
    return JSONResponse(status_code=exc.status_code, content={"detail": exc.message})


if __name__ == "__main__":
    import uvicorn

    uvicorn.run("main:app", host="127.0.0.1", port=8000, reload=False)
