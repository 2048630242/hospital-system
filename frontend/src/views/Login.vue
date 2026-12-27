<template>
  <div class="login-page">
    <!-- 左侧品牌区 -->
    <div class="brand-panel">
      <div class="deco deco-1"></div>
      <div class="deco deco-2"></div>

      <div class="brand-content">
        <div class="logo-row">
          <div class="logo">
            <span class="logo-cross"></span>
          </div>
          <span class="brand-name">医路通 · 医院挂号系统</span>
        </div>

        <h1 class="slogan">让就医挂号<br />更简单、更高效</h1>
        <p class="desc">在线预约 · 智能分诊 · 一键挂号</p>

      </div>
    </div>

    <!-- 右侧表单区 -->
    <div class="form-panel">
      <div class="form-wrap">
        <h2 class="welcome">欢迎回来</h2>
        <p class="sub">请选择身份并登录你的账号</p>

        <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
          <el-form-item label="角色">
            <el-radio-group v-model="form.role" class="role-group">
              <el-radio-button value="PATIENT">患者</el-radio-button>
              <el-radio-button value="DOCTOR">医生</el-radio-button>
              <el-radio-button value="ADMIN">管理员</el-radio-button>
            </el-radio-group>
          </el-form-item>

          <el-form-item label="账号" prop="username">
            <el-input v-model="form.username" placeholder="请输入账号" autocomplete="username">
              <template #prefix>
                <svg class="icon" viewBox="0 0 24 24" fill="currentColor">
                  <path d="M12 12c2.76 0 5-2.24 5-5s-2.24-5-5-5-5 2.24-5 5 2.24 5 5 5zm0 2c-3.33 0-10 1.67-10 5v2a1 1 0 0 0 1 1h18a1 1 0 0 0 1-1v-2c0-3.33-6.67-5-10-5z" />
                </svg>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item label="密码" prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="请输入密码"
              show-password
              autocomplete="current-password"
              @keyup.enter="handleLogin"
            >
              <template #prefix>
                <svg class="icon" viewBox="0 0 24 24" fill="currentColor">
                  <path d="M18 8h-1V6c0-2.76-2.24-5-5-5S7 3.24 7 6v2H6c-1.1 0-2 .9-2 2v10c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V10c0-1.1-.9-2-2-2zm-6 9c-1.1 0-2-.9-2-2s.9-2 2-2 2 .9 2 2-.9 2-2 2zm3.1-9H8.9V6c0-1.71 1.39-3.1 3.1-3.1s3.1 1.39 3.1 3.1v2z" />
                </svg>
              </template>
            </el-input>
          </el-form-item>

          <el-button type="primary" class="submit" :loading="loading" @click="handleLogin">
            登 录
          </el-button>

          <div class="link">
            还没有账号？<router-link to="/register">去注册</router-link>
          </div>
        </el-form>
      </div>

      <div class="footer">© 2026 医路通 · 医院挂号系统</div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login } from '@/api'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)
const form = reactive({ username: '', password: '', role: 'PATIENT' })
const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}

function handleLogin() {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      const data = await login({ username: form.username, password: form.password, role: form.role })
      userStore.setLogin(data)
      ElMessage.success('登录成功')
      router.push('/home')
    } catch (e) {
      // 错误提示已由响应拦截器处理
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.login-page {
  height: 100%;
  display: flex;
  overflow: hidden;
}

/* ---------- 左侧品牌区 ---------- */
.brand-panel {
  position: relative;
  flex: 1.1;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(160deg, #38bdf8 0%, #2563eb 55%, #1d4ed8 100%);
  color: #fff;
  overflow: hidden;
}

.brand-content {
  position: relative;
  z-index: 2;
  text-align: center;
  padding: 40px;
  animation: fade-in 0.6s ease both;
}

.logo-row {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  margin-bottom: 48px;
}

.logo {
  width: 40px;
  height: 40px;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(4px);
  display: flex;
  align-items: center;
  justify-content: center;
}

.logo-cross {
  position: relative;
  width: 20px;
  height: 20px;
}

.logo-cross::before,
.logo-cross::after {
  content: '';
  position: absolute;
  background: #fff;
  border-radius: 2px;
}

.logo-cross::before {
  left: 50%;
  top: 0;
  width: 6px;
  height: 100%;
  transform: translateX(-50%);
}

.logo-cross::after {
  top: 50%;
  left: 0;
  height: 6px;
  width: 100%;
  transform: translateY(-50%);
}

.brand-name {
  font-size: 18px;
  font-weight: 600;
  letter-spacing: 1px;
}

.slogan {
  font-size: 40px;
  line-height: 1.3;
  margin: 0 0 16px;
  font-weight: 700;
}

.desc {
  font-size: 15px;
  opacity: 0.9;
  letter-spacing: 2px;
  margin: 0 0 36px;
}

.hero {
  width: 260px;
  filter: drop-shadow(0 18px 30px rgba(0, 0, 0, 0.25));
  animation: float 4.5s ease-in-out infinite;
}

/* 装饰圆形 */
.deco {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.08);
}

.deco-1 {
  width: 380px;
  height: 380px;
  top: -120px;
  right: -120px;
}

.deco-2 {
  width: 260px;
  height: 260px;
  bottom: -80px;
  left: -80px;
}

/* ---------- 右侧表单区 ---------- */
.form-panel {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: #fff;
  padding: 40px;
}

.form-wrap {
  width: 100%;
  max-width: 380px;
  animation: fade-up 0.6s ease both;
}

.welcome {
  font-size: 28px;
  margin: 0 0 8px;
  color: #1f2d3d;
}

.sub {
  margin: 0 0 32px;
  color: #909399;
  font-size: 14px;
}

.role-group {
  width: 100%;
}

.role-group :deep(.el-radio-button__inner) {
  width: 100%;
  min-width: 96px;
}

.icon {
  width: 16px;
  height: 16px;
  color: #a8abb2;
}

.submit {
  width: 100%;
  height: 44px;
  font-size: 16px;
  letter-spacing: 4px;
  border-radius: 8px;
}

.link {
  margin-top: 18px;
  text-align: center;
  font-size: 14px;
  color: #909399;
}

.link a {
  color: #2563eb;
  text-decoration: none;
}

.footer {
  position: absolute;
  bottom: 24px;
  font-size: 12px;
  color: #c0c4cc;
}

/* ---------- 动画 ---------- */
@keyframes fade-in {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}

@keyframes fade-up {
  from {
    opacity: 0;
    transform: translateY(16px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes float {
  0%,
  100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-14px);
  }
}

/* ---------- 响应式 ---------- */
@media (max-width: 900px) {
  .brand-panel {
    display: none;
  }
}
</style>
