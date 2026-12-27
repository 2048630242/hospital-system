<template>
  <div>
    <el-card>
      <div class="toolbar">
        <el-button type="primary" @click="openDialog()">新增科室</el-button>
      </div>
      <el-table :data="list" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="deptName" label="科室名称" width="200" />
        <el-table-column prop="description" label="简介" show-overflow-tooltip />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="openDialog(row)">编辑</el-button>
            <el-button type="danger" link @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑科室' : '新增科室'" width="420px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="名称">
          <el-input v-model="form.deptName" placeholder="请输入科室名称" />
        </el-form-item>
        <el-form-item label="简介">
          <el-input v-model="form.description" type="textarea" placeholder="请输入简介" />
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
import { adminListDepartments, createDepartment, updateDepartment, deleteDepartment } from '@/api'

const list = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const form = reactive({ id: null, deptName: '', description: '' })

async function load() {
  loading.value = true
  try {
    list.value = (await adminListDepartments()) || []
  } catch (e) {
    list.value = []
  } finally {
    loading.value = false
  }
}

function openDialog(row) {
  form.id = row ? row.id : null
  form.deptName = row ? row.deptName : ''
  form.description = row ? row.description : ''
  dialogVisible.value = true
}

async function save() {
  if (!form.deptName) return ElMessage.warning('请输入科室名称')
  if (form.id) {
    await updateDepartment(form.id, { deptName: form.deptName, description: form.description })
  } else {
    await createDepartment({ deptName: form.deptName, description: form.description })
  }
  ElMessage.success('保存成功')
  dialogVisible.value = false
  load()
}

function remove(row) {
  ElMessageBox.confirm(`确定删除科室「${row.deptName}」吗？`, '提示', { type: 'warning' })
    .then(async () => {
      await deleteDepartment(row.id)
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
