<template>
  <div>
    <el-row :gutter="20">
      <el-col :span="16">
        <el-card header="科室导航">
          <el-row :gutter="12">
            <el-col v-for="d in departments" :key="d.id" :span="6">
              <div class="dept" @click="goDoctors(d.id)">{{ d.deptName }}</div>
            </el-col>
          </el-row>
          <el-empty v-if="!departments.length" description="暂无科室数据" />
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card header="医院公告">
          <el-timeline v-if="notices.length">
            <el-timeline-item v-for="n in notices" :key="n.id" :timestamp="formatTime(n.createTime)">
              {{ n.title }}
            </el-timeline-item>
          </el-timeline>
          <el-empty v-else description="暂无公告" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { listDepartments, listNotices } from '@/api'

const router = useRouter()
const departments = ref([])
const notices = ref([])

function goDoctors(deptId) {
  router.push({ path: '/doctors', query: { deptId } })
}

function formatTime(t) {
  return t ? t.replace('T', ' ').slice(0, 16) : ''
}

onMounted(async () => {
  try {
    departments.value = (await listDepartments()) || []
    notices.value = (await listNotices()) || []
  } catch (e) {
    // 后端未就绪时静默失败，页面显示空状态
  }
})
</script>

<style scoped>
.dept {
  height: 48px;
  line-height: 48px;
  text-align: center;
  margin-bottom: 12px;
  border-radius: 6px;
  background: #f0f7ff;
  color: #409eff;
  cursor: pointer;
  transition: all 0.2s;
}
.dept:hover {
  background: #409eff;
  color: #fff;
}
</style>
