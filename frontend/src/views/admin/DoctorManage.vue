<template>
  <div>
    <el-card>
      <div class="toolbar">
        <el-button type="primary" @click="openDialog()">新增医生</el-button>
      </div>
      <el-table :data="list" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="姓名" width="120" />
        <el-table-column prop="title" label="职称" width="140" />
        <el-table-column prop="deptName" label="科室" width="140" />
        <el-table-column prop="introduction" label="简介" show-overflow-tooltip />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="openDialog(row)">编辑</el-button>
            <el-button type="danger" link @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑医生' : '新增医生'" width="460px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="姓名">
          <el-input v-model="form.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="科室">
          <el-select v-model="form.deptId" placeholder="请选择科室" style="width: 100%">
            <el-option v-for="d in departments" :key="d.id" :label="d.deptName" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="职称">
          <el-input v-model="form.title" placeholder="如：主任医师" />
        </el-form-item>
        <el-form-item label="简介">
          <el-input v-model="form.introduction" type="textarea" placeholder="请输入简介" />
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
import {
  adminListDoctors,
  adminListDepartments,
  createDoctor,
  updateDoctor,
  deleteDoctor,
} from '@/api'

const list = ref([])
const departments = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const form = reactive({ id: null, name: '', deptId: null, title: '', introduction: '' })

async function load() {
  loading.value = true
  try {
    list.value = (await adminListDoctors()) || []
    departments.value = (await adminListDepartments()) || []
  } catch (e) {
    list.value = []
  } finally {
    loading.value = false
  }
}

function openDialog(row) {
  form.id = row ? row.id : null
  form.name = row ? row.name : ''
  form.deptId = row ? row.deptId : null
  form.title = row ? row.title : ''
  form.introduction = row ? row.introduction : ''
  dialogVisible.value = true
}

async function save() {
  if (!form.name || !form.deptId) return ElMessage.warning('请填写姓名和科室')
  const data = { name: form.name, deptId: form.deptId, title: form.title, introduction: form.introduction }
  if (form.id) {
    await updateDoctor(form.id, data)
  } else {
    await createDoctor(data)
  }
  ElMessage.success('保存成功')
  dialogVisible.value = false
  load()
}

function remove(row) {
  ElMessageBox.confirm(`确定删除医生「${row.name}」吗？`, '提示', { type: 'warning' })
    .then(async () => {
      await deleteDoctor(row.id)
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
