<template>
  <div>
    <el-card>
      <div class="filter">
        <el-select v-model="deptId" placeholder="全部科室" clearable style="width: 200px" @change="load">
          <el-option v-for="d in departments" :key="d.id" :label="d.deptName" :value="d.id" />
        </el-select>
      </div>
      <el-table :data="doctors" v-loading="loading">
        <el-table-column prop="name" label="姓名" width="120" />
        <el-table-column prop="title" label="职称" width="150" />
        <el-table-column prop="deptName" label="科室" width="150" />
        <el-table-column prop="introduction" label="简介" show-overflow-tooltip />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="goBooking(row)">预约挂号</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { listDoctors, listDepartments } from '@/api'

const route = useRoute()
const router = useRouter()
const doctors = ref([])
const departments = ref([])
const deptId = ref(route.query.deptId ? Number(route.query.deptId) : '')
const loading = ref(false)

function goBooking(row) {
  router.push(`/booking/${row.id}`)
}

async function load() {
  loading.value = true
  try {
    doctors.value = (await listDoctors({ deptId: deptId.value || undefined })) || []
  } catch (e) {
    doctors.value = []
  } finally {
    loading.value = false
  }
}
onMounted(async () => {
  try {
    departments.value = (await listDepartments()) || []
  } catch (e) {
    departments.value = []
  }
  load()
})
</script>

<style scoped>
.filter {
  margin-bottom: 16px;
}
</style>
