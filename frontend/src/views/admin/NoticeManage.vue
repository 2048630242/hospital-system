<template>
  <div>
    <el-card>
      <div class="toolbar">
        <el-button type="primary" @click="openDialog">发布公告</el-button>
      </div>
      <el-table :data="list" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="标题" width="240" />
        <el-table-column prop="content" label="内容" show-overflow-tooltip />
        <el-table-column prop="createTime" label="发布时间" width="180" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="danger" link @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    <el-dialog v-model="dialogVisible" title="发布公告" width="460px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="标题">
          <el-input v-model="form.title" placeholder="请输入公告标题" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="form.content" type="textarea" :rows="5" placeholder="请输入公告内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="save">发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>
<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminListNotices, createNotice, deleteNotice } from '@/api'

const list = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const form = reactive({ title: '', content: '' })

async function load() {
  loading.value = true
  try {
    list.value = (await adminListNotices()) || []
  } catch (e) {
    list.value = []
  } finally {
    loading.value = false
  }
}

function openDialog() {
  form.title = ''
  form.content = ''
  dialogVisible.value = true
}

async function save() {
  if (!form.title) return ElMessage.warning('请输入公告标题')
  await createNotice({ title: form.title, content: form.content })
  ElMessage.success('发布成功')
  dialogVisible.value = false
  load()
}

function remove(row) {
  ElMessageBox.confirm(`确定删除公告「${row.title}」吗？`, '提示', { type: 'warning' })
    .then(async () => {
      await deleteNotice(row.id)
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
