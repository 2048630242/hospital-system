<template>
  <div>
    <el-card>
      <div class="toolbar">
        <el-button type="primary" @click="openDialog">新增排班</el-button>
      </div>
      <el-table :data="list" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="doctorName" label="医生" width="120" />
        <el-table-column prop="workDate" label="日期" width="150" />
        <el-table-column label="时段" width="100">
          <template #default="{ row }">{{ row.timeSlot }}</template>
        </el-table-column>
        <el-table-column prop="total" label="总号数" width="100" />
        <el-table-column prop="remain" label="剩余号数" width="100" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="danger" link @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" title="新增排班" width="460px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="医生">
          <el-select v-model="form.doctorId" placeholder="请选择医生" style="width: 100%">
            <el-option v-for="d in doctors" :key="d.id" :label="d.name" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期">
          <el-date-picker v-model="form.workDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="时段">
          <el-radio-group v-model="form.timeSlot">
            <el-radio value="上午">上午</el-radio>
            <el-radio value="下午">下午</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="总号数">
          <el-input-number v-model="form.total" :min="1" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminListSchedules, adminListDoctors, createSchedule, deleteSchedule } from '@/api'

const list = ref([])
const doctors = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const form = reactive({ doctorId: null, workDate: '', timeSlot: '上午', total: 10 })

async function load() {
  loading.value = true
  try {
    list.value = (await adminListSchedules()) || []
    doctors.value = (await adminListDoctors()) || []
  } catch (e) {
    list.value = []
  } finally {
    loading.value = false
  }
}

function openDialog() {
  form.doctorId = null
  form.workDate = ''
  form.timeSlot = '上午'
  form.total = 10
  dialogVisible.value = true
}

async function save() {
  if (!form.doctorId || !form.workDate) return ElMessage.warning('请选择医生和日期')
  await createSchedule({
    doctorId: form.doctorId,
    workDate: form.workDate,
    timeSlot: form.timeSlot,
    total: form.total,
  })
  ElMessage.success('排班成功')
  dialogVisible.value = false
  load()
}

function remove(row) {
  ElMessageBox.confirm('确定删除该排班吗？', '提示', { type: 'warning' })
    .then(async () => {
      await deleteSchedule(row.id)
      ElMessage.success('已删除')
      load()
    })
    .catch(() => {})
}

onMounted(load)
</script>

<style scoped>
.toolbar {
  margin-bottom: 16px;
}
</style>
