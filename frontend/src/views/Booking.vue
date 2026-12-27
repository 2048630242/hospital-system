<template>
  <div>
    <el-card header="预约挂号" v-loading="loading">
      <div class="doctor-info">
        <h3>{{ doctor.name }} <el-tag>{{ doctor.title }}</el-tag></h3>
        <p class="intro">{{ doctor.introduction }}</p>
      </div>
      <el-divider />
      <el-form label-width="100px">
        <el-form-item label="选择时段">
          <el-radio-group v-model="scheduleId">
            <el-radio v-for="s in schedules" :key="s.id" :value="s.id" border class="slot-radio">
              {{ s.workDate }} {{ s.timeSlot }}（余 {{ s.remain }}）
            </el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :disabled="!scheduleId" :loading="submitting" @click="submit">
            确认挂号
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getDoctor, listSchedules, createAppointment } from '@/api'

const route = useRoute()
const router = useRouter()
const doctorId = route.params.doctorId
const doctor = ref({})
const schedules = ref([])
const scheduleId = ref(null)
const loading = ref(false)
const submitting = ref(false)

async function load() {
  loading.value = true
  try {
    doctor.value = (await getDoctor(doctorId)) || {}
    schedules.value = (await listSchedules({ doctorId })) || []
  } catch (e) {
    doctor.value = {}
    schedules.value = []
  } finally {
    loading.value = false
  }
}

async function submit() {
  submitting.value = true
  try {
    await createAppointment({ scheduleId: scheduleId.value })
    ElMessage.success('挂号成功')
    router.push('/my')
  } catch (e) {
    // 号已抢完等错误由拦截器提示
  } finally {
    submitting.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.doctor-info h3 {
  margin: 0 0 8px;
}
.intro {
  color: #909399;
  margin: 0;
}
.slot-radio {
  margin-right: 12px;
  margin-bottom: 12px;
}
</style>
