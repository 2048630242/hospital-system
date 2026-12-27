<template>
  <div class="ai-chat">
    <transition name="ai-pop">
      <section v-if="open" class="ai-panel" role="dialog" aria-label="智能客服">
        <header class="ai-header">
          <div class="ai-title">
            <span class="ai-avatar" aria-hidden="true">
              <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                <path d="M21 11.5a8.4 8.4 0 0 1-8.5 8.3 8.9 8.9 0 0 1-3.8-.8L3 21l1.9-5.2a8 8 0 0 1-1.9-5.3A8.4 8.4 0 0 1 11.5 2 8.4 8.4 0 0 1 21 11.5z" />
                <path d="M8.5 11.5h.01M12.5 11.5h.01M16.5 11.5h.01" />
              </svg>
            </span>
            <div class="ai-title-text">
              <div class="ai-name">智能客服 · 小医</div>
              <div class="ai-sub">可查科室、医生排班与公告</div>
            </div>
          </div>
          <div class="ai-actions">
            <button class="ai-icon-btn" type="button" title="新对话" @click="resetSession">
              <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                <path d="M3 12a9 9 0 1 0 3-6.7" />
                <path d="M3 4v5h5" />
              </svg>
            </button>
            <button class="ai-icon-btn" type="button" title="收起" @click="open = false">
              <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round">
                <path d="M6 6l12 12M18 6L6 18" />
              </svg>
            </button>
          </div>
        </header>

        <div ref="listRef" class="ai-messages">
          <div v-for="(m, i) in messages" :key="i" :class="['ai-row', m.role]">
            <div :class="['ai-bubble', { 'is-error': m.error }]">{{ m.content }}</div>
          </div>
          <div v-if="sending" class="ai-row assistant">
            <div class="ai-bubble ai-typing" aria-label="正在输入">
              <span></span><span></span><span></span>
            </div>
          </div>
        </div>

        <div v-if="messages.length <= 1 && !sending" class="ai-quick">
          <button v-for="q in quickQuestions" :key="q" type="button" @click="send(q)">{{ q }}</button>
        </div>

        <footer class="ai-input">
          <textarea
            v-model="draft"
            rows="1"
            maxlength="500"
            :disabled="sending"
            placeholder="输入问题，如：明天有哪些内科医生出诊？"
            @keydown.enter.exact.prevent="send()"
          ></textarea>
          <button class="ai-send" type="button" :disabled="!draft.trim() || sending" aria-label="发送" @click="send()">
            <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
              <path d="M22 2L11 13" />
              <path d="M22 2l-7 20-4-9-9-4 20-7z" />
            </svg>
          </button>
        </footer>
        <div class="ai-foot">回答仅供参考，具体以医院实际排班为准</div>
      </section>
    </transition>

    <button v-if="!open" class="ai-fab" type="button" aria-label="打开智能客服" @click="toggle">
      <svg viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
        <path d="M21 11.5a8.4 8.4 0 0 1-8.5 8.3 8.9 8.9 0 0 1-3.8-.8L3 21l1.9-5.2a8 8 0 0 1-1.9-5.3A8.4 8.4 0 0 1 11.5 2 8.4 8.4 0 0 1 21 11.5z" />
        <path d="M8.5 11.5h.01M12.5 11.5h.01M16.5 11.5h.01" />
      </svg>
      <span class="ai-fab-text">智能客服</span>
    </button>
  </div>
</template>

<script setup>
import { ref, nextTick } from 'vue'

const STORAGE_KEY = 'ai_chat_session'
const WELCOME = {
  role: 'assistant',
  content: '你好，我是智能客服小医。可以帮你查科室、医生排班和医院公告，也可以解答挂号、退号流程，请问有什么可以帮你？',
}
const quickQuestions = [
  '明天上午有哪些医生出诊？',
  '如何预约挂号？',
  '退号有什么规则？',
  '最近有什么公告？',
]

const open = ref(false)
const sending = ref(false)
const draft = ref('')
const listRef = ref(null)
const messages = ref([{ ...WELCOME }])

function readSession() {
  try {
    return sessionStorage.getItem(STORAGE_KEY) || ''
  } catch (e) {
    return ''
  }
}
function saveSession(id) {
  try {
    if (id) sessionStorage.setItem(STORAGE_KEY, id)
    else sessionStorage.removeItem(STORAGE_KEY)
  } catch (e) {
    // 隐私模式下 sessionStorage 不可用时忽略
  }
}
let sessionId = readSession()

function scrollToBottom() {
  nextTick(() => {
    const el = listRef.value
    if (el) el.scrollTop = el.scrollHeight
  })
}

function toggle() {
  open.value = !open.value
  if (open.value) scrollToBottom()
}

function resetSession() {
  sessionId = ''
  saveSession('')
  messages.value = [{ ...WELCOME }]
  draft.value = ''
  scrollToBottom()
}

async function send(preset) {
  const content = (typeof preset === 'string' ? preset : draft.value).trim()
  if (!content || sending.value) return
  if (typeof preset !== 'string') draft.value = ''

  messages.value.push({ role: 'user', content })
  sending.value = true
  scrollToBottom()

  try {
    const res = await fetch('/ai/chat', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ message: content, sessionId: sessionId || null }),
    })
    let data = null
    try {
      data = await res.json()
    } catch (e) {
      data = null
    }
    if (!res.ok) {
      const detail = data && data.detail
      throw new Error(typeof detail === 'string' ? detail : '智能客服暂时不可用，请稍后再试。')
    }
    if (data && data.sessionId) {
      sessionId = data.sessionId
      saveSession(sessionId)
    }
    messages.value.push({
      role: 'assistant',
      content: (data && data.reply) || '抱歉，我暂时没有理解你的问题，请换个说法再问一次。',
    })
  } catch (e) {
    const msg =
      e instanceof TypeError
        ? '连不上智能客服服务，请确认 Python 服务已启动（localhost:8000）。'
        : e.message || '智能客服暂时不可用，请稍后再试。'
    messages.value.push({ role: 'assistant', content: msg, error: true })
  } finally {
    sending.value = false
    scrollToBottom()
  }
}
</script>

<style scoped>
.ai-chat {
  position: fixed;
  right: 24px;
  bottom: 24px;
  z-index: 3000;
}

/* 悬浮按钮 */
.ai-fab {
  display: flex;
  align-items: center;
  gap: 8px;
  height: 52px;
  padding: 0 20px 0 16px;
  border: none;
  border-radius: 26px;
  background: linear-gradient(135deg, #38bdf8 0%, #2563eb 60%, #1d4ed8 100%);
  color: #fff;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  box-shadow: 0 10px 24px rgba(37, 99, 235, 0.35);
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}
.ai-fab:hover {
  transform: translateY(-2px);
  box-shadow: 0 14px 28px rgba(37, 99, 235, 0.42);
}

/* 面板 */
.ai-panel {
  width: 372px;
  height: 580px;
  max-height: calc(100vh - 48px);
  display: flex;
  flex-direction: column;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 18px 48px rgba(15, 23, 42, 0.22);
  overflow: hidden;
  border: 1px solid #e5ecf7;
}

.ai-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 16px;
  background: linear-gradient(160deg, #38bdf8 0%, #2563eb 65%, #1d4ed8 100%);
  color: #fff;
}
.ai-title {
  display: flex;
  align-items: center;
  gap: 10px;
}
.ai-avatar {
  width: 36px;
  height: 36px;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
}
.ai-name {
  font-size: 15px;
  font-weight: 600;
  line-height: 1.3;
}
.ai-sub {
  font-size: 12px;
  opacity: 0.85;
  margin-top: 2px;
}
.ai-actions {
  display: flex;
  gap: 4px;
}
.ai-icon-btn {
  width: 30px;
  height: 30px;
  border: none;
  border-radius: 8px;
  background: transparent;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: background 0.2s;
}
.ai-icon-btn:hover {
  background: rgba(255, 255, 255, 0.18);
}

.ai-messages {
  flex: 1;
  overflow-y: auto;
  padding: 16px 14px 8px;
  background: #f8fafc;
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.ai-row {
  display: flex;
}
.ai-row.user {
  justify-content: flex-end;
}
.ai-row.assistant {
  justify-content: flex-start;
}
.ai-bubble {
  max-width: 84%;
  padding: 10px 13px;
  border-radius: 14px;
  font-size: 14px;
  line-height: 1.65;
  white-space: pre-wrap;
  word-break: break-word;
}
.ai-row.assistant .ai-bubble {
  background: #fff;
  color: #303133;
  border: 1px solid #e6ebf5;
  border-top-left-radius: 4px;
}
.ai-row.user .ai-bubble {
  background: #2563eb;
  color: #fff;
  border-top-right-radius: 4px;
}
.ai-bubble.is-error {
  background: #fff7f7;
  color: #b42318;
  border-color: #fecaca;
}

.ai-typing {
  display: flex;
  align-items: center;
  gap: 5px;
  min-height: 40px;
}
.ai-typing span {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #94a3b8;
  animation: ai-bounce 1.2s infinite ease-in-out;
}
.ai-typing span:nth-child(2) {
  animation-delay: 0.15s;
}
.ai-typing span:nth-child(3) {
  animation-delay: 0.3s;
}

.ai-quick {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  padding: 4px 14px 10px;
  background: #f8fafc;
}
.ai-quick button {
  border: 1px solid #cfe0fb;
  background: #fff;
  color: #2563eb;
  font-size: 12px;
  line-height: 1;
  padding: 7px 10px;
  border-radius: 14px;
  cursor: pointer;
  transition: all 0.2s;
}
.ai-quick button:hover {
  background: #eff6ff;
  border-color: #93c5fd;
}

.ai-input {
  display: flex;
  align-items: flex-end;
  gap: 8px;
  padding: 10px 12px 6px;
  border-top: 1px solid #eef2f7;
  background: #fff;
}
.ai-input textarea {
  flex: 1;
  resize: none;
  border: 1px solid #dcdfe6;
  border-radius: 10px;
  padding: 9px 12px;
  font-size: 14px;
  line-height: 1.5;
  font-family: inherit;
  color: #303133;
  outline: none;
  max-height: 96px;
  transition: border-color 0.2s;
}
.ai-input textarea:focus {
  border-color: #2563eb;
}
.ai-input textarea:disabled {
  background: #f5f7fa;
  color: #a8abb2;
}
.ai-send {
  width: 38px;
  height: 38px;
  flex-shrink: 0;
  border: none;
  border-radius: 10px;
  background: #2563eb;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: opacity 0.2s, background 0.2s;
}
.ai-send:hover:not(:disabled) {
  background: #1d4ed8;
}
.ai-send:disabled {
  opacity: 0.45;
  cursor: not-allowed;
}
.ai-foot {
  text-align: center;
  font-size: 11px;
  color: #a8abb2;
  padding: 0 0 8px;
  background: #fff;
}

/* 过渡与动画 */
.ai-pop-enter-active,
.ai-pop-leave-active {
  transition: opacity 0.18s ease, transform 0.18s ease;
  transform-origin: right bottom;
}
.ai-pop-enter-from,
.ai-pop-leave-to {
  opacity: 0;
  transform: translateY(10px) scale(0.96);
}
@keyframes ai-bounce {
  0%,
  80%,
  100% {
    transform: translateY(0);
    opacity: 0.5;
  }
  40% {
    transform: translateY(-4px);
    opacity: 1;
  }
}

@media (max-width: 640px) {
  .ai-chat {
    right: 12px;
    bottom: 12px;
    left: 12px;
    display: flex;
    justify-content: flex-end;
  }
  .ai-panel {
    width: 100%;
    height: 72vh;
  }
  .ai-fab-text {
    display: none;
  }
  .ai-fab {
    width: 52px;
    padding: 0;
    justify-content: center;
  }
}
</style>
