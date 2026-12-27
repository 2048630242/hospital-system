<template>
  <div>
    <el-card header="个人中心">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="账号">{{ userStore.username }}</el-descriptions-item>
        <el-descriptions-item label="姓名">{{ userStore.name }}</el-descriptions-item>
        <el-descriptions-item label="角色">{{ roleText }}</el-descriptions-item>
      </el-descriptions>
      <el-button type="danger" class="logout" @click="handleLogout">退出登录</el-button>
    </el-card>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { useUserStore } from '@/store/user'
import { logout } from '@/api'
const router = useRouter()
const userStore = useUserStore()

const roleText = computed(
  () => ({ PATIENT: '患者', DOCTOR: '医生', ADMIN: '管理员' }[userStore.role] || '未知')
)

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
.logout {
  margin-top: 20px;
}
</style>
