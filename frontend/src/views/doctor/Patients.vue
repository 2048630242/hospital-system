<template>
  <div>
    <el-card header="我的患者">
      <el-table :data="list" v-loading="loading">
        <el-table-column prop="patientName" label="患者姓名" width="140" />
        <el-table-column prop="phone" label="手机号" width="160" />
        <el-table-column prop="appointTime" label="就诊时间" />
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'warning' : row.status === 1 ? 'success' : 'info'">
              {{ { 0: '待就诊', 1: '已就诊', 2: '已取消' }[row.status] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" type="primary" link @click="complete(row)">标记已就诊</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listMyPatients, completeAppointment } from '@/api'

const list = ref([])
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    list.value = (await listMyPatients()) || []
  } catch (e) {
    list.value = []
  } finally {
    loading.value = false
  }
}

function complete(row) {
  ElMessageBox.confirm('确定将该患者标记为已就诊吗？', '提示', { type: 'warning' })
    .then(async () => {
      await completeAppointment(row.id)
      ElMessage.success('已标记为已就诊')
      load()
    })
    .catch(() => {})
}

onMounted(load)
</script>
