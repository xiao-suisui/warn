<template>
  <div class="dashboard-root">
    <!-- 顶部导航栏：标题 + 周分页控制器 -->
    <header class="top-header">
      <div class="header-left">
        <Monitor class="title-icon" />
        <h1 class="main-title">预警处置可视化管理平台</h1>
      </div>
      <div class="week-control-group">
        <el-button size="small" @click="prevWeek" icon="ArrowLeft">上一周</el-button>
        <span class="week-text">{{ currentWeekRange }}</span>
        <el-button size="small" @click="nextWeek" icon="ArrowRight" icon-position="right">下一周</el-button>
        <el-button size="small" type="primary" @click="resetToCurrentWeek">回到本周</el-button>
        <el-button
          v-for="item in weekdayButtons"
          :key="item.value"
          size="small"
          :type="selectedWeekday === item.value ? 'warning' : 'default'"
          @click="selectWeekday(item.value)"
        >
          {{ item.label }}
        </el-button>
        <el-button size="small" type="success" @click="goEditor">数据编辑</el-button>
      </div>
    </header>

    <!-- 核心左右双栏布局（一屏铺满，无滚动） -->
    <main class="main-container">
      <section class="panel panel-left">
        <!-- 模块标题：带专属图标+主题色 -->
        <div class="panel-title left-title">
          <UserFilled class="title-icon" />
          <span>一、公安部个人极端行为预警下发反馈</span>
        </div>

        <!-- 本周累计汇总卡片 -->
        <div class="summary-card left-summary">
          <div class="summary-label">本周累计预警处置（{{ selectedWeekdayLabel }}详情）</div>
          <div class="summary-value">{{ weekData.specialPerson.totalWeek }} 条</div>
        </div>

        <!-- 核心指标卡片组 -->
        <div class="metric-grid">
          <div class="metric-card">
            <div class="metric-icon">
              <WarningFilled />
            </div>
            <div class="metric-content">
              <div class="metric-label">总预警数量</div>
              <div class="metric-value">{{ weekData.specialPerson.totalWarning }}</div>
            </div>
          </div>

          <div class="metric-card">
            <div class="metric-icon blue">
              <CircleCheckFilled />
            </div>
            <div class="metric-content">
              <div class="metric-label">已下发数量</div>
              <div class="metric-value">{{ weekData.specialPerson.sent }}</div>
            </div>
          </div>

          <div class="metric-card">
            <div class="metric-icon cyan">
              <ChatDotRoundFilled />
            </div>
            <div class="metric-content">
              <div class="metric-label">下级反馈数量</div>
              <div class="metric-value">{{ weekData.specialPerson.feedback }}</div>
            </div>
          </div>

          <div class="metric-card">
            <div class="metric-icon red">
              <ClockFilled />
            </div>
            <div class="metric-content">
              <div class="metric-label">未反馈数量</div>
              <div class="metric-value">{{ weekData.specialPerson.noFeedback }}</div>
            </div>
          </div>
        </div>

        <!-- 可视化图表 -->
        <div ref="specialChartRef" class="chart-container"></div>
      </section>

      <!-- ============== 右侧模块：预警推送管理（绿色主题） ============== -->
      <section class="panel panel-right">
        <!-- 模块标题：带专属图标+主题色 -->
        <div class="panel-title right-title">
          <BellFilled class="title-icon" />
          <span>二、重点人员预警推送管理</span>
        </div>

        <!-- 本周累计双汇总卡片 -->
        <div class="double-summary">
          <div class="summary-card right-summary">
            <div class="summary-label">出入境本周累计</div>
            <div class="summary-value">{{ weekData.borderWarning.total }} 条</div>
          </div>
          <div class="summary-card right-summary">
            <div class="summary-label">反恐本周累计</div>
            <div class="summary-value">{{ weekData.antiTerrorWarning.total }} 条</div>
          </div>
        </div>

        <!-- 子模块1：出入境人员预警 -->
        <div class="sub-panel">
          <div class="sub-panel-title">
            <Promotion class="sub-icon" />
            出入境人员预警推送
          </div>
          <!-- 核心指标：仅保留总数、正报、误报 -->
          <div class="sub-metric-grid">
            <div class="sub-metric">
              <div class="sub-label">总数</div>
              <div class="sub-value">{{ weekData.borderWarning.total }}</div>
            </div>
            <div class="sub-metric green">
              <div class="sub-label">正报数量</div>
              <div class="sub-value">{{ weekData.borderWarning.correctReport }}</div>
            </div>
            <div class="sub-metric orange">
              <div class="sub-label">误报数量</div>
              <div class="sub-value">{{ weekData.borderWarning.wrongReport }}</div>
            </div>
          </div>
        </div>

        <!-- 子模块2：反恐预警 -->
        <div class="sub-panel">
          <div class="sub-panel-title">
            <Shield class="sub-icon" />
            反恐预警推送
          </div>
          <!-- 核心指标：仅保留总数、正报、误报 -->
          <div class="sub-metric-grid">
            <div class="sub-metric">
              <div class="sub-label">总数</div>
              <div class="sub-value">{{ weekData.antiTerrorWarning.total }}</div>
            </div>
            <div class="sub-metric green">
              <div class="sub-label">正报数量</div>
              <div class="sub-value">{{ weekData.antiTerrorWarning.correctReport }}</div>
            </div>
            <div class="sub-metric orange">
              <div class="sub-label">误报数量</div>
              <div class="sub-value">{{ weekData.antiTerrorWarning.wrongReport }}</div>
            </div>
          </div>
        </div>

        <!-- 可视化图表 -->
        <div ref="pushChartRef" class="chart-container"></div>
      </section>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { listWarnings } from '../services/warning'

const router = useRouter()

const weekdayButtons = [
  { label: '周一', value: 0 },
  { label: '周二', value: 1 },
  { label: '周三', value: 2 },
  { label: '周四', value: 3 },
  { label: '周五', value: 4 },
]

const getInitialWeekday = () => {
  const day = new Date().getDay()
  if (day >= 1 && day <= 5) {
    return day - 1
  }
  return 0
}

const selectedWeekday = ref(getInitialWeekday())

const selectedWeekdayLabel = computed(() => {
  const found = weekdayButtons.find((item) => item.value === selectedWeekday.value)
  return found ? found.label : '周一'
})

const getWeekWarningData = async (weekOffset) => {
  const baseOffset = weekOffset * 5
  return {
    specialPerson: {
      totalWarning: 88 + baseOffset,
      sent: 70 + baseOffset,
      feedback: 63 + baseOffset,
      noFeedback: 18,
      totalWeek: 430 + baseOffset * 5,
    },
    borderWarning: {
      total: 220 + baseOffset * 3,
      correctReport: 198 + baseOffset * 3,
      wrongReport: 22,
    },
    antiTerrorWarning: {
      total: 190 + baseOffset * 2,
      correctReport: 171 + baseOffset * 2,
      wrongReport: 19,
    },
  }
}

// ======================================
// 周分页控制逻辑
// ======================================
const weekOffset = ref(0)

const getWeekRange = (offset) => {
  const now = new Date()
  const day = now.getDay() || 7
  const monday = new Date(now)
  monday.setHours(0, 0, 0, 0)
  monday.setDate(now.getDate() - day + 1 + offset * 7)
  const sunday = new Date(monday)
  sunday.setDate(monday.getDate() + 6)
  sunday.setHours(23, 59, 59, 999)
  return { monday, sunday }
}

const currentWeekRange = computed(() => {
  const { monday, sunday } = getWeekRange(weekOffset.value)
  const format = (d) => `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
  return `${format(monday)} ~ ${format(sunday)}`
})

// 周切换方法
const prevWeek = () => {
  weekOffset.value--
  loadWeekData()
}
const nextWeek = () => {
  weekOffset.value++
  loadWeekData()
}
const resetToCurrentWeek = () => {
  weekOffset.value = 0
  selectedWeekday.value = getInitialWeekday()
  loadWeekData()
  ElMessage.success('已切换至本周数据')
}

const selectWeekday = (weekday) => {
  selectedWeekday.value = weekday
  loadWeekData()
}

const goEditor = () => {
  router.push('/editor')
}

const toDate = (value) => {
  const d = value ? new Date(value) : null
  return Number.isNaN(d?.getTime?.()) ? null : d
}

const toYmd = (d) => {
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

const toNumber = (value) => {
  const n = Number(value)
  return Number.isFinite(n) ? n : 0
}

const aggregatePushModule = (rows) => {
  const total = rows.reduce((sum, item) => sum + toNumber(item.pushTotal), 0)
  const correctReport = rows.reduce((sum, item) => sum + toNumber(item.correctCount), 0)
  const wrongReport = rows.reduce((sum, item) => sum + toNumber(item.wrongCount), 0)
  return {
    total,
    correctReport,
    wrongReport,
  }
}

const aggregateWeekData = (rows, offset, weekday) => {
  const { monday, sunday } = getWeekRange(offset)
  const weeklyRows = rows.filter((item) => {
    const d = toDate(item.occurredAt)
    return d && d >= monday && d <= sunday
  })

  const selectedDate = new Date(monday)
  selectedDate.setDate(monday.getDate() + weekday)
  const selectedDateEnd = new Date(selectedDate)
  selectedDateEnd.setHours(23, 59, 59, 999)

  const cumRows = weeklyRows.filter((item) => {
    const d = toDate(item.occurredAt)
    return d && d >= monday && d <= selectedDateEnd
  })

  const dispatchRows = cumRows.filter((item) => item.dataType === 'DISPATCH')

  const borderRows = cumRows.filter((item) => item.dataType === 'PUSH' && item.moduleType === 'BORDER')
  const antiRows = cumRows.filter((item) => item.dataType === 'PUSH' && item.moduleType === 'ANTI')

  const totalCum = dispatchRows.reduce((sum, item) => sum + toNumber(item.totalCount), 0)
  const sent = dispatchRows.reduce((sum, item) => sum + toNumber(item.sentCount), 0)
  const feedback = dispatchRows.reduce((sum, item) => sum + toNumber(item.feedbackCount), 0)
  const noFeedback = dispatchRows.reduce((sum, item) => sum + toNumber(item.noFeedbackCount), 0)

  return {
    specialPerson: {
      totalWeek: totalCum,
      totalWarning: totalCum,
      sent,
      feedback,
      noFeedback,
    },
    borderWarning: aggregatePushModule(borderRows),
    antiTerrorWarning: aggregatePushModule(antiRows),
  }
}

// ======================================
// 数据初始化（彻底解决undefined报错）
// ======================================
const weekData = ref({
  specialPerson: { totalWeek: 0, totalWarning: 0, sent: 0, feedback: 0, noFeedback: 0 },
  borderWarning: { total: 0, correctReport: 0, wrongReport: 0 },
  antiTerrorWarning: { total: 0, correctReport: 0, wrongReport: 0 },
})

// ======================================
// 图表实例与渲染
// ======================================
const specialChartRef = ref(null)
const pushChartRef = ref(null)
let specialChart, pushChart

// 加载周数据
const loadWeekData = async () => {
  try {
    const res = await listWarnings()
    const rows = Array.isArray(res.data) ? res.data : []
    weekData.value = aggregateWeekData(rows, weekOffset.value, selectedWeekday.value)
  } catch (error) {
    weekData.value = await getWeekWarningData(weekOffset.value)
    ElMessage.warning('后端不可用，已显示演示数据')
  }
  // 重新渲染图表
  renderSpecialChart()
  renderPushChart()
}

// 页面挂载初始化
onMounted(() => {
  // 初始化图表
  specialChart = echarts.init(specialChartRef.value)
  pushChart = echarts.init(pushChartRef.value)
  // 加载初始数据
  loadWeekData()
  // 窗口自适应
  window.addEventListener('resize', () => {
    specialChart?.resize()
    pushChart?.resize()
  })
})

// 左侧：特殊人员预警饼图
const renderSpecialChart = () => {
  const data = weekData.value.specialPerson
  specialChart.setOption({
    backgroundColor: 'transparent',
    title: {
      text: '特殊人员预警处置分布',
      left: 'center',
      textStyle: { color: '#333', fontSize: 14, fontWeight: 500 }
    },
    tooltip: { trigger: 'item', formatter: '{b}: {c} 条 ({d}%)' },
    legend: { bottom: 5, left: 'center', itemWidth: 10, itemHeight: 10, fontSize: 11 },
    series: [{
      type: 'pie',
      radius: ['35%', '65%'],
      center: ['50%', '52%'],
      itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 1 },
      data: [
        { name: '已下发', value: data.sent, itemStyle: { color: '#165DFF' } },
        { name: '已反馈', value: data.feedback, itemStyle: { color: '#0FC6C2' } },
        { name: '未反馈', value: data.noFeedback, itemStyle: { color: '#F53F3F' } }
      ],
      label: { fontSize: 11, color: '#333' }
    }]
  }, true)
}

// 右侧：预警推送柱状图（含正报/误报全维度）
const renderPushChart = () => {
  const border = weekData.value.borderWarning
  const anti = weekData.value.antiTerrorWarning
  pushChart.setOption({
    backgroundColor: 'transparent',
    title: {
      text: '预警推送全维度数据对比',
      left: 'center',
      textStyle: { color: '#333', fontSize: 14, fontWeight: 500 }
    },
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    legend: { bottom: 5, left: 'center', itemWidth: 10, itemHeight: 10, fontSize: 11 },
    grid: { left: 15, right: 15, bottom: 35, top: 35, containLabel: true },
    xAxis: {
      type: 'category',
      data: ['出入境预警', '反恐预警'],
      axisLine: { lineStyle: { color: '#999' } },
      axisLabel: { color: '#333', fontSize: 11 }
    },
    yAxis: {
      type: 'value',
      splitLine: { lineStyle: { color: '#f0f0f0' } },
      axisLabel: { color: '#333', fontSize: 11 }
    },
    series: [
      { name: '总数', type: 'bar', barWidth: '16%', data: [border.total, anti.total], itemStyle: { color: '#165DFF' } },
      { name: '正报', type: 'bar', barWidth: '16%', data: [border.correctReport, anti.correctReport], itemStyle: { color: '#36D399' } },
      { name: '误报', type: 'bar', barWidth: '16%', data: [border.wrongReport, anti.wrongReport], itemStyle: { color: '#FF7D00' } }
    ]
  }, true)
}
</script>


<style scoped>
:global(body), :global(html) {
  margin: 0;
  padding: 0;
  overflow: hidden; /* 全局禁止滚动 */
  height: 100%;
}
/* 根容器：修复100vw溢出，彻底锁死宽高，无滚动 */
.dashboard-root {
  width: 100%; /* 替换100vw，避免横向溢出 */
  height: 100vh;
  background: #F5F7FA;
  box-sizing: border-box;
  padding: 8px;
  overflow: hidden !important; /* 强制禁止自身滚动 */
  font-family: "Microsoft YaHei", "Helvetica Neue", sans-serif;
}

/* 顶部导航栏：高度收窄，间距缩小 */
.top-header {
  height: 52px;
  background: #FFFFFF;
  border-radius: 6px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  padding: 0 18px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
  box-sizing: border-box;
}
.header-left {
  display: flex;
  align-items: center;
  gap: 8px;
}
/* 标题图标缩小 */
.title-icon {
  font-size: 18px;
  color: #165DFF;
}
.main-title {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #1D2129;
}
.week-control-group {
  display: flex;
  align-items: center;
  gap: 10px;
}
.week-text {
  font-size: 12px;
  color: #4E5969;
  font-weight: 500;
  padding: 0 6px;
}

/* 主容器：精准高度计算，无溢出 */
.main-container {
  display: flex;
  gap: 8px;
  height: calc(100% - 60px); /* 52头部+8下边距 = 60，精准匹配 */
  box-sizing: border-box;
}
.panel {
  flex: 1;
  background: #FFFFFF;
  border-radius: 6px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  padding: 12px;
  display: flex;
  flex-direction: column;
  gap: 8px;
  box-sizing: border-box;
  overflow: hidden; /* 禁止面板内部滚动 */
}

/* 模块标题：图标缩小，padding收窄，字体缩小 */
.panel-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  padding: 8px 12px;
  border-radius: 6px;
  box-sizing: border-box;
}
.left-title {
  background: linear-gradient(90deg, #E8F3FF 0%, #FFFFFF 100%);
  border-left: 3px solid #165DFF;
  color: #165DFF;
}
.right-title {
  background: linear-gradient(90deg, #E8FFEA 0%, #FFFFFF 100%);
  border-left: 3px solid #00B42A;
  color: #00B42A;
}
/* 模块标题图标缩小 */
.panel-title .title-icon {
  font-size: 16px;
}

/* 汇总卡片：padding收窄，字体缩小 */
.summary-card {
  border-radius: 6px;
  padding: 12px 16px;
  text-align: center;
  box-sizing: border-box;
}
.left-summary {
  background: linear-gradient(90deg, #165DFF 0%, #4080FF 100%);
  color: #FFFFFF;
}
.right-summary {
  flex: 1;
  background: linear-gradient(90deg, #00B42A 0%, #36D399 100%);
  color: #FFFFFF;
}
.double-summary {
  display: flex;
  gap: 8px;
}
.summary-label {
  font-size: 12px;
  opacity: 0.9;
  margin-bottom: 4px;
}
.summary-value {
  font-size: 22px;
  font-weight: 700;
  line-height: 1;
}

/* 左侧指标网格：间距收窄，图标缩小，padding收窄 */
.metric-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 8px;
}
.metric-card {
  background: #F7F8FA;
  border-radius: 6px;
  padding: 12px;
  display: flex;
  align-items: center;
  gap: 10px;
  border: 1px solid #F0F0F0;
  box-sizing: border-box;
}
/* 指标图标大幅缩小 */
.metric-icon {
  width: 36px;
  height: 36px;
  border-radius: 6px;
  background: #E8F3FF;
  color: #165DFF;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  flex-shrink: 0;
}
.metric-icon.blue { background: #E8F3FF; color: #165DFF; }
.metric-icon.cyan { background: #E5F6F6; color: #0FC6C2; }
.metric-icon.red { background: #FFECE8; color: #F53F3F; }
.metric-content {
  flex: 1;
}
.metric-label {
  font-size: 12px;
  color: #86909C;
  margin-bottom: 3px;
}
.metric-value {
  font-size: 20px;
  font-weight: 700;
  color: #1D2129;
  line-height: 1;
}

/* 右侧子模块：padding收窄，间距缩小 */
.sub-panel {
  background: #F7F8FA;
  border-radius: 6px;
  padding: 10px 12px;
  border: 1px solid #F0F0F0;
  box-sizing: border-box;
}
.sub-panel-title {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  font-weight: 600;
  color: #1D2129;
  margin-bottom: 10px;
}
/* 子模块图标缩小 */
.sub-icon {
  color: #00B42A;
  font-size: 14px;
}

/* 子模块指标网格：间距收窄，padding收窄，字体缩小 */
.sub-metric-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
}
.sub-metric {
  background: #FFFFFF;
  border-radius: 4px;
  padding: 8px;
  text-align: center;
  border-bottom: 2px solid #E5E6EB;
  box-sizing: border-box;
}
.sub-metric.green { border-bottom-color: #00B42A; }
.sub-metric.orange { border-bottom-color: #FF7D00; }
.sub-metric.blue { border-bottom-color: #165DFF; }
.sub-metric.red { border-bottom-color: #F53F3F; }
.sub-label {
  font-size: 11px;
  color: #86909C;
  margin-bottom: 3px;
}
.sub-value {
  font-size: 16px;
  font-weight: 700;
  color: #1D2129;
  line-height: 1;
}
.sub-metric.green .sub-value { color: #00B42A; }
.sub-metric.orange .sub-value { color: #FF7D00; }
.sub-metric.blue .sub-value { color: #165DFF; }
.sub-metric.red .sub-value { color: #F53F3F; }

/* 图表容器：移除min-height限制，自动填充，不撑高页面 */
.chart-container {
  flex: 1;
  border-radius: 6px;
  background: #F7F8FA;  
  border: 1px solid #F0F0F0;
  box-sizing: border-box;
  overflow: hidden;
}

/* 图标统一对齐 */
.title-icon,
.badge-icon,
.sub-icon,
.title-icon-wrapper svg,
.metric-icon svg {
  width: 1em;
  height: 1em;
  vertical-align: middle;
}
</style>