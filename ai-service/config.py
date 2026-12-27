"""智能客服配置：优先读环境变量，其次读同目录 .env 文件。"""
import os
from pathlib import Path


def _load_dotenv(path: Path) -> None:
    """极简 .env 加载器：KEY=VALUE，忽略空行、注释；不覆盖已有环境变量。"""
    if not path.exists():
        return
    for raw in path.read_text(encoding="utf-8").splitlines():
        line = raw.strip()
        if not line or line.startswith("#") or "=" not in line:
            continue
        key, _, value = line.partition("=")
        key = key.strip()
        value = value.strip().strip('"').strip("'")
        if key and key not in os.environ:
            os.environ[key] = value


_load_dotenv(Path(__file__).with_name(".env"))

# ===== 大模型（OpenAI 兼容接口，默认 DeepSeek） =====
LLM_API_KEY = os.getenv("LLM_API_KEY") or os.getenv("DEEPSEEK_API_KEY") or ""
LLM_BASE_URL = os.getenv("LLM_BASE_URL", "https://api.deepseek.com").rstrip("/")
LLM_MODEL = os.getenv("LLM_MODEL", "deepseek-chat")
LLM_TEMPERATURE = float(os.getenv("LLM_TEMPERATURE", "0.3"))
LLM_TIMEOUT = float(os.getenv("LLM_TIMEOUT", "40"))
LLM_MAX_ROUNDS = int(os.getenv("LLM_MAX_ROUNDS", "5"))

# ===== 现有医院后端（Spring Boot） =====
HOSPITAL_API_BASE = os.getenv("HOSPITAL_API_BASE", "http://127.0.0.1:8080").rstrip("/")
HOSPITAL_API_TIMEOUT = float(os.getenv("HOSPITAL_API_TIMEOUT", "8"))

# ===== 会话 =====
HISTORY_LIMIT = int(os.getenv("CHAT_HISTORY_LIMIT", "20"))  # 保留最近 N 条消息（10 轮）
SESSION_TTL_SECONDS = int(os.getenv("CHAT_SESSION_TTL_SECONDS", "7200"))
MAX_SESSIONS = int(os.getenv("CHAT_MAX_SESSIONS", "500"))
