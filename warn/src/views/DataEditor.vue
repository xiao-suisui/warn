<template>
  <div class="editor-page">
    <header class="editor-header">
      <h2>预警数据编辑</h2>
      <div class="actions">
        <el-button @click="goDashboard">返回首页</el-button>
      </div>
    </header>

    <el-card>
      <el-tabs v-model="activeTab">
        <el-tab-pane label="预警下发" name="dispatch">
          <div class="tab-actions">
            <el-button type="primary" @click="openCreateDispatch">新增下发记录</el-button>
          </div>
          <el-table :data="dispatchData" v-loading="loadingDispatch" border>
            <el-table-column prop="id" label="ID" width="70" />
            <el-table-column prop="occurredAt" label="日期" min-width="130" />
            <el-table-column prop="totalCount" label="总预警数量" min-width="110" />
            <el-table-column prop="sentCount" label="已下发数量" min-width="110" />
            <el-table-column prop="feedbackCount" label="下级反馈数量" min-width="120" />
            <el-table-column prop="noFeedbackCount" label="未反馈数量" min-width="110" />
            <el-table-column label="操作" width="170" fixed="right">
              <template #default="scope">
                <el-button link type="primary" @click="openEditDispatch(scope.row)">编辑</el-button>
                <el-button link type="danger" @click="handleDelete(scope.row.id)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="预警推送" name="push">
          <div class="tab-actions">
            <el-button type="primary" @click="openCreatePush">新增推送记录</el-button>
          </div>
          <el-table :data="pushData" v-loading="loadingPush" border>
            <el-table-column prop="id" label="ID" width="70" />
            <el-table-column prop="occurredAt" label="日期" min-width="130" />
            <el-table-column label="模块" min-width="100">
              <template #default="scope">
                {{ formatModule(scope.row.moduleType) }}
              </template>
            </el-table-column>
            <el-table-column prop="pushTotal" label="已推送总数" min-width="110" />
            <el-table-column prop="correctCount" label="正报数量" min-width="100" />
            <el-table-column prop="wrongCount" label="误报数量" min-width="100" />
            <el-table-column label="操作" width="170" fixed="right">
              <template #default="scope">
                <el-button link type="primary" @click="openEditPush(scope.row)">编辑</el-button>
                <el-button link type="danger" @click="handleDelete(scope.row.id)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <el-dialog v-model="dispatchDialogVisible" :title="dispatchForm.id ? '编辑下发记录' : '新增下发记录'" width="520px">
      <el-form :model="dispatchForm" label-width="120px">
        <el-form-item label="时间">
          <el-date-picker
            v-model="dispatchForm.occurredAt"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="请选择时间"
          />
        </el-form-item>
        <el-form-item label="总预警数量">
          <el-input-number v-model="dispatchForm.totalCount" :min="0" :step="1" />
        </el-form-item>
        <el-form-item label="已下发数量">
          <el-input-number v-model="dispatchForm.sentCount" :min="0" :step="1" />
        </el-form-item>
        <el-form-item label="下级反馈数量">
          <el-input-number v-model="dispatchForm.feedbackCount" :min="0" :step="1" />
        </el-form-item>
        <el-form-item label="未反馈数量">
          <el-input-number v-model="dispatchForm.noFeedbackCount" :min="0" :step="1" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dispatchDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submittingDispatch" @click="submitDispatch">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="pushDialogVisible" :title="pushForm.id ? '编辑推送记录' : '新增推送记录'" width="520px">
      <el-form :model="pushForm" label-width="120px">
        <el-form-item label="时间">
          <el-date-picker
            v-model="pushForm.occurredAt"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="请选择时间"
          />
        </el-form-item>
        <el-form-item label="推送模块">
          <el-select v-model="pushForm.moduleType" placeholder="请选择">
            <el-option label="出入境" value="BORDER" />
            <el-option label="反恐" value="ANTI" />
          </el-select>
        </el-form-item>
        <el-form-item label="已推送总数">
          <el-input-number v-model="pushForm.pushTotal" :min="0" :step="1" />
        </el-form-item>
        <el-form-item label="正报数量">
          <el-input-number v-model="pushForm.correctCount" :min="0" :step="1" />
        </el-form-item>
        <el-form-item label="误报数量">
          <el-input-number v-model="pushForm.wrongCount" :min="0" :step="1" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="pushDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submittingPush" @click="submitPush">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  createDispatchWarning,
  createPushWarning,
  deleteWarning,
  listDispatchWarnings,
  listPushWarnings,
  updateDispatchWarning,
  updatePushWarning,
} from '../services/warning'

const router = useRouter()
const activeTab = ref('dispatch')

const loadingDispatch = ref(false)
const loadingPush = ref(false)
const submittingDispatch = ref(false)
const submittingPush = ref(false)

const dispatchData = ref([])
const pushData = ref([])

const dispatchDialogVisible = ref(false)
const pushDialogVisible = ref(false)

const getToday = () => {
  const now = new Date()
  const year = now.getFullYear()
  const month = String(now.getMonth() + 1).padStart(2, '0')
  const day = String(now.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

const emptyDispatchForm = () => ({
  id: null,
  occurredAt: getToday(),
  totalCount: 0,
  sentCount: 0,
  feedbackCount: 0,
  noFeedbackCount: 0,
})

const emptyPushForm = () => ({
  id: null,
  occurredAt: getToday(),
  moduleType: 'BORDER',
  pushTotal: 0,
  correctCount: 0,
  wrongCount: 0,
})

const dispatchForm = ref(emptyDispatchForm())
const pushForm = ref(emptyPushForm())

const goDashboard = () => {
  router.push('/')
}

const formatModule = (value) => {
  if (value === 'BORDER') {
    return '出入境'
  }
  if (value === 'ANTI') {
    return '反恐'
  }
  return '-'
}

const fetchDispatchList = async () => {
  loadingDispatch.value = true
  try {
    const res = await listDispatchWarnings()
    dispatchData.value = Array.isArray(res.data) ? res.data : []
  } finally {
    loadingDispatch.value = false
  }
}

const fetchPushList = async () => {
  loadingPush.value = true
  try {
    const res = await listPushWarnings()
    pushData.value = Array.isArray(res.data) ? res.data : []
  } finally {
    loadingPush.value = false
  }
}

const fetchAll = async () => {
  await Promise.all([fetchDispatchList(), fetchPushList()])
}

const openCreateDispatch = () => {
  dispatchForm.value = emptyDispatchForm()
  dispatchDialogVisible.value = true
}

const openEditDispatch = (row) => {
  dispatchForm.value = {
    id: row.id,
    occurredAt: row.occurredAt,
    totalCount: Number(row.totalCount || 0),
    sentCount: Number(row.sentCount || 0),
    feedbackCount: Number(row.feedbackCount || 0),
    noFeedbackCount: Number(row.noFeedbackCount || 0),
  }
  dispatchDialogVisible.value = true
}

const openCreatePush = () => {
  pushForm.value = emptyPushForm()
  pushDialogVisible.value = true
}

const openEditPush = (row) => {
  pushForm.value = {
    id: row.id,
    occurredAt: row.occurredAt,
    moduleType: row.moduleType || 'BORDER',
    pushTotal: Number(row.pushTotal || 0),
    correctCount: Number(row.correctCount || 0),
    wrongCount: Number(row.wrongCount || 0),
  }
  pushDialogVisible.value = true
}

const validateDispatch = () => {
  if (!dispatchForm.value.occurredAt) {
    ElMessage.warning('请选择时间')
    return false
  }
  const values = [dispatchForm.value.totalCount, dispatchForm.value.sentCount, dispatchForm.value.feedbackCount, dispatchForm.value.noFeedbackCount]
  const ok = values.every((item) => Number.isFinite(Number(item)) && Number(item) >= 0)
  if (!ok) {
    ElMessage.warning('请填写下发模块的4个非负数值')
    return false
  }
  return true
}

const validatePush = () => {
  if (!pushForm.value.occurredAt) {
    ElMessage.warning('请选择时间')
    return false
  }
  if (!pushForm.value.moduleType) {
    ElMessage.warning('请选择推送模块')
    return false
  }
  const values = [pushForm.value.pushTotal, pushForm.value.correctCount, pushForm.value.wrongCount]
  const ok = values.every((item) => Number.isFinite(Number(item)) && Number(item) >= 0)
  if (!ok) {
    ElMessage.warning('请填写推送模块的3个非负数值')
    return false
  }
  return true
}

const submitDispatch = async () => {
  if (!validateDispatch()) {
    return
  }
  submittingDispatch.value = true
  try {
    const payload = {
      occurredAt: dispatchForm.value.occurredAt,
      totalCount: Number(dispatchForm.value.totalCount),
      sentCount: Number(dispatchForm.value.sentCount),
      feedbackCount: Number(dispatchForm.value.feedbackCount),
      noFeedbackCount: Number(dispatchForm.value.noFeedbackCount),
    }
    if (dispatchForm.value.id) {
      await updateDispatchWarning(dispatchForm.value.id, payload)
      ElMessage.success('下发记录更新成功')
    } else {
      await createDispatchWarning(payload)
      ElMessage.success('下发记录新增成功')
    }
    dispatchDialogVisible.value = false
    fetchDispatchList()
  } finally {
    submittingDispatch.value = false
  }
}

const submitPush = async () => {
  if (!validatePush()) {
    return
  }
  submittingPush.value = true
  try {
    const payload = {
      occurredAt: pushForm.value.occurredAt,
      moduleType: pushForm.value.moduleType,
      pushTotal: Number(pushForm.value.pushTotal),
      correctCount: Number(pushForm.value.correctCount),
      wrongCount: Number(pushForm.value.wrongCount),
    }
    if (pushForm.value.id) {
      await updatePushWarning(pushForm.value.id, payload)
      ElMessage.success('推送记录更新成功')
    } else {
      await createPushWarning(payload)
      ElMessage.success('推送记录新增成功')
    }
    pushDialogVisible.value = false
    fetchPushList()
  } finally {
    submittingPush.value = false
  }
}

const handleDelete = async (id) => {
  await ElMessageBox.confirm('确定删除这条记录吗？', '提示', { type: 'warning' })
  await deleteWarning(id)
  ElMessage.success('删除成功')
  fetchAll()
}

onMounted(() => {
  fetchAll()
})
</script>

<style scoped>
.editor-page {
  padding: 16px;
  min-height: 100vh;
  background: #f5f7fa;
  box-sizing: border-box;
}

.editor-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.editor-header h2 {
  margin: 0;
  color: #1d2129;
}

.actions {
  display: flex;
  gap: 10px;
}

.tab-actions {
  margin-bottom: 12px;
}
</style>
