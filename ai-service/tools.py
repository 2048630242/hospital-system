"""医院数据工具：全部通过现有 Spring Boot 后端的公开 REST 接口读取，不直连数据库。"""
import datetime as dt

import httpx

from config import HOSPITAL_API_BASE, HOSPITAL_API_TIMEOUT

WEEKDAYS = ["周一", "周二", "周三", "周四", "周五", "周六", "周日"]
SLOT_START = {"上午": 9, "下午": 14}  # 与后端 AppointmentService 生成的就诊时间一致


class HospitalApiError(Exception):
    """后端返回业务错误或网络异常时抛出，由 execute_tool 统一转成 {"error": ...}。"""


def _fetch(path: str, params: dict | None = None):
    url = f"{HOSPITAL_API_BASE}{path}"
    try:
        resp = httpx.get(url, params=params, timeout=HOSPITAL_API_TIMEOUT)
        resp.raise_for_status()
        payload = resp.json()
    except httpx.TimeoutException as exc:
        raise HospitalApiError("医院数据服务响应超时") from exc
    except httpx.HTTPError as exc:
        raise HospitalApiError("医院数据服务暂时无法访问") from exc
    except ValueError as exc:
        raise HospitalApiError("医院数据服务返回格式异常") from exc

    if not isinstance(payload, dict):
        raise HospitalApiError("医院数据服务返回格式异常")
    if payload.get("code") not in (0, 200):
        raise HospitalApiError(str(payload.get("message") or "查询失败"))
    return payload.get("data")


def _weekday(date_text: str) -> str:
    try:
        return WEEKDAYS[dt.date.fromisoformat(date_text).weekday()]
    except (ValueError, TypeError):
        return ""


def _as_int(value, field: str) -> int:
    try:
        return int(value)
    except (TypeError, ValueError):
        raise HospitalApiError(f"参数 {field} 应为整数") from None


# ------------------------------------------------------------
# 工具实现（返回 dict，可直接 json.dumps 交给模型）
# ------------------------------------------------------------

def list_departments() -> dict:
    """查询全部科室。"""
    rows = _fetch("/api/departments") or []
    return {
        "departments": [
            {"id": r.get("id"), "name": r.get("deptName"), "description": r.get("description")}
            for r in rows
        ]
    }


def list_doctors(dept_id=None) -> dict:
    """查询医生列表；dept_id 为空时返回全部医生。"""
    params = None
    if dept_id not in (None, ""):
        params = {"deptId": _as_int(dept_id, "dept_id")}
    rows = _fetch("/api/doctors", params) or []
    return {
        "doctors": [
            {
                "id": r.get("id"),
                "name": r.get("name"),
                "title": r.get("title"),
                "deptId": r.get("deptId"),
                "deptName": r.get("deptName"),
                "introduction": r.get("introduction"),
            }
            for r in rows
        ]
    }


def get_doctor(doctor_id) -> dict:
    """查询单个医生详情。"""
    row = _fetch(f"/api/doctors/{_as_int(doctor_id, 'doctor_id')}")
    if not row:
        return {"error": "未找到该医生"}
    return {
        "doctor": {
            "id": row.get("id"),
            "name": row.get("name"),
            "title": row.get("title"),
            "deptId": row.get("deptId"),
            "deptName": row.get("deptName"),
            "introduction": row.get("introduction"),
        }
    }


def list_schedules(doctor_id) -> dict:
    """查询某位医生当前仍可预约的排班（只保留未来且尚未开始的时段）。"""
    doctor_pk = _as_int(doctor_id, "doctor_id")
    rows = _fetch("/api/schedules", {"doctorId": doctor_pk}) or []

    now = dt.datetime.now()
    today = now.date()
    available = []
    for r in rows:
        work_date = r.get("workDate")
        slot = r.get("timeSlot")
        if not work_date or slot not in SLOT_START:
            continue
        try:
            day = dt.date.fromisoformat(work_date)
            slot_time = dt.datetime.combine(day, dt.time(SLOT_START[slot]))
        except ValueError:
            continue
        remain = r.get("remain") or 0
        if remain <= 0 or slot_time <= now:
            continue  # 历史排班 / 当天已过时段 / 无号，均不提供给用户
        available.append(
            {
                "scheduleId": r.get("id"),
                "doctorId": r.get("doctorId"),
                "workDate": work_date,
                "weekday": _weekday(work_date),
                "timeSlot": slot,
                "total": r.get("total"),
                "remain": remain,
                "isToday": day == today,
            }
        )

    available.sort(key=lambda x: (x["workDate"], x["timeSlot"]))
    if not available:
        return {"schedules": [], "note": "该医生当前没有可预约的排班"}
    return {"today": today.isoformat(), "schedules": available}


def list_notices() -> dict:
    """查询医院公告。"""
    rows = _fetch("/api/notices") or []
    return {
        "notices": [
            {
                "title": r.get("title"),
                "content": r.get("content"),
                "publishTime": (r.get("createTime") or "").replace("T", " ")[:16],
            }
            for r in rows
        ]
    }


# ------------------------------------------------------------
# 给大模型用的工具声明（OpenAI function calling 格式）
# ------------------------------------------------------------

TOOL_SCHEMAS = [
    {
        "type": "function",
        "function": {
            "name": "list_departments",
            "description": "查询医院全部科室列表（含科室ID、名称、简介）。",
            "parameters": {"type": "object", "properties": {}, "required": []},
        },
    },
    {
        "type": "function",
        "function": {
            "name": "list_doctors",
            "description": "查询医生列表（姓名、职称、所属科室、简介）。可按科室ID筛选，不传则返回全部医生。",
            "parameters": {
                "type": "object",
                "properties": {
                    "dept_id": {"type": "integer", "description": "科室ID，可选"}
                },
                "required": [],
            },
        },
    },
    {
        "type": "function",
        "function": {
            "name": "get_doctor",
            "description": "根据医生ID查询医生详情。",
            "parameters": {
                "type": "object",
                "properties": {
                    "doctor_id": {"type": "integer", "description": "医生ID"}
                },
                "required": ["doctor_id"],
            },
        },
    },
    {
        "type": "function",
        "function": {
            "name": "list_schedules",
            "description": "查询某位医生当前仍可预约的排班：出诊日期、周几、时段（上午/下午）、总号数与剩余号数。",
            "parameters": {
                "type": "object",
                "properties": {
                    "doctor_id": {"type": "integer", "description": "医生ID"}
                },
                "required": ["doctor_id"],
            },
        },
    },
    {
        "type": "function",
        "function": {
            "name": "list_notices",
            "description": "查询医院最新公告（如停诊通知、节假日门诊安排、就诊须知）。",
            "parameters": {"type": "object", "properties": {}, "required": []},
        },
    },
]

TOOL_FUNCS = {
    "list_departments": list_departments,
    "list_doctors": list_doctors,
    "get_doctor": get_doctor,
    "list_schedules": list_schedules,
    "list_notices": list_notices,
}


def execute_tool(name: str, raw_arguments: str) -> dict:
    """执行模型请求的工具调用；任何失败都转成 {"error": "..."} 让模型自行组织话术。"""
    import json

    func = TOOL_FUNCS.get(name)
    if func is None:
        return {"error": f"未知工具：{name}"}

    try:
        args = json.loads(raw_arguments) if raw_arguments else {}
    except json.JSONDecodeError:
        return {"error": "工具参数不是合法的 JSON"}
    if not isinstance(args, dict):
        args = {}

    try:
        return func(**args)
    except HospitalApiError as exc:
        return {"error": str(exc)}
    except TypeError:
        return {"error": "工具参数不正确"}
    except Exception:  # noqa: BLE001 兜底，避免单次工具异常拖垮整个对话
        return {"error": "查询过程中出现异常，请稍后再试"}
