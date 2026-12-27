<template>
  <el-container class="layout">
    <el-aside width="200px" class="aside">
      <div class="logo">医院挂号系统</div>
      <el-menu :default-active="route.path" router>
        <el-menu-item v-for="m in menus" :key="m.path" :index="m.path">
          {{ m.label }}
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <span class="user-info">{{ roleText }} · {{ userStore.name || userStore.username }}</span>
        <el-button link type="danger" @click="handleLogout">退出登录</el-button>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
    <ChatWidget />
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { useUserStore } from '@/store/user'
import { logout } from '@/api'
import ChatWidget from '@/components/ChatWidget.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const roleText = computed(
  () => ({ PATIENT: '患者', DOCTOR: '医生', ADMIN: '管理员' }[userStore.role] || '用户')
)

// 根据角色动态生成侧边栏菜单
const menus = computed(() => {
  const role = userStore.role
  if (role === 'DOCTOR') {
    return [
      { path: '/doctor/schedule', label: '我的排班' },
      { path: '/doctor/patients', label: '患者列表' },
      { path: '/profile', label: '个人中心' },
    ]
  }
  if (role === 'ADMIN') {
    return [
      { path: '/home', label: '首页' },
      { path: '/admin/departments', label: '科室管理' },
      { path: '/admin/doctors', label: '医生管理' },
      { path: '/admin/schedules', label: '排班管理' },
      { path: '/admin/notices', label: '公告管理' },
      { path: '/profile', label: '个人中心' },
    ]
  }
  return [
    { path: '/home', label: '首页' },
    { path: '/doctors', label: '预约挂号' },
    { path: '/my', label: '我的挂号' },
    { path: '/profile', label: '个人中心' },
  ]
})

function handleLogout() {
  ElMessageBox.confirm('确定退出登录吗？', '提示', { type: 'warning' })
    .then(async () => {
      try {
        await logout()
      } catch (e) {
        // 即使后端注销失败也清理本地登录态
      }
      userStore.logout()
      router.push('/login')
    })
    .catch(() => {})
}
</script>

<style scoped>
.layout {
  height: 100%;
}
.aside {
  background: #fff;
  border-right: 1px solid #e4e7ed;
}
.logo {
  height: 60px;
  line-height: 60px;
  text-align: center;
  font-size: 16px;
  font-weight: 600;
  color: #409eff;
}
.menu {
  border-right: none;
}
.header {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 16px;
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
}
.user-info {
  color: #606266;
}
.main {
  background: #f5f7fa;
}
</style>
