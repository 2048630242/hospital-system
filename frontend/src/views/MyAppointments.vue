<template>
  <div>
    <el-card header="我的挂号">
      <el-table :data="list" v-loading="loading">
        <el-table-column prop="id" label="单号" width="80" />
        <el-table-column prop="doctorName" label="医生" width="120" />
        <el-table-column prop="deptName" label="科室" width="120" />
        <el-table-column prop="appointTime" label="就诊时间" />
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="statusType(effStatus(row))">{{ statusText(effStatus(row)) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button v-if="canCancel(row)" type="danger" link @click="cancel(row)">退号</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listMyAppointments, cancelAppointment } from '@/api'

const list = ref([])
const loading = ref(false)

function statusText(s) {
  return { 0: '待就诊', 1: '已就诊', 2: '已取消' }[s] || '未知'
}
function statusType(s) {
  return { 0: 'warning', 1: 'success', 2: 'info' }[s] || 'info'
}
function isExpired(row) {
  return row.status === 0 && row.appointTime && new Date(row.appointTime) <= new Date()
}
function effStatus(row) {
  return isExpired(row) ? 2 : row.status
}
function canCancel(row) {
  return row.status === 0 && !isExpired(row)
}

async function load() {
  loading.value = true
  try {
    list.value = (await listMyAppointments()) || []
  } catch (e) {
    list.value = []
  } finally {
    loading.value = false
  }
}

function cancel(row) {
  ElMessageBox.confirm('确定退号吗？', '提示', { type: 'warning' })
    .then(async () => {
      await cancelAppointment(row.id)
      ElMessage.success('已退号')
      load()
    })
    .catch(() => {})
}

onMounted(load)
</script>
