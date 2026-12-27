<template>
  <div>
    <el-card header="我的排班">
      <el-table :data="list" v-loading="loading">
        <el-table-column prop="workDate" label="日期" width="150" />
        <el-table-column label="时段" width="120">
          <template #default="{ row }">{{ row.timeSlot }}</template>
        </el-table-column>
        <el-table-column prop="total" label="总号数" width="120" />
        <el-table-column prop="remain" label="剩余号数" width="120" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { listMySchedules } from '@/api'

const list = ref([])
const loading = ref(false)

onMounted(async () => {
  loading.value = true
  try {
    list.value = (await listMySchedules()) || []
  } catch (e) {
    list.value = []
  } finally {
    loading.value = false
  }
})
</script>
